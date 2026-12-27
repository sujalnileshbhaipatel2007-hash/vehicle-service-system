package com.example.vehicle.service;

import com.example.vehicle.entity.User;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.util.Date;

@Service
public class JwtService {

    private final String SECRET = "my-very-secure-secret-key-for-jwt-token-generation-2026";

    public SecretKey getSecretKey() {
        return Keys.hmacShaKeyFor(SECRET.getBytes());
    }

    public String generateToken(String email) {
        return Jwts.builder().subject(email).issuedAt(new Date()).expiration(new Date(System.currentTimeMillis() + 1000 * 60 * 60)).signWith(getSecretKey()).compact();
    }

    public String extractEmail(String email){
        return Jwts.parser().verifyWith(getSecretKey()).build().parseSignedClaims(email).getPayload().getSubject();
    }

    public boolean isTokenExpired(String token){
        Date expiration = Jwts.parser().verifyWith(getSecretKey()).build().parseSignedClaims(token).getPayload().getExpiration();
        return expiration.before(new Date());
    }

    public boolean isTokenValid(String token , User user){
        String email = extractEmail(token);
        return email.equals(user.getEmail()) && !isTokenExpired(token);
    }


}
