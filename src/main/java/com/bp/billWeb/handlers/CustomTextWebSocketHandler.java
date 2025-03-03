package com.bp.billWeb.handlers;

import java.io.IOException;
import java.nio.ByteBuffer;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.BinaryMessage;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;

import com.bp.billWeb.services.WebSocketSessionManagerService;

@Component
public class CustomTextWebSocketHandler extends TextWebSocketHandler {

	@Autowired
	private WebSocketSessionManagerService webSocketSessionManagerService;

	@Override
	public void afterConnectionEstablished(WebSocketSession session) throws Exception {
		if (webSocketSessionManagerService == null) {
			throw new IllegalStateException("sessionManager is null");
		}

		webSocketSessionManagerService.addSession("sessionId", session);

		String sessionId = generateSessionId();

		webSocketSessionManagerService.addSession(sessionId, session);

		session.getAttributes().put("sessionId", sessionId);

		System.out.println(session);
	}

	@Override
	public void afterConnectionClosed(WebSocketSession session, CloseStatus status) throws Exception {
		webSocketSessionManagerService.removeSession(session);
	}

	public void sendBinaryMessageToUser(WebSocketSession session, byte[] data) {

		System.out.println(session);

		if (session != null && session.isOpen()) {
			synchronized (session) {
				try {
					session.sendMessage(new BinaryMessage(ByteBuffer.wrap(data)));
				} catch (IOException e) {
					e.printStackTrace();
				}
			}
		}
	}

	public void sendTextMessageToUser(WebSocketSession session, String data) {

		System.out.println(session);

		if (session != null && session.isOpen()) {
			synchronized (session) {
				try {
					session.sendMessage(new TextMessage(data));
				} catch (IOException e) {
					e.printStackTrace();
				}
			}
		}
	}

	private String generateSessionId() {
		return UUID.randomUUID().toString();
	}

	public void sendMessageToAll(WebSocketSession session, String message) {
		try {
			session.sendMessage(new TextMessage(message));
		} catch (IOException e) {
			e.printStackTrace();
		}
	}

	public void closeAllSessions() throws Exception {
		for (WebSocketSession session : this.webSocketSessionManagerService.getAllSessions().values()) {
			if (session.isOpen()) {
				session.close(CloseStatus.NORMAL);
				System.out.println("WebSocket closed: " + session.getId());
			}
		}
		this.webSocketSessionManagerService.getAllSessions().clear();
	}
}