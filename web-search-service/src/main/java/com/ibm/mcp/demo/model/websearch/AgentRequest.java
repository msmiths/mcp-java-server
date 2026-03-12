package com.ibm.mcp.demo.model.websearch;

/**
 * Represents a request to the AI agent for web search and analysis.
 */
public class AgentRequest {
    
    private String query;
    private String systemPrompt;
    private Integer maxResults;
    private String searchDepth;
    
    public AgentRequest() {
    }
    
    public AgentRequest(String query) {
        this.query = query;
    }
    
    public String getQuery() {
        return query;
    }
    
    public void setQuery(String query) {
        this.query = query;
    }
    
    public String getSystemPrompt() {
        return systemPrompt;
    }
    
    public void setSystemPrompt(String systemPrompt) {
        this.systemPrompt = systemPrompt;
    }
    
    public Integer getMaxResults() {
        return maxResults;
    }
    
    public void setMaxResults(Integer maxResults) {
        this.maxResults = maxResults;
    }
    
    public String getSearchDepth() {
        return searchDepth;
    }
    
    public void setSearchDepth(String searchDepth) {
        this.searchDepth = searchDepth;
    }
}

// Made with Bob