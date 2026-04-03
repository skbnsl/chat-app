package com.example.chat_app.controller;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.chat_app.model.ChatMessage;
import com.example.chat_app.model.CreateMessageRequest;
import com.example.chat_app.service.ChatService;

@RestController
@RequestMapping("/api/messages")
public class ChatController {

	private final ChatService chatService;

	public ChatController(ChatService chatService) {
		this.chatService = chatService;
	}

	@GetMapping
	public List<ChatMessage> getMessages() {
		return chatService.getAllMessages();
	}

	@PostMapping
	public ChatMessage createMessage(@RequestBody CreateMessageRequest request) {
		return chatService.addMessage(request);
	}
}
