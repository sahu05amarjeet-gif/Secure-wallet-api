package com.amar.wallet.security;


import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.util.Date;


@Service
public class JwtService {
    private final String secret;

    private final long expiration;

    public JwtService(@Value("${jwt.secret}") String secret, @Value("${jwt.expiration-ms}") long expiration) {
        this.secret = secret;
        this.expiration = expiration;
    }

    public String generateToken(String userEmail) {
        return Jwts.builder()
                .subject(userEmail)
                .issuedAt(new Date())
                .expiration(new Date(System.currentTimeMillis() + expiration))
                .signWith(getSigningKey(secret))
                .compact(); // Converts the completed, Signed JWT into it's final String representation
    }

    //Converts the base64 secret key into cryptographic SecretKey that can be used for signing JWTs. JWT is signed using generated Secret key.
    private SecretKey getSigningKey(String secret) { //secret = base 64 encoded string
        byte[] decodedValue = Decoders.BASE64.decode(secret); //decode -> converts it into byte[]
        return Keys.hmacShaKeyFor(decodedValue); //hmacShaKeyFor -> Converts those bytes into a cryptographic SecretKey. and returns the JWT Signing.
    }
}
