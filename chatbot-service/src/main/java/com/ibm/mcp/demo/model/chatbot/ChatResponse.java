package com.ibm.mcp.demo.model.chatbot;

/**
 * Represents the response from the chatbot after processing a user message.
 * Contains the assistant's reply along with metadata about the interaction.
 */
public class ChatResponse {

    private String reply;
    private String model;
    private int inputTokens;
    private int outputTokens;

    public ChatResponse() {
    }

    public ChatResponse(String reply, String model, int inputTokens, int outputTokens) {
        this.reply = reply;
        this.model = model;
        this.inputTokens = inputTokens;
        this.outputTokens = outputTokens;
    }

    public String getReply() {
        return reply;
    }

    public void setReply(String reply) {
        this.reply = reply;
    }

    public String getModel() {
        return model;
    }

    public void setModel(String model) {
        this.model = model;
    }

    public int getInputTokens() {
        return inputTokens;
    }

    public void setInputTokens(int inputTokens) {
        this.inputTokens = inputTokens;
    }

    public int getOutputTokens() {
        return outputTokens;
    }

    public void setOutputTokens(int outputTokens) {
        this.outputTokens = outputTokens;
    }

    @Override
    public String toString() {
        return "ChatResponse{reply='" + reply + "', model='" + model +
               "', inputTokens=" + inputTokens + ", outputTokens=" + outputTokens + "}";
    }
}

// Made with Bob