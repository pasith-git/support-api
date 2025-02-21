package com.bp.billWeb.services;

import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

import org.springframework.stereotype.Service;
import org.springframework.web.socket.WebSocketSession;

@Service
public class WebSocketSessionManagerService {

    private final ConcurrentMap<String, WebSocketSession> sessionMap = new ConcurrentHashMap<>();
    

    public void addSession(String sessionId, WebSocketSession session) {
        sessionMap.put(sessionId, session);
    }

    public void removeSession(WebSocketSession session) {
        sessionMap.remove(session.getId());
    }

    public WebSocketSession getSession(String sessionId) {
        return sessionMap.get(sessionId);
    }

    public ConcurrentMap<String, WebSocketSession> getAllSessions() {
        return sessionMap;
    }
}
