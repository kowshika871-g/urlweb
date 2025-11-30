package com.examportal.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

@Service
@RequiredArgsConstructor
@Slf4j
@org.springframework.boot.autoconfigure.condition.ConditionalOnBean(RedisTemplate.class)
public class SessionService implements ISessionService {

    private final RedisTemplate<String, Object> redisTemplate;
    
    private static final String SESSION_PREFIX = "session:";
    private static final String USER_SESSIONS_PREFIX = "user_sessions:";
    private static final Duration DEFAULT_SESSION_TIMEOUT = Duration.ofMinutes(30);

    public void createSession(String sessionId, UUID userId, Object sessionData) {
        String sessionKey = SESSION_PREFIX + sessionId;
        String userSessionsKey = USER_SESSIONS_PREFIX + userId.toString();
        
        try {
            // Store session data
            redisTemplate.opsForValue().set(sessionKey, sessionData, DEFAULT_SESSION_TIMEOUT);
            
            // Add session to user's session set
            redisTemplate.opsForSet().add(userSessionsKey, sessionId);
            redisTemplate.expire(userSessionsKey, DEFAULT_SESSION_TIMEOUT);
            
            log.debug("Created session {} for user {}", sessionId, userId);
        } catch (Exception e) {
            log.error("Failed to create session {} for user {}", sessionId, userId, e);
            throw new RuntimeException("Failed to create session", e);
        }
    }

    public Object getSession(String sessionId) {
        String sessionKey = SESSION_PREFIX + sessionId;
        
        try {
            Object sessionData = redisTemplate.opsForValue().get(sessionKey);
            if (sessionData != null) {
                // Refresh session timeout
                redisTemplate.expire(sessionKey, DEFAULT_SESSION_TIMEOUT);
                log.debug("Retrieved and refreshed session {}", sessionId);
            }
            return sessionData;
        } catch (Exception e) {
            log.error("Failed to get session {}", sessionId, e);
            return null;
        }
    }

    public void updateSession(String sessionId, Object sessionData) {
        String sessionKey = SESSION_PREFIX + sessionId;
        
        try {
            if (redisTemplate.hasKey(sessionKey)) {
                redisTemplate.opsForValue().set(sessionKey, sessionData, DEFAULT_SESSION_TIMEOUT);
                log.debug("Updated session {}", sessionId);
            }
        } catch (Exception e) {
            log.error("Failed to update session {}", sessionId, e);
            throw new RuntimeException("Failed to update session", e);
        }
    }

    public void deleteSession(String sessionId) {
        String sessionKey = SESSION_PREFIX + sessionId;
        
        try {
            redisTemplate.delete(sessionKey);
            log.debug("Deleted session {}", sessionId);
        } catch (Exception e) {
            log.error("Failed to delete session {}", sessionId, e);
        }
    }

    public void deleteUserSessions(UUID userId) {
        String userSessionsKey = USER_SESSIONS_PREFIX + userId.toString();
        
        try {
            Set<Object> sessionIds = redisTemplate.opsForSet().members(userSessionsKey);
            if (sessionIds != null && !sessionIds.isEmpty()) {
                for (Object sessionId : sessionIds) {
                    deleteSession(sessionId.toString());
                }
                redisTemplate.delete(userSessionsKey);
                log.debug("Deleted all sessions for user {}", userId);
            }
        } catch (Exception e) {
            log.error("Failed to delete sessions for user {}", userId, e);
        }
    }

    public boolean isSessionValid(String sessionId) {
        String sessionKey = SESSION_PREFIX + sessionId;
        
        try {
            return redisTemplate.hasKey(sessionKey);
        } catch (Exception e) {
            log.error("Failed to check session validity {}", sessionId, e);
            return false;
        }
    }

    public void refreshSession(String sessionId) {
        String sessionKey = SESSION_PREFIX + sessionId;
        
        try {
            if (redisTemplate.hasKey(sessionKey)) {
                redisTemplate.expire(sessionKey, DEFAULT_SESSION_TIMEOUT);
                log.debug("Refreshed session {}", sessionId);
            }
        } catch (Exception e) {
            log.error("Failed to refresh session {}", sessionId, e);
        }
    }

    public long getSessionTTL(String sessionId) {
        String sessionKey = SESSION_PREFIX + sessionId;
        
        try {
            return redisTemplate.getExpire(sessionKey, TimeUnit.SECONDS);
        } catch (Exception e) {
            log.error("Failed to get TTL for session {}", sessionId, e);
            return -1;
        }
    }

    public Set<Object> getUserSessions(UUID userId) {
        String userSessionsKey = USER_SESSIONS_PREFIX + userId.toString();
        
        try {
            return redisTemplate.opsForSet().members(userSessionsKey);
        } catch (Exception e) {
            log.error("Failed to get sessions for user {}", userId, e);
            return Set.of();
        }
    }

    public void storeTokenBlacklist(String token, Duration expiration) {
        String blacklistKey = "blacklist:" + token;
        
        try {
            redisTemplate.opsForValue().set(blacklistKey, "blacklisted", expiration);
            log.debug("Added token to blacklist");
        } catch (Exception e) {
            log.error("Failed to blacklist token", e);
        }
    }

    public boolean isTokenBlacklisted(String token) {
        String blacklistKey = "blacklist:" + token;
        
        try {
            return redisTemplate.hasKey(blacklistKey);
        } catch (Exception e) {
            log.error("Failed to check token blacklist", e);
            return false;
        }
    }
}