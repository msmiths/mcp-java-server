package com.ibm.mcp.tavily.model.map;

import com.ibm.mcp.tavily.model.Usage;

import jakarta.json.bind.annotation.JsonbProperty;

import java.util.List;

/**
 * Response object from the Tavily Map API.
 * 
 * @see <a href="https://docs.tavily.com/documentation/api-reference/endpoint/map">Tavily Map API</a>
 */
public class MapResponse {
    @JsonbProperty("base_url")
    private String baseUrl;
    private List<String> results;
    @JsonbProperty("response_time")
    private Double responseTime;
    private Usage usage;
    @JsonbProperty("request_id")
    private String requestId;

    /**
     * Default constructor for JSON-B deserialization.
     */
    public MapResponse() {
    }

    /**
     * Gets the base URL that was mapped.
     *
     * @return the base URL
     */
    public String getBaseUrl() {
        return baseUrl;
    }

    /**
     * Sets the base URL that was mapped.
     *
     * @param baseUrl the base URL
     */
    public void setBaseUrl(String baseUrl) {
        this.baseUrl = baseUrl;
    }

    /**
     * Gets the list of URLs that were discovered during the mapping.
     *
     * @return the list of discovered URLs
     */
    public List<String> getResults() {
        return results;
    }

    /**
     * Sets the list of URLs that were discovered during the mapping.
     *
     * @param results the list of discovered URLs
     */
    public void setResults(List<String> results) {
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
