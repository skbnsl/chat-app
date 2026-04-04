package com.example.chat_app.controller;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.chat_app.model.ChangeRoleRequest;
import com.example.chat_app.model.ChatMessage;
import com.example.chat_app.model.RoomMember;
import com.example.chat_app.service.ChatService;

@RestController
@RequestMapping("/api/rooms")
public class ChatController {

	private final ChatService chatService;

	public ChatController(ChatService chatService) {
		this.chatService = chatService;
	}

	@GetMapping("/{roomId}/messages")
	public List<ChatMessage> getMessages(@PathVariable String roomId) {
		return chatService.getRoomMessages(roomId);
	}

	@GetMapping("/{roomId}/members")
	public List<RoomMember> getMembers(@PathVariable String roomId) {
		return chatService.getRoomMembers(roomId);
	}

	@PostMapping("/{roomId}/members/{targetUserId}/role")
	public RoomMember updateRole(@PathVariable String roomId, @PathVariable String targetUserId,
			@RequestBody ChangeRoleRequest request) {
		return chatService.changeRole(roomId, request.getActorUserId(), targetUserId, request.getRole());
	}
}
