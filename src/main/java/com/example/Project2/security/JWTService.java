package com.example.Project2.security;

import com.example.Project2.enums.APIResponseCode;
import com.example.Project2.exception.MyException;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.function.Function;

@Service
public class JWTService {

    private final String KEY = "63Wl7ZwGCbcpPTGtc3DyPlSSgDZgPDifEl5Ho6CQ2Or";

    public SecretKey getKey() {
        return Keys.hmacShaKeyFor(KEY.getBytes(StandardCharsets.UTF_8));
    }

    public String createToken(String numberAccount, String role) {
        return Jwts.builder()
                .issuedAt(new Date(System.currentTimeMillis()))
                .expiration(new Date(System.currentTimeMillis() + 1000L * 60 * 3))
                .claim("role", role)
                .subject(numberAccount)
                .signWith(getKey())
                .compact();
    }

    public <T> T extractClaim(String token, Function<Claims, T> claimsTFunction) {
        Claims claims = Jwts.parser()
                .verifyWith(getKey())
                .build()
                .parseSignedClaims(token)
                .getPayload();
        return claimsTFunction.apply(claims);
    }

    public boolean isvalidateToken(String token) {
        try {
            Date expired = extractClaim(token, Claims::getExpiration);
            return expired.after(new Date(System.currentTimeMillis()));
        } catch (Exception e) {
            return false;
        }
    }

    public String extractNumberAccount(String token) {
        if (!isvalidateToken(token))
            throw new MyException(APIResponseCode.TOKEN_UNVALIDATE);
        return extractClaim(token, Claims::getSubject);
    }

    public String extractRole(String token) {
        if (!isvalidateToken(token))
            throw new MyException(APIResponseCode.TOKEN_UNVALIDATE);
        return extractClaim(token, claims ->
                claims.get("role", String.class));
    }
}
