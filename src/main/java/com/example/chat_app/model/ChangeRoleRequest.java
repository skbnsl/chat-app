package com.example.chat_app.model;

public class ChangeRoleRequest {

	private String actorUserId;
	private MemberRole role;

	public ChangeRoleRequest() {
	}

	public String getActorUserId() {
		return actorUserId;
	}

	public void setActorUserId(String actorUserId) {
		this.actorUserId = actorUserId;
	}

	public MemberRole getRole() {
		return role;
	}

	public void setRole(MemberRole role) {
		this.role = role;
	}
}
