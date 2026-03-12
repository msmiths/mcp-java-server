package com.ibm.mcp.tavily;

import com.ibm.mcp.tavily.model.search.SearchRequest;
import com.ibm.mcp.tavily.model.search.SearchResponse;
import com.ibm.mcp.tavily.model.extract.ExtractRequest;
import com.ibm.mcp.tavily.model.extract.ExtractResponse;
import com.ibm.mcp.tavily.model.crawl.CrawlRequest;
import com.ibm.mcp.tavily.model.crawl.CrawlResponse;
import com.ibm.mcp.tavily.model.map.MapRequest;
import com.ibm.mcp.tavily.model.map.MapResponse;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;

import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for TavilyClient.
 * 
 * Note: These tests verify the client's behavior with mock data and error handling.
 * They do not make actual API calls to avoid consuming API credits during testing.
 */
class TavilyClientTest {

    private TavilyClient client;
    private static final String TEST_API_KEY = "tvly-test-key-12345";

    @BeforeEach
    void setUp() {
        client = new TavilyClient(TEST_API_KEY);
    }

    @Test
    @DisplayName("Constructor should throw exception for null API key")
    void testConstructorNullApiKey() {
        assertThrows(IllegalArgumentException.class, () -> {
            new TavilyClient(null);
        });
    }

    @Test
    @DisplayName("Constructor should throw exception for empty API key")
    void testConstructorEmptyApiKey() {
        assertThrows(IllegalArgumentException.class, () -> {
            new TavilyClient("");
        });
    }

    @Test
    @DisplayName("Constructor should throw exception for null base URL")
    void testConstructorNullBaseUrl() {
        assertThrows(IllegalArgumentException.class, () -> {
            new TavilyClient(TEST_API_KEY, null);
        });
    }

    @Test
    @DisplayName("Constructor should throw exception for empty base URL")
    void testConstructorEmptyBaseUrl() {
        assertThrows(IllegalArgumentException.class, () -> {
            new TavilyClient(TEST_API_KEY, "");
        });
    }

    @Test
    @DisplayName("Constructor should accept valid API key")
    void testConstructorValidApiKey() {
        assertDoesNotThrow(() -> {
            TavilyClient testClient = new TavilyClient(TEST_API_KEY);
            assertNotNull(testClient);
        });
    }

    @Test
    @DisplayName("Constructor should accept valid API key and base URL")
    void testConstructorValidApiKeyAndBaseUrl() {
        assertDoesNotThrow(() -> {
            TavilyClient testClient = new TavilyClient(TEST_API_KEY, "https://api.tavily.com");
            assertNotNull(testClient);
        });
    }

    @Test
    @DisplayName("Search should throw exception for null request")
    void testSearchNullRequest() {
        assertThrows(IllegalArgumentException.class, () -> {
            client.search(null);
        });
    }

    @Test
    @DisplayName("Search request should be properly constructed")
    void testSearchRequestConstruction() {
        SearchRequest request = new SearchRequest("test query");
        request.setMaxResults(5);
        request.setSearchDepth("basic");
        request.setIncludeAnswer(true);
        
        assertEquals("test query", request.getQuery());
        assertEquals(5, request.getMaxResults());
        assertEquals("basic", request.getSearchDepth());
        assertEquals(true, request.getIncludeAnswer());
    }

    @Test
    @DisplayName("Extract should throw exception for null request")
    void testExtractNullRequest() {
        assertThrows(IllegalArgumentException.class, () -> {
            client.extract(null);
        });
    }

    @Test
    @DisplayName("Extract request should be properly constructed with single URL")
    void testExtractRequestConstructionSingleUrl() {
        ExtractRequest request = new ExtractRequest("https://example.com");
        request.setFormat("markdown");
        request.setIncludeImages(true);
        
        assertEquals("https://example.com", request.getUrls());
        assertEquals("markdown", request.getFormat());
        assertTrue(request.getIncludeImages());
    }

    @Test
    @DisplayName("Extract request should be properly constructed with multiple URLs")
    void testExtractRequestConstructionMultipleUrls() {
        List<String> urls = Arrays.asList("https://example1.com", "https://example2.com");
        ExtractRequest request = new ExtractRequest(urls);
        request.setExtractDepth("advanced");
        
        assertEquals(urls, request.getUrls());
        assertEquals("advanced", request.getExtractDepth());
    }

    @Test
    @DisplayName("Crawl should throw exception for null request")
    void testCrawlNullRequest() {
        assertThrows(IllegalArgumentException.class, () -> {
            client.crawl(null);
        });
    }

    @Test
    @DisplayName("Crawl request should be properly constructed")
    void testCrawlRequestConstruction() {
        CrawlRequest request = new CrawlRequest("https://example.com");
        request.setMaxDepth(2);
        request.setMaxBreadth(10);
        request.setLimit(50);
        request.setInstructions("Find all documentation pages");
        
        assertEquals("https://example.com", request.getUrl());
        assertEquals(2, request.getMaxDepth());
        assertEquals(10, request.getMaxBreadth());
        assertEquals(50, request.getLimit());
        assertEquals("Find all documentation pages", request.getInstructions());
    }

    @Test
    @DisplayName("Map should throw exception for null request")
    void testMapNullRequest() {
        assertThrows(IllegalArgumentException.class, () -> {
            client.map(null);
        });
    }

    @Test
    @DisplayName("Map request should be properly constructed")
    void testMapRequestConstruction() {
        MapRequest request = new MapRequest("https://example.com");
        request.setMaxDepth(3);
        request.setLimit(100);
        request.setAllowExternal(false);
        
        assertEquals("https://example.com", request.getUrl());
        assertEquals(3, request.getMaxDepth());
        assertEquals(100, request.getLimit());
        assertFalse(request.getAllowExternal());
    }

    @Test
    @DisplayName("Search request should handle all optional parameters")
    void testSearchRequestAllParameters() {
        SearchRequest request = new SearchRequest("test query");
        request.setSearchDepth("advanced");
        request.setChunksPerSource(3);
        request.setMaxResults(10);
        request.setTopic("news");
        request.setTimeRange("week");
        request.setStartDate("2024-01-01");
        request.setEndDate("2024-12-31");
        request.setIncludeAnswer("advanced");
        request.setIncludeRawContent("markdown");
        request.setIncludeImages(true);
        request.setIncludeImageDescriptions(true);
        request.setIncludeFavicon(true);
        request.setIncludeDomains(Arrays.asList("example.com"));
        request.setExcludeDomains(Arrays.asList("spam.com"));
        request.setCountry("united states");
        request.setAutoParameters(true);
        request.setExactMatch(false);
        request.setIncludeUsage(true);
        
        assertNotNull(request.getQuery());
        assertNotNull(request.getSearchDepth());
        assertNotNull(request.getChunksPerSource());
        assertNotNull(request.getMaxResults());
        assertNotNull(request.getTopic());
        assertNotNull(request.getTimeRange());
        assertNotNull(request.getStartDate());
        assertNotNull(request.getEndDate());
        assertNotNull(request.getIncludeAnswer());
        assertNotNull(request.getIncludeRawContent());
        assertNotNull(request.getIncludeImages());
        assertNotNull(request.getIncludeImageDescriptions());
        assertNotNull(request.getIncludeFavicon());
        assertNotNull(request.getIncludeDomains());
        assertNotNull(request.getExcludeDomains());
        assertNotNull(request.getCountry());
        assertNotNull(request.getAutoParameters());
        assertNotNull(request.getExactMatch());
        assertNotNull(request.getIncludeUsage());
    }

    @Test
    @DisplayName("Extract request should handle all optional parameters")
    void testExtractRequestAllParameters() {
        ExtractRequest request = new ExtractRequest("https://example.com");
        request.setQuery("test query");
        request.setChunksPerSource(5);
        request.setExtractDepth("advanced");
        request.setIncludeImages(true);
        request.setIncludeFavicon(true);
        request.setFormat("text");
        request.setTimeout(30.0);
        request.setIncludeUsage(true);
        
        assertNotNull(request.getUrls());
        assertNotNull(request.getQuery());
        assertNotNull(request.getChunksPerSource());
        assertNotNull(request.getExtractDepth());
        assertNotNull(request.getIncludeImages());
        assertNotNull(request.getIncludeFavicon());
        assertNotNull(request.getFormat());
        assertNotNull(request.getTimeout());
        assertNotNull(request.getIncludeUsage());
    }

    @Test
    @DisplayName("Crawl request should handle all optional parameters")
    void testCrawlRequestAllParameters() {
        CrawlRequest request = new CrawlRequest("https://example.com");
        request.setInstructions("Find all pages");
        request.setChunksPerSource(3);
        request.setMaxDepth(2);
        request.setMaxBreadth(20);
        request.setLimit(100);
        request.setSelectPaths(Arrays.asList("/docs/.*"));
        request.setSelectDomains(Arrays.asList("^docs\\.example\\.com$"));
        request.setExcludePaths(Arrays.asList("/private/.*"));
        request.setExcludeDomains(Arrays.asList("^private\\.example\\.com$"));
        request.setAllowExternal(false);
        request.setIncludeImages(true);
        request.setExtractDepth("basic");
        request.setFormat("markdown");
        request.setIncludeFavicon(true);
        request.setTimeout(120.0);
        request.setIncludeUsage(true);
        
        assertNotNull(request.getUrl());
        assertNotNull(request.getInstructions());
        assertNotNull(request.getChunksPerSource());
        assertNotNull(request.getMaxDepth());
        assertNotNull(request.getMaxBreadth());
        assertNotNull(request.getLimit());
        assertNotNull(request.getSelectPaths());
        assertNotNull(request.getSelectDomains());
        assertNotNull(request.getExcludePaths());
        assertNotNull(request.getExcludeDomains());
        assertNotNull(request.getAllowExternal());
        assertNotNull(request.getIncludeImages());
        assertNotNull(request.getExtractDepth());
        assertNotNull(request.getFormat());
        assertNotNull(request.getIncludeFavicon());
        assertNotNull(request.getTimeout());
        assertNotNull(request.getIncludeUsage());
    }

    @Test
    @DisplayName("Map request should handle all optional parameters")
    void testMapRequestAllParameters() {
        MapRequest request = new MapRequest("https://example.com");
        request.setInstructions("Map all pages");
        request.setMaxDepth(3);
        request.setMaxBreadth(50);
        request.setLimit(200);
        request.setSelectPaths(Arrays.asList("/api/.*"));
        request.setSelectDomains(Arrays.asList("^api\\.example\\.com$"));
        request.setExcludePaths(Arrays.asList("/admin/.*"));
        request.setExcludeDomains(Arrays.asList("^admin\\.example\\.com$"));
        request.setAllowExternal(true);
        request.setTimeout(100.0);
        request.setIncludeUsage(true);
        
        assertNotNull(request.getUrl());
        assertNotNull(request.getInstructions());
        assertNotNull(request.getMaxDepth());
        assertNotNull(request.getMaxBreadth());
        assertNotNull(request.getLimit());
        assertNotNull(request.getSelectPaths());
        assertNotNull(request.getSelectDomains());
        assertNotNull(request.getExcludePaths());
        assertNotNull(request.getExcludeDomains());
        assertNotNull(request.getAllowExternal());
        assertNotNull(request.getTimeout());
        assertNotNull(request.getIncludeUsage());
    }

    @Test
    @DisplayName("Client should be closeable without errors")
    void testClientClose() {
        assertDoesNotThrow(() -> {
            TavilyClient testClient = new TavilyClient(TEST_API_KEY);
            testClient.close();
        });
    }
}

// Made with Bob
