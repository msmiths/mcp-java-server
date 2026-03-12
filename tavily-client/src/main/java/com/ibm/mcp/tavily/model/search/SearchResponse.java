package com.ibm.mcp.tavily.model.search;

import com.ibm.mcp.tavily.model.Usage;
import java.util.List;
import java.util.Map;

/**
 * Response object from the Tavily Search API.
 * 
 * @see <a href="https://docs.tavily.com/documentation/api-reference/endpoint/search">Tavily Search API</a>
 */
public class SearchResponse {
    private String query;
    private String answer;
    private List<ImageResult> images;
    private List<SearchResult> results;
    private Double responseTime;
    private Map<String, Object> autoParameters;
    private Usage usage;
    private String requestId;

    /**
     * Default constructor for JSON-B deserialization.
     */
    public SearchResponse() {
    }

    /**
     * Gets the search query that was executed.
     *
     * @return the search query
     */
    public String getQuery() {
        return query;
    }

    /**
     * Sets the search query that was executed.
     *
     * @param query the search query
     */
    public void setQuery(String query) {
        this.query = query;
    }

    /**
     * Gets the LLM-generated answer to the query (if requested).
     *
     * @return the answer
     */
    public String getAnswer() {
        return answer;
    }

    /**
     * Sets the LLM-generated answer to the query.
     *
     * @param answer the answer
     */
    public void setAnswer(String answer) {
        this.answer = answer;
    }

    /**
     * Gets the list of query-related images (if requested).
     *
     * @return the list of images
     */
    public List<ImageResult> getImages() {
        return images;
    }

    /**
     * Sets the list of query-related images.
     *
     * @param images the list of images
     */
    public void setImages(List<ImageResult> images) {
        this.images = images;
    }

    /**
     * Gets the list of search results, ranked by relevancy.
     *
     * @return the list of search results
     */
    public List<SearchResult> getResults() {
        return results;
    }

    /**
     * Sets the list of search results.
     *
     * @param results the list of search results
     */
    public void setResults(List<SearchResult> results) {
        this.results = results;
    }

    /**
     * Gets the time in seconds it took to complete the request.
     *
     * @return the response time in seconds
     */
    public Double getResponseTime() {
        return responseTime;
    }

    /**
     * Sets the time in seconds it took to complete the request.
     *
     * @param responseTime the response time in seconds
     */
    public void setResponseTime(Double responseTime) {
        this.responseTime = responseTime;
    }

    /**
     * Gets the auto-selected parameters (if auto_parameters was enabled).
     *
     * @return the auto parameters map
     */
    public Map<String, Object> getAutoParameters() {
        return autoParameters;
    }

    /**
     * Sets the auto-selected parameters.
     *
     * @param autoParameters the auto parameters map
     */
    public void setAutoParameters(Map<String, Object> autoParameters) {
        this.autoParameters = autoParameters;
    }

    /**
     * Gets the credit usage details for the request.
     *
     * @return the usage information
     */
    public Usage getUsage() {
        return usage;
    }

    /**
     * Sets the credit usage details for the request.
     *
     * @param usage the usage information
     */
    public void setUsage(Usage usage) {
        this.usage = usage;
    }

    /**
     * Gets the unique request identifier.
     *
     * @return the request ID
     */
    public String getRequestId() {
        return requestId;
    }

    /**
     * Sets the unique request identifier.
     *
     * @param requestId the request ID
     */
    public void setRequestId(String requestId) {
        this.requestId = requestId;
    }
}

// Made with Bob
