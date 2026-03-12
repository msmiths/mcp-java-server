package com.ibm.mcp.tavily.model.extract;

import com.ibm.mcp.tavily.model.Usage;
import java.util.List;

/**
 * Response object from the Tavily Extract API.
 * 
 * @see <a href="https://docs.tavily.com/documentation/api-reference/endpoint/extract">Tavily Extract API</a>
 */
public class ExtractResponse {
    private List<ExtractResult> results;
    private List<FailedResult> failedResults;
    private Double responseTime;
    private Usage usage;
    private String requestId;

    /**
     * Default constructor for JSON-B deserialization.
     */
    public ExtractResponse() {
    }

    /**
     * Gets the list of successfully extracted content.
     *
     * @return the list of extraction results
     */
    public List<ExtractResult> getResults() {
        return results;
    }

    /**
     * Sets the list of successfully extracted content.
     *
     * @param results the list of extraction results
     */
    public void setResults(List<ExtractResult> results) {
        this.results = results;
    }

    /**
     * Gets the list of URLs that could not be processed.
     *
     * @return the list of failed results
     */
    public List<FailedResult> getFailedResults() {
        return failedResults;
    }

    /**
     * Sets the list of URLs that could not be processed.
     *
     * @param failedResults the list of failed results
     */
    public void setFailedResults(List<FailedResult> failedResults) {
        this.failedResults = failedResults;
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
