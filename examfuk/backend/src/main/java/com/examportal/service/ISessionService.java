package com.examportal.service;

import java.time.Duration;
import java.util.Set;
import java.util.UUID;

public interface ISessionService {
    void createSession(String sessionId, UUID userId, Object sessionData);
    Object getSession(String sessionId);
    void updateSession(String sessionId, Object sessionData);
    void deleteSession(String sessionId);
    void deleteUserSessions(UUID userId);
    boolean isSessionValid(String sessionId);
    void refreshSession(String sessionId);
    long getSessionTTL(String sessionId);
    Set<Object> getUserSessions(UUID userId);
    void storeTokenBlacklist(String token, Duration expiration);
    boolean isTokenBlacklisted(String token);
}
