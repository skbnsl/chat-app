package com.example.chat_app.model;

public class RoomMember {

	private String userId;
	private String username;
	private MemberRole role;

	public RoomMember() {
	}

	public RoomMember(String userId, String username, MemberRole role) {
		this.userId = userId;
		this.username = username;
		this.role = role;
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

	public MemberRole getRole() {
		return role;
	}

	public void setRole(MemberRole role) {
		this.role = role;
	}
}
