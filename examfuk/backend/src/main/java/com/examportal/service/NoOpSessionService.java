package com.examportal.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@Service
@Slf4j
@ConditionalOnMissingBean(RedisTemplate.class)
public class NoOpSessionService implements ISessionService {

    private final Set<String> blacklistedTokens = ConcurrentHashMap.newKeySet();

    public void createSession(String sessionId, UUID userId, Object sessionData) {
        log.debug("NoOp: Session creation skipped (Redis disabled)");
    }

    public Object getSession(String sessionId) {
        log.debug("NoOp: Session retrieval skipped (Redis disabled)");
        return null;
    }

    public void updateSession(String sessionId, Object sessionData) {
        log.debug("NoOp: Session update skipped (Redis disabled)");
    }

    public void deleteSession(String sessionId) {
        log.debug("NoOp: Session deletion skipped (Redis disabled)");
    }

    public void deleteUserSessions(UUID userId) {
        log.debug("NoOp: User sessions deletion skipped (Redis disabled)");
    }

    public boolean isSessionValid(String sessionId) {
        log.debug("NoOp: Session validation skipped (Redis disabled)");
        return true;
    }

    public void refreshSession(String sessionId) {
        log.debug("NoOp: Session refresh skipped (Redis disabled)");
    }

    public long getSessionTTL(String sessionId) {
        log.debug("NoOp: Session TTL retrieval skipped (Redis disabled)");
        return -1;
    }

    public Set<Object> getUserSessions(UUID userId) {
        log.debug("NoOp: User sessions retrieval skipped (Redis disabled)");
        return Set.of();
    }

    public void storeTokenBlacklist(String token, Duration expiration) {
        blacklistedTokens.add(token);
        log.debug("NoOp: Token blacklisted in memory");
    }

    public boolean isTokenBlacklisted(String token) {
        return blacklistedTokens.contains(token);
    }
}
