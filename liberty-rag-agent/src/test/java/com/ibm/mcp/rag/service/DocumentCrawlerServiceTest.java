package com.ibm.mcp.rag.service;

import com.ibm.mcp.rag.model.DocumentChunk;
import com.ibm.mcp.tavily.TavilyClient;
import com.ibm.mcp.tavily.TavilyException;
import com.ibm.mcp.tavily.model.crawl.CrawlRequest;
import com.ibm.mcp.tavily.model.crawl.CrawlResponse;
import com.ibm.mcp.tavily.model.crawl.CrawlResult;
import com.ibm.mcp.tavily.model.map.MapRequest;
import com.ibm.mcp.tavily.model.map.MapResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * Unit tests for {@link DocumentCrawlerService}.
 * 
 * @author IBM MCP Team
 * @version 1.0.0
 */
@ExtendWith(MockitoExtension.class)
class DocumentCrawlerServiceTest {
    
    @Mock
    private TavilyClient tavilyClient;
    
    private DocumentCrawlerService crawlerService;
    
    @BeforeEach
    void setUp() {
        crawlerService = new DocumentCrawlerService(tavilyClient);
    }
    
    @Test
    void testCrawlDocumentation_Success() throws TavilyException {
        // Arrange
        String baseUrl = "example.com";
        String basePath = "/docs";
        List<String> urls = Arrays.asList(
            "https://example.com/docs/page1",
            "https://example.com/docs/page2"
        );
        
        MapResponse mapResponse = new MapResponse();
        mapResponse.setResults(urls);
        
        CrawlResponse crawlResponse1 = createCrawlResponse(
            "https://example.com/docs/page1",
            "Page 1 Title",
            "This is the content of page 1. It contains useful information."
        );
        
        CrawlResponse crawlResponse2 = createCrawlResponse(
            "https://example.com/docs/page2",
            "Page 2 Title",
            "This is the content of page 2. It also contains useful information."
        );
        
        when(tavilyClient.map(any(MapRequest.class))).thenReturn(mapResponse);
        when(tavilyClient.crawl(any(CrawlRequest.class)))
            .thenReturn(crawlResponse1)
            .thenReturn(crawlResponse2);
        
        // Act
//        List<DocumentChunk> chunks = crawlerService.crawlDocumentation(baseUrl, basePath);
        Map<String, List<DocumentChunk>> chunksByUrl = crawlerService.crawlDocumentation(baseUrl, basePath);
        
        // Assert
        assertNotNull(chunksByUrl);
        assertFalse(chunksByUrl.isEmpty());
        verify(tavilyClient, times(1)).map(any(MapRequest.class));
        verify(tavilyClient, times(2)).crawl(any(CrawlRequest.class));
    }
    
    @Test
    void testCrawlDocumentation_NullBaseUrl() {
        assertThrows(IllegalArgumentException.class, () -> {
            crawlerService.crawlDocumentation(null, null);
        });
    }
    
    @Test
    void testCrawlDocumentation_EmptyBaseUrl() {
        assertThrows(IllegalArgumentException.class, () -> {
            crawlerService.crawlDocumentation("", null);
        });
    }
    
    @Test
    void testDiscoverDocumentationPages() throws TavilyException {
        // Arrange
        String baseUrl = "example.com";
        String basePath = "/docs";
        List<String> expectedUrls = Arrays.asList(
            "https://example.com/docs/page1",
            "https://example.com/docs/page2",
            "https://example.com/docs/page3"
        );
        
        MapResponse mapResponse = new MapResponse();
        mapResponse.setResults(expectedUrls);
        
        when(tavilyClient.map(any(MapRequest.class))).thenReturn(mapResponse);
        
        // Act
        List<String> urls = crawlerService.discoverDocumentationPages(baseUrl, basePath);
        
        // Assert
        assertEquals(expectedUrls, urls);
        verify(tavilyClient, times(1)).map(any(MapRequest.class));
    }
    
    @Test
    void testCrawlPage() throws TavilyException {
        // Arrange
        String url = "https://example.com/docs/page1";
        String content = "This is a long piece of content that should be split into chunks. " +
                        "It contains multiple sentences and paragraphs. " +
                        "The content is about WebSphere Liberty configuration.";
        
        CrawlResponse crawlResponse = createCrawlResponse(url, "Test Page", content);
        when(tavilyClient.crawl(any(CrawlRequest.class))).thenReturn(crawlResponse);
        
        // Act
        List<DocumentChunk> chunks = crawlerService.crawlPage(url);
        
        // Assert
        assertNotNull(chunks);
        assertFalse(chunks.isEmpty());
        assertEquals(url, chunks.get(0).getSourceUrl());
        assertEquals("Test Page", chunks.get(0).getTitle());
        verify(tavilyClient, times(1)).crawl(any(CrawlRequest.class));
    }
    
    @Test
    void testSplitIntoChunks_SmallContent() {
        // Arrange
        String content = "This is a small piece of content.";
        
        // Act
        List<String> chunks = crawlerService.splitIntoChunks(content);
        
        // Assert
        assertEquals(1, chunks.size());
        assertEquals(content, chunks.get(0));
    }
    
    @Test
    void testSplitIntoChunks_LargeContent() {
        // Arrange
        StringBuilder largeContent = new StringBuilder();
        for (int i = 0; i < 200; i++) {
            largeContent.append("This is sentence number ").append(i).append(". ");
        }
        
        // Act
        List<String> chunks = crawlerService.splitIntoChunks(largeContent.toString());
        
        // Assert
        assertTrue(chunks.size() > 1);
        for (String chunk : chunks) {
            assertTrue(chunk.length() <= crawlerService.getMaxChunkSize());
        }
    }
    
    @Test
    void testGetMaxChunkSize() {
        assertEquals(1000, crawlerService.getMaxChunkSize());
    }
    
    @Test
    void testGetChunkOverlap() {
        assertEquals(200, crawlerService.getChunkOverlap());
    }
    
    /**
     * Helper method to create a mock CrawlResponse.
     */
    private CrawlResponse createCrawlResponse(String url, String title, String content) {
        CrawlResult result = new CrawlResult();
        result.setUrl(url);
        result.setRawContent(content);
        
        CrawlResponse response = new CrawlResponse();
        response.setResults(Arrays.asList(result));
        
        return response;
    }
}

// Made with Bob