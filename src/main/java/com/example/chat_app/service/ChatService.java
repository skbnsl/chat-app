package com.example.chat_app.service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Service;

import com.example.chat_app.model.ChatMessage;
import com.example.chat_app.model.CreateMessageRequest;

@Service
public class ChatService {

	private final List<ChatMessage> messages = new ArrayList<>();
	private Long nextId = 1L;

	public List<ChatMessage> getAllMessages() {
		return messages;
	}

	public ChatMessage addMessage(CreateMessageRequest request) {
		ChatMessage message = new ChatMessage();
		message.setId(nextId++);
		message.setUsername(request.getUsername());
		message.setText(request.getText());
		message.setCreatedAt(LocalDateTime.now().withNano(0).toString());
		messages.add(message);
		return message;
	}
}
