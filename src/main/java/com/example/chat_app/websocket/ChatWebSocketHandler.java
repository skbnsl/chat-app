package com.example.chat_app.websocket;

import java.io.IOException;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.stereotype.Component;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;

import com.example.chat_app.model.ChatCommand;
import com.example.chat_app.model.ChatMessage;
import com.example.chat_app.model.RoomMember;
import com.example.chat_app.model.SocketResponse;
import com.example.chat_app.service.ChatService;

import tools.jackson.databind.ObjectMapper;

@Component
public class ChatWebSocketHandler extends TextWebSocketHandler {

	private final ObjectMapper objectMapper;
	private final ChatService chatService;
	private final Map<String, WebSocketSession> sessions = new ConcurrentHashMap<>();
	private final Map<String, String> sessionRoomIds = new ConcurrentHashMap<>();

	public ChatWebSocketHandler(ObjectMapper objectMapper, ChatService chatService) {
		this.objectMapper = objectMapper;
		this.chatService = chatService;
	}

	@Override
	public void afterConnectionEstablished(WebSocketSession session) throws Exception {
		sessions.put(session.getId(), session);
		sendToSession(session, buildNoteResponse("system", "Socket connected"));
	}

	@Override
	protected void handleTextMessage(WebSocketSession session, TextMessage textMessage) throws Exception {
		try {
			ChatCommand command = objectMapper.readValue(textMessage.getPayload(), ChatCommand.class);
			String action = command.getAction() == null ? "" : command.getAction().trim().toLowerCase(Locale.ROOT);

			if ("join".equals(action)) {
				handleJoin(session, command);
				return;
			}

			if ("message".equals(action)) {
				handleChatMessage(command);
				return;
			}

			if ("typing".equals(action)) {
				handleTyping(command);
				return;
			}

			sendToSession(session, buildNoteResponse("error", "Unknown action"));
		} catch (IllegalStateException error) {
			sendToSession(session, buildNoteResponse("error", error.getMessage()));
		} catch (Exception error) {
			sendToSession(session, buildNoteResponse("error", "Bad payload"));
		}
	}

	@Override
	public void afterConnectionClosed(WebSocketSession session, CloseStatus status) throws Exception {
		sessions.remove(session.getId());
		sessionRoomIds.remove(session.getId());
	}

	private void handleJoin(WebSocketSession session, ChatCommand command) throws IOException {
		RoomMember member = chatService.joinRoom(command.getRoomId(), command.getUserId(), command.getUsername());
		String roomId = memberRoomId(command.getRoomId());
		sessionRoomIds.put(session.getId(), roomId);

		SocketResponse historyResponse = new SocketResponse();
		historyResponse.setEvent("history");
		historyResponse.setMessages(chatService.getRoomMessages(roomId));
		sendToSession(session, historyResponse);

		broadcastMembers(roomId);
		broadcastToRoom(roomId, buildNoteResponse("system", member.getUsername() + " joined " + roomId));
	}

	private void handleChatMessage(ChatCommand command) throws IOException {
		ChatMessage message = chatService.createMessage(command);
		SocketResponse response = new SocketResponse();
		response.setEvent("message");
		response.setMessage(message);
		broadcastToRoom(message.getRoomId(), response);
	}

	private void handleTyping(ChatCommand command) throws IOException {
		ChatMessage message = chatService.createTypingEvent(command);
		SocketResponse response = new SocketResponse();
		response.setEvent("typing");
		response.setMessage(message);
		broadcastToRoom(message.getRoomId(), response);
	}

	private void broadcastMembers(String roomId) throws IOException {
		SocketResponse response = new SocketResponse();
		response.setEvent("members");
		response.setMembers(chatService.getRoomMembers(roomId));
		broadcastToRoom(roomId, response);
	}

	private void broadcastToRoom(String roomId, SocketResponse response) throws IOException {
		for (Map.Entry<String, WebSocketSession> entry : sessions.entrySet()) {
			String sessionRoomId = sessionRoomIds.get(entry.getKey());
			if (roomId.equals(sessionRoomId) && entry.getValue().isOpen()) {
				sendToSession(entry.getValue(), response);
			}
		}
	}

	private void sendToSession(WebSocketSession session, SocketResponse response) throws IOException {
		if (!session.isOpen()) {
			return;
		}
		session.sendMessage(new TextMessage(objectMapper.writeValueAsString(response)));
	}

	private SocketResponse buildNoteResponse(String event, String note) {
		SocketResponse response = new SocketResponse();
		response.setEvent(event);
		response.setNote(note);
		return response;
	}

	private String memberRoomId(String roomId) {
		if (roomId == null || roomId.isBlank()) {
			return "main-room";
		}
		return roomId.trim().toLowerCase(Locale.ROOT);
	}
}
