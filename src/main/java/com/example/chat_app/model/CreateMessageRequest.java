package com.example.chat_app.model;

public class CreateMessageRequest {

	private String username;
	private String text;

	public CreateMessageRequest() {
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
}
