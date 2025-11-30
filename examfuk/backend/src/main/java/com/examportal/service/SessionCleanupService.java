package com.examportal.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.util.Set;

@Service
@RequiredArgsConstructor
@Slf4j
@org.springframework.boot.autoconfigure.condition.ConditionalOnBean(RedisTemplate.class)
public class SessionCleanupService {

    private final RedisTemplate<String, Object> redisTemplate;
    private final SessionService sessionService;

    @Scheduled(fixedRate = 300000) // Run every 5 minutes
    public void cleanupExpiredSessions() {
        try {
            log.debug("Starting session cleanup task");
            
            // Get all session keys
            Set<String> sessionKeys = redisTemplate.keys("session:*");
            if (sessionKeys == null || sessionKeys.isEmpty()) {
                log.debug("No sessions found for cleanup");
                return;
            }

            int cleanedCount = 0;
            for (String sessionKey : sessionKeys) {
                // Check if session has expired
                Long ttl = redisTemplate.getExpire(sessionKey);
                if (ttl != null && ttl <= 0) {
                    // Session has expired, remove it
                    redisTemplate.delete(sessionKey);
                    cleanedCount++;
                }
            }

            if (cleanedCount > 0) {
                log.info("Cleaned up {} expired sessions", cleanedCount);
            } else {
                log.debug("No expired sessions found");
            }

        } catch (Exception e) {
            log.error("Error during session cleanup", e);
        }
    }

    @Scheduled(fixedRate = 600000) // Run every 10 minutes
    public void cleanupOrphanedUserSessions() {
        try {
            log.debug("Starting orphaned user sessions cleanup");
            
            // Get all user session keys
            Set<String> userSessionKeys = redisTemplate.keys("user_sessions:*");
            if (userSessionKeys == null || userSessionKeys.isEmpty()) {
                log.debug("No user session keys found for cleanup");
                return;
            }

            int cleanedCount = 0;
            for (String userSessionKey : userSessionKeys) {
                Set<Object> sessionIds = redisTemplate.opsForSet().members(userSessionKey);
                if (sessionIds == null || sessionIds.isEmpty()) {
                    continue;
                }

                // Check each session ID to see if the actual session still exists
                for (Object sessionId : sessionIds) {
                    String sessionKey = "session:" + sessionId.toString();
                    if (!redisTemplate.hasKey(sessionKey)) {
                        // Session doesn't exist, remove from user sessions set
                        redisTemplate.opsForSet().remove(userSessionKey, sessionId);
                        cleanedCount++;
                    }
                }

                // If user sessions set is empty, remove it
                Long setSize = redisTemplate.opsForSet().size(userSessionKey);
                if (setSize != null && setSize == 0) {
                    redisTemplate.delete(userSessionKey);
                }
            }

            if (cleanedCount > 0) {
                log.info("Cleaned up {} orphaned user session references", cleanedCount);
            } else {
                log.debug("No orphaned user session references found");
            }

        } catch (Exception e) {
            log.error("Error during orphaned user sessions cleanup", e);
        }
    }

    @Scheduled(fixedRate = 3600000) // Run every hour
    public void cleanupBlacklistedTokens() {
        try {
            log.debug("Starting blacklisted tokens cleanup");
            
            // Get all blacklisted token keys
            Set<String> blacklistKeys = redisTemplate.keys("blacklist:*");
            if (blacklistKeys == null || blacklistKeys.isEmpty()) {
                log.debug("No blacklisted tokens found for cleanup");
                return;
            }

            int cleanedCount = 0;
            for (String blacklistKey : blacklistKeys) {
                // Check if token has expired
                Long ttl = redisTemplate.getExpire(blacklistKey);
                if (ttl != null && ttl <= 0) {
                    // Token has expired, remove it from blacklist
                    redisTemplate.delete(blacklistKey);
                    cleanedCount++;
                }
            }

            if (cleanedCount > 0) {
                log.info("Cleaned up {} expired blacklisted tokens", cleanedCount);
            } else {
                log.debug("No expired blacklisted tokens found");
            }

        } catch (Exception e) {
            log.error("Error during blacklisted tokens cleanup", e);
        }
    }
}