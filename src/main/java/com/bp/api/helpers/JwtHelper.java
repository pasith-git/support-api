package com.bp.api.helpers;

import java.util.Date;
import java.util.Map;
import java.util.function.Function;

import javax.crypto.SecretKey;

import org.springframework.stereotype.Component;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import jakarta.annotation.PostConstruct;

@Component
public class JwtHelper {

    private static final long ONE_DAY_EXPIRATION_TIME_MS = 1000L * 60 * 60 * 24; // 1 day
    public static final long ONE_MONTH_EXPIRATION_TIME_MS = ONE_DAY_EXPIRATION_TIME_MS * 30; // 1 month
    private static final String SECRET = "4RX0MBTvzDrFRCREYdTmYR3wUuXLhmy3cn7Ju11EPzA=";

    private SecretKey key;

    @PostConstruct
    public void init() {
        this.key = Keys.hmacShaKeyFor(SECRET.getBytes());
    }

    public String generateToken(Map<String, Object> extraClaims) {
        return Jwts.builder()
                .claims(extraClaims)
                .issuedAt(new Date())
                .expiration(new Date(System.currentTimeMillis() + ONE_DAY_EXPIRATION_TIME_MS))
                .signWith(key)
                .compact();
    }

    public String generateToken(Map<String, Object> extraClaims, long inputExpirationTimeMs) {
        return Jwts.builder()
                .claims(extraClaims)
                .issuedAt(new Date())
                .expiration(new Date(System.currentTimeMillis() + inputExpirationTimeMs))
                .signWith(key)
                .compact();
    }

    public boolean isTokenValid(String token, String expectedUsername) {
        final String username = extractUsername(token);
        return (username != null && username.equals(expectedUsername) && !isTokenExpired(token));
    }

    public String extractUsername(String token) {
        return extractClaim(token, Claims::getSubject);
    }

    public Date extractExpiration(String token) {
        return extractClaim(token, Claims::getExpiration);
    }

    public <T> T extractClaim(String token, Function<Claims, T> claimsResolver) {
        final Claims claims = parseToken(token);
        return claimsResolver.apply(claims);
    }

    private Claims parseToken(String token) {
        return Jwts.parser()
                .verifyWith(key)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    public Map<String, Object> extractAllClaims(String token) {
        return parseToken(token);
    }

    private boolean isTokenExpired(String token) {
        return extractExpiration(token).before(new Date());
    }
}
