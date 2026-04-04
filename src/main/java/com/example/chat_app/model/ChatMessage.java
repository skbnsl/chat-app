package com.example.chat_app.model;

public class ChatMessage {

	private Long id;
	private String roomId;
	private String userId;
	private String username;
	private String role;
	private String eventType;
	private String messageType;
	private String text;
	private String fileName;
	private String fileUrl;
	private boolean typing;
	private String createdAt;

	public ChatMessage() {
	}

	public ChatMessage(Long id, String roomId, String userId, String username, String role, String eventType,
			String messageType, String text, String fileName, String fileUrl, boolean typing, String createdAt) {
		this.id = id;
		this.roomId = roomId;
		this.userId = userId;
		this.username = username;
		this.role = role;
		this.eventType = eventType;
		this.messageType = messageType;
		this.text = text;
		this.fileName = fileName;
		this.fileUrl = fileUrl;
		this.typing = typing;
		this.createdAt = createdAt;
	}

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public String getRoomId() {
		return roomId;
	}

	public void setRoomId(String roomId) {
		this.roomId = roomId;
	}

	public String getUserId() {
		return userId;
	}

	public void setUserId(String userId) {
		this.userId = userId;
	}

	public String getUsername() {
		return username;
	}

	public void setUsername(String username) {
		this.username = username;
	}

	public String getRole() {
		return role;
	}

	public void setRole(String role) {
		this.role = role;
	}

	public String getEventType() {
		return eventType;
	}

	public void setEventType(String eventType) {
		this.eventType = eventType;
	}

	public String getMessageType() {
		return messageType;
	}

	public void setMessageType(String messageType) {
		this.messageType = messageType;
	}

	public String getText() {
		return text;
	}

	public void setText(String text) {
		this.text = text;
	}

	public String getFileName() {
		return fileName;
	}

	public void setFileName(String fileName) {
		this.fileName = fileName;
	}

	public String getFileUrl() {
		return fileUrl;
	}

	public void setFileUrl(String fileUrl) {
		this.fileUrl = fileUrl;
	}

	public boolean isTyping() {
		return typing;
	}

	public void setTyping(boolean typing) {
		this.typing = typing;
	}

	public String getCreatedAt() {
		return createdAt;
	}

	public void setCreatedAt(String createdAt) {
		this.createdAt = createdAt;
	}
}
