package com.ibm.mcp.demo.model.websearch;

import java.util.List;

/**
 * Represents the response from the AI agent after processing a web search query.
 */
public class AgentResponse {
    
    private String answer;
    private String reasoning;
    private List<SearchResult> sources;
    private String model;
    private int inputTokens;
    private int outputTokens;
    
    public AgentResponse() {
    }
    
    public AgentResponse(String answer, String reasoning, List<SearchResult> sources, 
                        String model, int inputTokens, int outputTokens) {
        this.answer = answer;
        this.reasoning = reasoning;
        this.sources = sources;
        this.model = model;
        this.inputTokens = inputTokens;
        this.outputTokens = outputTokens;
    }
    
    public String getAnswer() {
        return answer;
    }
    
    public void setAnswer(String answer) {
        this.answer = answer;
    }
    
    public String getReasoning() {
        return reasoning;
    }
    
    public void setReasoning(String reasoning) {
        this.reasoning = reasoning;
    }
    
    public List<SearchResult> getSources() {
        return sources;
    }
    
    public void setSources(List<SearchResult> sources) {
        this.sources = sources;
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
}

// Made with Bob