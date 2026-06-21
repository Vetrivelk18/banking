package org.example.banking.Util;

import io.jsonwebtoken.JwtBuilder;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.security.Key;
import java.util.Date;

@Component
public class Jwtutil {

    private final String Secret = "mysecretkeymysecretkeymysecretkey123456";
    private final Long Expiration = (long) (1000 * 60 * 60);
    private final Key passkey = Keys.hmacShaKeyFor(Secret.getBytes(StandardCharsets.UTF_8));

    public String Generatetoken(String email){
        return Jwts.builder()
                .setSubject(email)
                .setIssuedAt(new Date(System.currentTimeMillis()))
                .setExpiration(new Date(System.currentTimeMillis()+ Expiration))
                .signWith(passkey, SignatureAlgorithm.HS256)
                .compact();


    }

    public String extractmail(String token) {

        return Jwts.parser()
                .verifyWith((javax.crypto.SecretKey) passkey)
                .build()
                .parseSignedClaims(token)
                .getPayload()
                .getSubject();
    }


    public boolean validatetoken(String token){
        try {
            extractmail(token);
            return  true;
        } catch (JwtException exception) {
            return false;
        }
    }


}
