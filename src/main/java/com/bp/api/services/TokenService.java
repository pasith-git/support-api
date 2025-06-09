package com.bp.api.services;

import java.time.Instant;

import org.springframework.stereotype.Service;

import com.bp.api.models.TokenInfo;
import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;

@Service
public class TokenService {

    private Cache<String, TokenInfo> tokenCache = Caffeine.newBuilder()
            .build();

    public void saveToken(String sessionId, String token, long ttlSeconds) {
        Instant expiresAt = Instant.now().plusSeconds(ttlSeconds);
        tokenCache.put(sessionId, new TokenInfo(token, expiresAt));
    }

    public TokenInfo getToken(String sessionId) {
        return tokenCache.getIfPresent(sessionId);
    }

    public void removeToken(String sessionId) {
        tokenCache.invalidate(sessionId);
    }
}
