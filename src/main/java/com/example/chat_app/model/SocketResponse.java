package com.example.chat_app.model;

import java.util.List;

public class SocketResponse {

	private String event;
	private String note;
	private ChatMessage message;
	private List<ChatMessage> messages;
	private List<RoomMember> members;

	public SocketResponse() {
	}

	public String getEvent() {
		return event;
	}

	public void setEvent(String event) {
		this.event = event;
	}

	public String getNote() {
		return note;
	}

	public void setNote(String note) {
		this.note = note;
	}

	public ChatMessage getMessage() {
		return message;
	}

	public void setMessage(ChatMessage message) {
		this.message = message;
	}

	public List<ChatMessage> getMessages() {
		return messages;
	}

	public void setMessages(List<ChatMessage> messages) {
		this.messages = messages;
	}

	public List<RoomMember> getMembers() {
		return members;
	}

	public void setMembers(List<RoomMember> members) {
		this.members = members;
	}
}
