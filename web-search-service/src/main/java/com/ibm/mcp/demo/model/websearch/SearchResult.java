package com.ibm.mcp.demo.model.websearch;

/**
 * Represents a single search result from Tavily API.
 */
public class SearchResult {
    
    private String title;
    private String url;
    private String content;
    private Double score;
    private String rawContent;
    
    public SearchResult() {
    }
    
    public String getTitle() {
        return title;
    }
    
    public void setTitle(String title) {
        this.title = title;
    }
    
    public String getUrl() {
        return url;
    }
    
    public void setUrl(String url) {
        this.url = url;
    }
    
    public String getContent() {
        return content;
    }
    
    public void setContent(String content) {
        this.content = content;
    }
    
    public Double getScore() {
        return score;
    }
    
    public void setScore(Double score) {
        this.score = score;
    }
    
    public String getRawContent() {
        return rawContent;
    }
    
    public void setRawContent(String rawContent) {
        this.rawContent = rawContent;
    }
}

// Made with Bob