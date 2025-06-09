package com.bp.api.handlers;

import java.io.IOException;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;

import com.bp.api.services.WebSocketSessionManagerService;

@Component
public class CustomNotificationTextWebSocketHandler extends TextWebSocketHandler {

    @Autowired
    private WebSocketSessionManagerService webSocketSessionManagerService;

    @Override
    public void afterConnectionEstablished(WebSocketSession session) throws Exception {
        if (webSocketSessionManagerService == null) {
            throw new IllegalStateException("sessionManager is null");
        }

        webSocketSessionManagerService.addSession("dataNotificationSession", session);

    }

    @Override
    public void afterConnectionClosed(WebSocketSession session, CloseStatus status) throws Exception {
        session.close(status);
        webSocketSessionManagerService.removeSession(session);
    }

    public void sendTextMessageToUser(WebSocketSession session, String data) throws Exception {

        if (session != null && session.isOpen()) {
            synchronized (session) {
                try {
                    session.sendMessage(new TextMessage(data));
                } catch (IOException e) {
                    throw e;
                }
            }
        }
    }

    private String generateSessionId() {
        return UUID.randomUUID().toString();
    }

    public void sendMessageToAll(WebSocketSession session, String message) throws Exception {
        try {
            session.sendMessage(new TextMessage(message));
        } catch (IOException e) {
            throw e;
        }
    }

    public void closeAllSessions() throws Exception {
        for (WebSocketSession session : this.webSocketSessionManagerService.getAllSessions().values()) {
            if (session.isOpen()) {
                session.close(CloseStatus.NORMAL);
            }
        }
        this.webSocketSessionManagerService.getAllSessions().clear();
    }
}