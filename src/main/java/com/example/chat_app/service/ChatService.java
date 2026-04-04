package com.example.chat_app.service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import org.springframework.stereotype.Service;

import com.example.chat_app.model.ChatCommand;
import com.example.chat_app.model.ChatMessage;
import com.example.chat_app.model.MemberRole;
import com.example.chat_app.model.RoomMember;

@Service
public class ChatService {

	private final Map<String, List<ChatMessage>> roomMessages = new LinkedHashMap<>();
	private final Map<String, LinkedHashMap<String, RoomMember>> roomMembers = new LinkedHashMap<>();
	private Long nextId = 1L;

	public synchronized RoomMember joinRoom(String roomId, String userId, String username) {
		String safeRoomId = normalizeRoomId(roomId);
		String safeUserId = normalizeUserId(userId);
		String safeUsername = normalizeUsername(username);

		LinkedHashMap<String, RoomMember> members = roomMembers.computeIfAbsent(safeRoomId,
				key -> new LinkedHashMap<>());

		RoomMember member = members.get(safeUserId);
		if (member == null) {
			MemberRole role = members.isEmpty() ? MemberRole.ADMIN : MemberRole.WRITE;
			member = new RoomMember(safeUserId, safeUsername, role);
			members.put(safeUserId, member);
		} else {
			member.setUsername(safeUsername);
		}

		roomMessages.computeIfAbsent(safeRoomId, key -> new ArrayList<>());
		return member;
	}

	public synchronized List<ChatMessage> getRoomMessages(String roomId) {
		String safeRoomId = normalizeRoomId(roomId);
		List<ChatMessage> messages = roomMessages.computeIfAbsent(safeRoomId, key -> new ArrayList<>());
		return new ArrayList<>(messages);
	}

	public synchronized List<RoomMember> getRoomMembers(String roomId) {
		String safeRoomId = normalizeRoomId(roomId);
		Map<String, RoomMember> members = roomMembers.computeIfAbsent(safeRoomId, key -> new LinkedHashMap<>());
		return new ArrayList<>(members.values());
	}

	public synchronized ChatMessage createMessage(ChatCommand command) {
		String safeRoomId = normalizeRoomId(command.getRoomId());
		RoomMember member = getExistingMember(safeRoomId, command.getUserId());
		if (member.getRole() == MemberRole.READ) {
			throw new IllegalStateException("Read only member cannot send messages");
		}

		ChatMessage message = buildBaseMessage(command, member);
		message.setEventType("MESSAGE");
		message.setMessageType(normalizeMessageType(command.getMessageType()));
		message.setText(command.getText());
		message.setFileName(command.getFileName());
		message.setFileUrl(command.getFileUrl());
		message.setTyping(false);

		roomMessages.computeIfAbsent(safeRoomId, key -> new ArrayList<>()).add(message);
		return message;
	}

	public synchronized ChatMessage createTypingEvent(ChatCommand command) {
		String safeRoomId = normalizeRoomId(command.getRoomId());
		RoomMember member = getExistingMember(safeRoomId, command.getUserId());
		if (member.getRole() == MemberRole.READ) {
			throw new IllegalStateException("Read only member cannot type in the room");
		}

		ChatMessage message = buildBaseMessage(command, member);
		message.setEventType("TYPING");
		message.setMessageType("TEXT");
		message.setTyping(command.isTyping());
		message.setText(command.isTyping() ? member.getUsername() + " is typing..." : "");
		return message;
	}

	public synchronized RoomMember changeRole(String roomId, String actorUserId, String targetUserId, MemberRole role) {
		String safeRoomId = normalizeRoomId(roomId);
		RoomMember actor = getExistingMember(safeRoomId, actorUserId);
		if (actor.getRole() != MemberRole.ADMIN) {
			throw new IllegalStateException("Only admin can change member roles");
		}

		RoomMember target = getExistingMember(safeRoomId, targetUserId);
		target.setRole(role == null ? MemberRole.READ : role);
		return target;
	}

	private ChatMessage buildBaseMessage(ChatCommand command, RoomMember member) {
		ChatMessage message = new ChatMessage();
		message.setId(nextId++);
		message.setRoomId(normalizeRoomId(command.getRoomId()));
		message.setUserId(member.getUserId());
		message.setUsername(member.getUsername());
		message.setRole(member.getRole().name());
		message.setCreatedAt(LocalDateTime.now().withNano(0).toString());
		return message;
	}

	private RoomMember getExistingMember(String roomId, String userId) {
		Map<String, RoomMember> members = roomMembers.computeIfAbsent(roomId, key -> new LinkedHashMap<>());
		String safeUserId = normalizeUserId(userId);
		RoomMember member = members.get(safeUserId);
		if (member == null) {
			throw new IllegalStateException("Join the room before sending anything");
		}
		return member;
	}

	private String normalizeRoomId(String roomId) {
		if (roomId == null || roomId.isBlank()) {
			return "main-room";
		}
		return roomId.trim().toLowerCase(Locale.ROOT);
	}

	private String normalizeUserId(String userId) {
		if (userId == null || userId.isBlank()) {
			return "guest-" + System.currentTimeMillis();
		}
		return userId.trim();
	}

	private String normalizeUsername(String username) {
		if (username == null || username.isBlank()) {
			return "Guest";
		}
		return username.trim();
	}

	private String normalizeMessageType(String messageType) {
		if (messageType == null || messageType.isBlank()) {
			return "TEXT";
		}
		return messageType.trim().toUpperCase(Locale.ROOT);
	}
}
