package com.ibm.mcp.tavily.model.crawl;

import java.util.List;

import com.ibm.mcp.tavily.model.Usage;

import jakarta.json.bind.annotation.JsonbProperty;

/**
 * Response object from the Tavily Crawl API.
 * 
 * @see <a href="https://docs.tavily.com/documentation/api-reference/endpoint/crawl">Tavily Crawl API</a>
 */
public class CrawlResponse {
    @JsonbProperty("base_url")
    private String baseUrl;
    private List<CrawlResult> results;
    @JsonbProperty("response_time")
    private Double responseTime;
    private Usage usage;
    @JsonbProperty("request_id")
    private String requestId;

    /**
     * Default constructor for JSON-B deserialization.
     */
    public CrawlResponse() {
    }

    /**
     * Gets the base URL that was crawled.
     *
     * @return the base URL
     */
    public String getBaseUrl() {
        return baseUrl;
    }

    /**
     * Sets the base URL that was crawled.
     *
     * @param baseUrl the base URL
     */
    public void setBaseUrl(String baseUrl) {
        this.baseUrl = baseUrl;
    }

    /**
     * Gets the list of extracted content from the crawled URLs.
     *
     * @return the list of crawl results
     */
    public List<CrawlResult> getResults() {
        return results;
    }

    /**
     * Sets the list of extracted content from the crawled URLs.
     *
     * @param results the list of crawl results
     */
    public void setResults(List<CrawlResult> results) {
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
