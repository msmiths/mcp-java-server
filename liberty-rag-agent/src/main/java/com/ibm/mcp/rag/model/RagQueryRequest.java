package com.ibm.mcp.rag.model;

import java.util.Objects;

/**
 * Represents a request to query the RAG agent for WebSphere Liberty documentation.
 * 
 * <p>This class encapsulates the user's question and optional parameters that
 * control how the RAG system retrieves and generates responses.</p>
 * 
 * <p>Example usage:</p>
 * <pre>{@code
 * RagQueryRequest request = new RagQueryRequest();
 * request.setQuery("How do I configure SSL in WebSphere Liberty?");
 * request.setMaxResults(5);
 * request.setIncludeSources(true);
 * }</pre>
 * 
 * @author IBM MCP Team
 * @version 1.0.0
 */
public class RagQueryRequest {
    
    /**
     * The user's question or query about WebSphere Liberty.
     */
    private String query;
    
    /**
     * The maximum number of relevant document chunks to retrieve.
     * Default is 5.
     */
    private int maxResults = 5;
    
    /**
     * Whether to include source URLs in the response.
     * Default is true.
     */
    private boolean includeSources = true;
    
    /**
     * Optional category filter to limit search to specific documentation sections.
     */
    private String categoryFilter;
    
    /**
     * Default constructor for JSON-B deserialization.
     */
    public RagQueryRequest() {
    }
    
    /**
     * Constructs a new RagQueryRequest with the specified query.
     * 
     * @param query the user's question about WebSphere Liberty
     */
    public RagQueryRequest(String query) {
        this.query = query;
    }
    
    /**
     * Gets the user's query.
     * 
     * @return the query string
     */
    public String getQuery() {
        return query;
    }
    
    /**
     * Sets the user's query.
     * 
     * @param query the query string to set
     */
    public void setQuery(String query) {
        this.query = query;
    }
    
    /**
     * Gets the maximum number of results to retrieve.
     * 
     * @return the maximum number of results
     */
    public int getMaxResults() {
        return maxResults;
    }
    
    /**
     * Sets the maximum number of results to retrieve.
     * 
     * @param maxResults the maximum number of results (must be positive)
     * @throws IllegalArgumentException if maxResults is less than 1
     */
    public void setMaxResults(int maxResults) {
        if (maxResults < 1) {
            throw new IllegalArgumentException("maxResults must be at least 1");
        }
        this.maxResults = maxResults;
    }
    
    /**
     * Checks whether source URLs should be included in the response.
     * 
     * @return true if sources should be included, false otherwise
     */
    public boolean isIncludeSources() {
        return includeSources;
    }
    
    /**
     * Sets whether source URLs should be included in the response.
     * 
     * @param includeSources true to include sources, false otherwise
     */
    public void setIncludeSources(boolean includeSources) {
        this.includeSources = includeSources;
    }
    
    /**
     * Gets the category filter for limiting search scope.
     * 
     * @return the category filter, or null if no filter is applied
     */
    public String getCategoryFilter() {
        return categoryFilter;
    }
    
    /**
     * Sets the category filter for limiting search scope.
     * 
     * @param categoryFilter the category to filter by (e.g., "security", "configuration")
     */
    public void setCategoryFilter(String categoryFilter) {
        this.categoryFilter = categoryFilter;
    }
    
    /**
     * Validates that the request contains all required fields.
     * 
     * @throws IllegalStateException if the query is null or empty
     */
    public void validate() {
        if (query == null || query.trim().isEmpty()) {
            throw new IllegalStateException("Query cannot be null or empty");
        }
    }
    
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        RagQueryRequest that = (RagQueryRequest) o;
        return maxResults == that.maxResults &&
               includeSources == that.includeSources &&
               Objects.equals(query, that.query) &&
               Objects.equals(categoryFilter, that.categoryFilter);
    }
    
    @Override
    public int hashCode() {
        return Objects.hash(query, maxResults, includeSources, categoryFilter);
    }
    
    @Override
    public String toString() {
        return "RagQueryRequest{" +
               "query='" + query + '\'' +
               ", maxResults=" + maxResults +
               ", includeSources=" + includeSources +
               ", categoryFilter='" + categoryFilter + '\'' +
               '}';
    }
}

// Made with Bob