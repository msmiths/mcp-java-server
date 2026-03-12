package com.ibm.mcp.demo.model.chatbot;

/**
 * Represents a single message in a chat conversation.
 * The role indicates who sent the message: "user" or "assistant".
 */
public class ChatMessage {

    private String role;
    private String content;

    public ChatMessage() {
    }

    public ChatMessage(String role, String content) {
        this.role = role;
        this.content = content;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    @Override
    public String toString() {
        return "ChatMessage{role='" + role + "', content='" + content + "'}";
    }
}

// Made with Bob