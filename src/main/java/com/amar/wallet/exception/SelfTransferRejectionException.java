package com.amar.wallet.exception;

public class SelfTransferRejectionException extends RuntimeException {
    public SelfTransferRejectionException(String message) {
        super(message);
    }
}
