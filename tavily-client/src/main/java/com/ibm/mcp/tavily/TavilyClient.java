package com.ibm.mcp.tavily;

import com.ibm.mcp.tavily.model.search.SearchRequest;
import com.ibm.mcp.tavily.model.search.SearchResponse;
import com.ibm.mcp.tavily.model.extract.ExtractRequest;
import com.ibm.mcp.tavily.model.extract.ExtractResponse;
import com.ibm.mcp.tavily.model.crawl.CrawlRequest;
import com.ibm.mcp.tavily.model.crawl.CrawlResponse;
import com.ibm.mcp.tavily.model.map.MapRequest;
import com.ibm.mcp.tavily.model.map.MapResponse;

import jakarta.json.bind.Jsonb;
import jakarta.json.bind.JsonbBuilder;
import jakarta.json.bind.JsonbConfig;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

/**
 * Java client for the Tavily REST APIs.
 * Provides methods to invoke the search, extract, crawl, and map APIs.
 * 
 * <p>Example usage:</p>
 * <pre>{@code
 * TavilyClient client = new TavilyClient("tvly-YOUR_API_KEY");
 * 
 * SearchRequest request = new SearchRequest("Who is Leo Messi?");
 * request.setMaxResults(5);
 * SearchResponse response = client.search(request);
 * }</pre>
 * 
 * @see <a href="https://docs.tavily.com/documentation/api-reference/introduction">Tavily API Documentation</a>
 */
public class TavilyClient {
    private static final Logger logger = LoggerFactory.getLogger(TavilyClient.class);
    
    private static final String DEFAULT_BASE_URL = "https://api.tavily.com";
    private static final String SEARCH_ENDPOINT = "/search";
    private static final String EXTRACT_ENDPOINT = "/extract";
    private static final String CRAWL_ENDPOINT = "/crawl";
    private static final String MAP_ENDPOINT = "/map";
    
    private final String apiKey;
    private final String baseUrl;
    private final HttpClient httpClient;
    private final Jsonb jsonb;

    /**
     * Constructs a new TavilyClient with the specified API key.
     * Uses the default base URL (https://api.tavily.com).
     *
     * @param apiKey the Tavily API key (e.g., "tvly-YOUR_API_KEY")
     * @throws IllegalArgumentException if apiKey is null or empty
     */
    public TavilyClient(String apiKey) {
        this(apiKey, DEFAULT_BASE_URL);
    }

    /**
     * Constructs a new TavilyClient with the specified API key and base URL.
     *
     * @param apiKey the Tavily API key (e.g., "tvly-YOUR_API_KEY")
     * @param baseUrl the base URL for the Tavily API
     * @throws IllegalArgumentException if apiKey or baseUrl is null or empty
     */
    public TavilyClient(String apiKey, String baseUrl) {
        if (apiKey == null || apiKey.trim().isEmpty()) {
            throw new IllegalArgumentException("API key cannot be null or empty");
        }
        if (baseUrl == null || baseUrl.trim().isEmpty()) {
            throw new IllegalArgumentException("Base URL cannot be null or empty");
        }
        
        this.apiKey = apiKey;
        this.baseUrl = baseUrl;
        this.httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(30))
                .build();
        
        JsonbConfig config = new JsonbConfig()
                .withNullValues(false)
                .withFormatting(false);
        this.jsonb = JsonbBuilder.create(config);
    }

    /**
     * Executes a search query using the Tavily Search API.
     * 
     * <p>The Search API aggregates up to 20 sites per call and uses AI to score,
     * filter, and rank the most relevant sources and content.</p>
     *
     * @param request the search request parameters
     * @return the search response containing results
     * @throws TavilyException if the API call fails
     * @throws IllegalArgumentException if request is null
     * @see <a href="https://docs.tavily.com/documentation/api-reference/endpoint/search">Tavily Search API</a>
     */
    public SearchResponse search(SearchRequest request) throws TavilyException {
        if (request == null) {
            throw new IllegalArgumentException("Search request cannot be null");
        }
        
        logger.debug("Executing search query: {}", request.getQuery());
        return executeRequest(SEARCH_ENDPOINT, request, SearchResponse.class);
    }

    /**
     * Extracts content from one or more specified URLs using the Tavily Extract API.
     * 
     * <p>The Extract API retrieves and parses content from web pages, returning
     * clean, structured data in markdown or text format.</p>
     *
     * @param request the extract request parameters
     * @return the extract response containing extracted content
     * @throws TavilyException if the API call fails
     * @throws IllegalArgumentException if request is null
     * @see <a href="https://docs.tavily.com/documentation/api-reference/endpoint/extract">Tavily Extract API</a>
     */
    public ExtractResponse extract(ExtractRequest request) throws TavilyException {
        if (request == null) {
            throw new IllegalArgumentException("Extract request cannot be null");
        }
        
        logger.debug("Executing extract for URLs: {}", request.getUrls());
        return executeRequest(EXTRACT_ENDPOINT, request, ExtractResponse.class);
    }

    /**
     * Crawls a website starting from a root URL using the Tavily Crawl API.
     * 
     * <p>The Crawl API is a graph-based website traversal tool that can explore
     * hundreds of paths in parallel with built-in extraction and intelligent discovery.</p>
     *
     * @param request the crawl request parameters
     * @return the crawl response containing extracted content from crawled pages
     * @throws TavilyException if the API call fails
     * @throws IllegalArgumentException if request is null
     * @see <a href="https://docs.tavily.com/documentation/api-reference/endpoint/crawl">Tavily Crawl API</a>
     */
    public CrawlResponse crawl(CrawlRequest request) throws TavilyException {
        if (request == null) {
            throw new IllegalArgumentException("Crawl request cannot be null");
        }
        
        logger.debug("Executing crawl for URL: {}", request.getUrl());
        return executeRequest(CRAWL_ENDPOINT, request, CrawlResponse.class);
    }

    /**
     * Maps a website to discover all indexed URLs using the Tavily Map API.
     * 
     * <p>The Map API traverses websites like a graph and can explore hundreds of
     * paths in parallel with intelligent discovery to generate comprehensive site maps.</p>
     *
     * @param request the map request parameters
     * @return the map response containing discovered URLs
     * @throws TavilyException if the API call fails
     * @throws IllegalArgumentException if request is null
     * @see <a href="https://docs.tavily.com/documentation/api-reference/endpoint/map">Tavily Map API</a>
     */
    public MapResponse map(MapRequest request) throws TavilyException {
        if (request == null) {
            throw new IllegalArgumentException("Map request cannot be null");
        }
        
        logger.debug("Executing map for URL: {}", request.getUrl());
        return executeRequest(MAP_ENDPOINT, request, MapResponse.class);
    }

    /**
     * Executes an HTTP POST request to the specified endpoint.
     *
     * @param endpoint the API endpoint path
     * @param requestBody the request body object
     * @param responseType the expected response type class
     * @param <T> the response type
     * @return the deserialized response object
     * @throws TavilyException if the request fails
     */
    private <T> T executeRequest(String endpoint, Object requestBody, Class<T> responseType) 
            throws TavilyException {
        try {
            String requestJson = jsonb.toJson(requestBody);
            logger.debug("Request JSON: {}", requestJson);
            
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(baseUrl + endpoint))
                    .header("Content-Type", "application/json")
                    .header("Authorization", "Bearer " + apiKey)
                    .POST(HttpRequest.BodyPublishers.ofString(requestJson))
                    .timeout(Duration.ofMinutes(3))
                    .build();
            
            HttpResponse<String> response = httpClient.send(
            	request, 
                HttpResponse.BodyHandlers.ofString()
            );
            
            logger.debug("Response status: {}", response.statusCode());
            logger.debug("Response body: {}", response.body());
            // logger.trace("Response body: {}", response.body());
            
            if (response.statusCode() >= 200 && response.statusCode() < 300) {
                return jsonb.fromJson(response.body(), responseType);
            } else {
                String errorMessage = String.format("API request failed with status %d: %s",
                        response.statusCode(), response.body());
                throw new TavilyException(errorMessage, response.statusCode(), response.body());
            }
            
        } catch (IOException e) {
            throw new TavilyException("Failed to execute API request: " + e.getMessage(), e);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new TavilyException("API request was interrupted: " + e.getMessage(), e);
        } catch (Exception e) {
            if (e instanceof TavilyException) {
                throw (TavilyException) e;
            }
            throw new TavilyException("Unexpected error during API request: " + e.getMessage(), e);
        }
    }

    /**
     * Closes the HTTP client and releases resources.
     * This method should be called when the client is no longer needed.
     */
    public void close() {
        try {
            if (jsonb != null) {
                jsonb.close();
            }
        } catch (Exception e) {
            logger.warn("Error closing JSON-B instance", e);
        }
    }
}

// Made with Bob
