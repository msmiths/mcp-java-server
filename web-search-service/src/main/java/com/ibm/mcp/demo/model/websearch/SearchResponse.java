package com.ibm.mcp.demo.model.websearch;

import java.util.List;

/**
 * Represents the response from Tavily API search.
 */
public class SearchResponse {
    
    private String query;
    private List<SearchResult> results;
    private String answer;
    private List<String> images;
    private Double responseTime;
    
    public SearchResponse() {
    }
    
    public String getQuery() {
        return query;
    }
    
    public void setQuery(String query) {
        this.query = query;
    }
    
    public List<SearchResult> getResults() {
        return results;
    }
    
    public void setResults(List<SearchResult> results) {
        this.results = results;
    }
    
    public String getAnswer() {
        return answer;
    }
    
    public void setAnswer(String answer) {
        this.answer = answer;
    }
    
    public List<String> getImages() {
        return images;
    }
    
    public void setImages(List<String> images) {
        this.images = images;
    }
    
    public Double getResponseTime() {
        return responseTime;
    }
    
    public void setResponseTime(Double responseTime) {
        this.responseTime = responseTime;
    }
}

// Made with Bob