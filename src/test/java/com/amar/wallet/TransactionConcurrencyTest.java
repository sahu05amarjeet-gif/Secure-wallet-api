package com.amar.wallet;

import com.amar.wallet.dto.DepositRequest;
import com.amar.wallet.dto.TransferRequest;
import com.amar.wallet.entity.User;
import com.amar.wallet.entity.Wallet;
import com.amar.wallet.enums.AccountStatus;
import com.amar.wallet.enums.WalletStatus;
import com.amar.wallet.exception.InsufficientBalanceException;
import com.amar.wallet.repository.LedgerEntryRepository;
import com.amar.wallet.repository.TransactionRepository;
import com.amar.wallet.repository.UserRepository;
import com.amar.wallet.repository.WalletRepository;
import com.amar.wallet.service.TransactionService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.test.context.ActiveProfiles;
import org.testcontainers.shaded.org.checkerframework.checker.units.qual.A;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

@SpringBootTest
@Import(TestContainersConfiguration.class)
@ActiveProfiles("test")

public class TransactionConcurrencyTest {

    @Autowired
    private TransactionService transactionService;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private WalletRepository walletRepository;

    @Autowired
    private TransactionRepository transactionRepository;

    @Autowired
    private LedgerEntryRepository ledgerEntryRepository;

    @BeforeEach
    void setUp() {
        ledgerEntryRepository.deleteAllInBatch();
        transactionRepository.deleteAllInBatch();
        walletRepository.deleteAllInBatch();
        userRepository.deleteAllInBatch();
    }

    @Test
    void testConcurrency() throws InterruptedException {
        User userA = new User(
                "john_doe",
                LocalDate.of(1998, 5, 12),
                "987654345634",
                "john_doe@gmail.com",
                AccountStatus.ACTIVATE,
                "asdfkjmnbfde12345678ijhbgvfds"
        );

        User userB = new User(
                "harry",
                LocalDate.of(1999, 8, 12),
                "7654323456789",
                "harry_puttar@gmail.com",
                AccountStatus.ACTIVATE,
                "asjkkjhgfd12345670987654gv"
        );

        User saveUserA = userRepository.save(userA);
        User saveUserB = userRepository.save(userB);

        Wallet walletA = new Wallet(
                saveUserA,
                "INR",
                "1234-5678-9876",
                WalletStatus.ACTIVATE
        );

        Wallet walletB = new Wallet(
                saveUserB,
                "INR",
                "9876-4563-9987",
                WalletStatus.ACTIVATE
        );

        Wallet saveWalletForUserA = walletRepository.save(walletA);
        DepositRequest depositRequest = new DepositRequest(
                new BigDecimal(1000),
                "INR",
                walletA.getWalletId()
        );
        transactionService.registerDeposit("test-dep-001", depositRequest, userA.getUserId());
        Wallet saveWalletForUserB = walletRepository.save(walletB);

        //Act: Launch all the threads that tries to transfer 200.00 at the exact same time

        int threadCount = 10;
        CountDownLatch startGate = new CountDownLatch(1);
        CountDownLatch doneGate = new CountDownLatch(threadCount);
        AtomicInteger successCount = new AtomicInteger(0);
        AtomicInteger insufficientBalanceCount = new AtomicInteger(0);
        AtomicInteger unexpectedErrorCount = new AtomicInteger(0);

        try (ExecutorService executorService = Executors.newFixedThreadPool(threadCount)) {
            for (int i = 0; i < threadCount; i++) {
                final int attempt = i;

                executorService.submit(() -> {
                    try {
                        startGate.await(); //Every thread pauses here, until all the 10 threads are ready

                        TransferRequest request = new TransferRequest(
                                walletA.getWalletId(),
                                walletB.getWalletId(),

                                new BigDecimal("200"),
                                "INR"
                        );
                        transactionService.transfer("transfer-key-" + attempt, request, userA.getUserId()); //attempt creates unique idempotency key taking each index i.

                        successCount.incrementAndGet();
                    } catch (InsufficientBalanceException e) {
                        insufficientBalanceCount.incrementAndGet();
                    } catch (Exception e) {
                        e.printStackTrace();
                        unexpectedErrorCount.incrementAndGet();
                    } finally {
                        doneGate.countDown(); // Errors don't get hang the test.
                    }
                });
            }
            startGate.countDown(); // Drop the gate: all 10 threads fire together
            doneGate.await(); //Waits until all the 10 threads finish
        }
        //Assert
        Wallet updatedWalletA = walletRepository.findById(walletA.getWalletId()).orElseThrow(); //Always add an exception for Optional
        Wallet updatedWalletB = walletRepository.findById(walletB.getWalletId()).orElseThrow();

        assertThat(unexpectedErrorCount.get()).isZero();
        assertThat(successCount.get()).isEqualTo(5);
        assertThat(insufficientBalanceCount.get()).isEqualTo(5);
        assertThat(updatedWalletA.getBalance()).isEqualByComparingTo("0.00");
        assertThat(updatedWalletB.getBalance()).isEqualByComparingTo("1000.00");
    }

    @Test
    void testDeadlockPrevention() throws InterruptedException {
        // Arrange
        User userA = new User(
                "John_doe",
                LocalDate.of(1889, 12, 5),
                "34567898765432",
                "johnTheDoe@gmail.com",
                AccountStatus.ACTIVATE,
                "fghnbvcdrty98765432rtgh"
        );

        User userB = new User(
                "gary",
                LocalDate.of(2003, 3, 20),
                "876543456789",
                "gary@gmail.com",
                AccountStatus.ACTIVATE,
                "jhgfds23456789ijhgf"
        );

        User saveUserA = userRepository.save(userA);
        User saveUserB = userRepository.save(userB);

        Wallet walletUserA = new Wallet(saveUserA, "INR", "1234-8765-9999", WalletStatus.ACTIVATE);
        Wallet walletUserB = new Wallet(saveUserB, "INR", "8887-6654-6787", WalletStatus.ACTIVATE);

        Wallet saveWalletOfUserA = walletRepository.save(walletUserA);

        DepositRequest depositRequest = new DepositRequest(
                new BigDecimal(1000),
                "INR",
                saveWalletOfUserA.getWalletId()
        );
        transactionService.registerDeposit(
                "deposit-001",
                depositRequest,
                saveUserA.getUserId()
        );
        Wallet saveWalletOfUserB = walletRepository.save(walletUserB);

        DepositRequest request = new DepositRequest(
                new BigDecimal(1000),
                "INR",
                saveWalletOfUserB.getWalletId()
        );
        transactionService.registerDeposit(
                "dep-002",
                request,
                saveUserB.getUserId()
        );

        // Act
        int threadCount = 10;
        CountDownLatch startGate = new CountDownLatch(1);
        CountDownLatch doneGate = new CountDownLatch(threadCount);
        AtomicInteger successCount = new AtomicInteger(0);
        AtomicInteger unexpectedErrorsCount = new AtomicInteger(0);

        try (ExecutorService executor = Executors.newFixedThreadPool(threadCount)) {
            for (int i = 0; i < threadCount; i++) {
                final int idem_key = i;

                executor.submit(() -> {
                    try {
                        startGate.await();

                        if (idem_key % 2 == 0) { // Even threads
                            TransferRequest transferRequest = new TransferRequest(
                                    saveWalletOfUserA.getWalletId(),
                                    saveWalletOfUserB.getWalletId(),

                                    new BigDecimal("100.00"),
                                    "INR"
                            );
                            transactionService.transfer("trans-key-" + idem_key, transferRequest, userA.getUserId());
                        } else { //Odd threads
                            TransferRequest transferRequest1 = new TransferRequest(
                                    saveWalletOfUserB.getWalletId(),
                                    saveWalletOfUserA.getWalletId(),

                                    new BigDecimal("100.00"),
                                    "INR"
                            );
                            transactionService.transfer("trans-key-" + idem_key, transferRequest1, saveUserB.getUserId());
                        }
                        successCount.incrementAndGet();
                    } catch (Exception e) {
                        e.printStackTrace();
                        unexpectedErrorsCount.incrementAndGet();
                    } finally {
                        doneGate.countDown();
                    }
                });
            }
            startGate.countDown();
            boolean finished = doneGate.await(10, TimeUnit.SECONDS);
            assertThat(finished).isTrue();
        }
        // Assert
        Wallet updatedWalletUserA = walletRepository.findById(saveWalletOfUserA.getWalletId()).orElseThrow();
        Wallet updatedWalletUserB = walletRepository.findById(saveWalletOfUserB.getWalletId()).orElseThrow();

        assertThat(successCount.get()).isEqualTo(10);
        assertThat(unexpectedErrorsCount.get()).isEqualTo(0);
        assertThat(updatedWalletUserA.getBalance()).isEqualByComparingTo("1000.00");
        assertThat(updatedWalletUserB.getBalance()).isEqualByComparingTo("1000.00");
        assertThat(transactionRepository.count()).isEqualTo(12);

    }

    @Test
    void testConcurrentKey() throws InterruptedException {
        //Arrange
        User userA = new User(
                "koi_nahi",
                LocalDate.of(1993, 8, 13),
                "67890987654",
                "koi_nahi@gmail.com",
                AccountStatus.ACTIVATE,
                "hgfdsdfg345678vbn"
        );

        User userB = new User(
                "mein_hu",
                LocalDate.of(1998, 9, 12),
                "8765456789",
                "john_doe@gmail.com",
                AccountStatus.ACTIVATE,
                "jhgftyujhgf23456789"
        );

        User saveUserA = userRepository.save(userA);
        User saveUserB = userRepository.save(userB);

        Wallet walletUserA = walletRepository.save(new Wallet(
                saveUserA,
                "INR",
                "5643-8842-9987-9998",
                WalletStatus.ACTIVATE
        ));

        DepositRequest depositRequest = new DepositRequest(
                new BigDecimal(1000),
                "INR",
                walletUserA.getWalletId()
        );
        transactionService.registerDeposit("random-key-004", depositRequest, saveUserA.getUserId());
        Wallet walletUserB = walletRepository.save(new Wallet(
                saveUserB,
                "INR",
                "8875-9999-9809-5564",
                WalletStatus.ACTIVATE
        ));

        //Act
        int threadCount = 10;
        CountDownLatch startGate = new CountDownLatch(1);
        CountDownLatch doneGate = new CountDownLatch(threadCount);
        AtomicInteger successCount = new AtomicInteger(0);
        AtomicInteger unexpectedCount = new AtomicInteger(0);
        AtomicInteger duplicateCount = new AtomicInteger(0);

        try (ExecutorService executor = Executors.newFixedThreadPool(threadCount)) {
            for (int i = 0; i < threadCount; i++) {
                executor.submit(() -> {
                    try {
                        startGate.await();

                        TransferRequest request = new TransferRequest(
                                walletUserA.getWalletId(),
                                walletUserB.getWalletId(),

                                new BigDecimal("200.00"),
                                "INR"
                        );
                        transactionService.transfer("testing-key-001", request, saveUserA.getUserId());

                        successCount.incrementAndGet();
                    } catch (DataIntegrityViolationException e) {
                        duplicateCount.incrementAndGet();
                    } catch (Exception e) {
                        e.printStackTrace();
                        unexpectedCount.incrementAndGet();
                    } finally {
                        doneGate.countDown();
                    }
                });
            }
            startGate.countDown();
            boolean finished = doneGate.await(10, TimeUnit.SECONDS);
            assertThat(finished).isTrue();
        }
        // Assert
        Wallet updatedWalletA = walletRepository.findById(walletUserA.getWalletId()).orElseThrow();
        Wallet updatedWalletB = walletRepository.findById(walletUserB.getWalletId()).orElseThrow();

        assertThat(successCount.get()).isEqualTo(1);
        assertThat(duplicateCount.get()).isEqualTo(9);
        assertThat(updatedWalletA.getBalance()).isEqualByComparingTo("800.00");
        assertThat(updatedWalletB.getBalance()).isEqualByComparingTo("200.00");
        assertThat(transactionRepository.count()).isEqualTo(2);
        assertThat(unexpectedCount.get()).isZero();
    }
}
