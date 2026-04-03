package com.example.chat_app.model;

public class ChatMessage {

	private Long id;
	private String username;
	private String text;
	private String createdAt;

	public ChatMessage() {
	}

	public ChatMessage(Long id, String username, String text, String createdAt) {
		this.id = id;
		this.username = username;
		this.text = text;
		this.createdAt = createdAt;
	}

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public String getUsername() {
		return username;
	}

	public void setUsername(String username) {
		this.username = username;
	}

	public String getText() {
		return text;
	}

	public void setText(String text) {
		this.text = text;
	}

	public String getCreatedAt() {
		return createdAt;
	}

	public void setCreatedAt(String createdAt) {
		this.createdAt = createdAt;
	}
}
