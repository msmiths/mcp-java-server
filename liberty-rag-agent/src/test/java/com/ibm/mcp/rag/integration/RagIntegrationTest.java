package com.ibm.mcp.rag.integration;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.util.Arrays;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;

import com.ibm.mcp.rag.agent.LibertyDocumentationAgent;
import com.ibm.mcp.rag.model.DocumentChunk;
import com.ibm.mcp.rag.model.RagQueryRequest;
import com.ibm.mcp.rag.model.RagQueryResponse;
import com.ibm.mcp.rag.service.DocumentCrawlerService;
import com.ibm.mcp.rag.service.EmbeddingService;
import com.ibm.mcp.rag.service.RagService;
import com.ibm.mcp.rag.service.VectorStoreService;
import com.ibm.mcp.tavily.TavilyClient;

import dev.langchain4j.data.segment.TextSegment;
import dev.langchain4j.model.chat.ChatModel;
import dev.langchain4j.model.language.LanguageModel;
import dev.langchain4j.model.embedding.EmbeddingModel;
import dev.langchain4j.model.embedding.onnx.allminilml6v2.AllMiniLmL6V2EmbeddingModel;
import dev.langchain4j.store.embedding.EmbeddingStore;
import dev.langchain4j.store.embedding.inmemory.InMemoryEmbeddingStore;

/**
 * Integration tests for the RAG agent.
 * 
 * <p>These tests verify the end-to-end functionality of the RAG system,
 * including document crawling, embedding generation, storage, and query processing.</p>
 * 
 * <p>Note: Some tests are disabled by default as they require external API keys
 * and may incur costs. Enable them for full integration testing.</p>
 * 
 * @author IBM MCP Team
 * @version 1.0.0
 */
class RagIntegrationTest {
    
    private LibertyDocumentationAgent agent;
    private EmbeddingService embeddingService;
    private RagService ragService;
    private VectorStoreService vectorStoreService;
    private DocumentCrawlerService crawlerService;
    
    @BeforeEach
    void setUp() {
        // Use in-memory embedding store for testing
        EmbeddingStore<TextSegment> embeddingStore = new InMemoryEmbeddingStore<>();
        
        // Use real embedding model
        EmbeddingModel embeddingModel = new AllMiniLmL6V2EmbeddingModel();
        
        // Initialize services
        embeddingService = new EmbeddingService(embeddingModel, embeddingStore);
        embeddingService.initialize();
        
        vectorStoreService = mock(VectorStoreService.class);
        when(vectorStoreService.getEmbeddingStore()).thenReturn(embeddingStore);
        when(vectorStoreService.isAvailable()).thenReturn(true);
        
        // Mock chat model for testing
        ChatModel chatModel = mock(ChatModel.class);
        when(chatModel.chat(anyString())).thenReturn(
            "WebSphere Liberty is a lightweight, composable application server. " +
            "To configure SSL, you need to define an SSL configuration in your server.xml file."
        );
        
        ragService = new RagService(embeddingService, vectorStoreService, chatModel);
        ragService.setChatModel(chatModel);
        
        // Mock crawler service for testing
        crawlerService = mock(DocumentCrawlerService.class);
        
        agent = new LibertyDocumentationAgent(ragService, crawlerService, embeddingService);
    }
    
    @Test
    void testEmbeddingGeneration() {
        // Arrange
        List<DocumentChunk> chunks = Arrays.asList(
            new DocumentChunk(
                "https://example.com/doc1",
                "SSL Configuration",
                "To configure SSL in WebSphere Liberty, add an SSL element to server.xml",
                "security",
                0
            ),
            new DocumentChunk(
                "https://example.com/doc2",
                "Server Configuration",
                "The server.xml file is the main configuration file for Liberty",
                "configuration",
                0
            )
        );
        
        // Act
        embeddingService.generateAndStoreEmbeddings(chunks);
        
        // Assert
        List<DocumentChunk> results = embeddingService.findSimilar("SSL configuration", 2);
        assertNotNull(results);
        assertFalse(results.isEmpty());
    }
    
    @Test
    void testSemanticSearch() {
        // Arrange
        List<DocumentChunk> chunks = Arrays.asList(
            new DocumentChunk(
                "https://example.com/ssl",
                "SSL Configuration",
                "Configure SSL by adding keyStore and ssl elements to server.xml. " +
                "The keyStore element defines the location and password for your keystore file.",
                "security",
                0
            ),
            new DocumentChunk(
                "https://example.com/jdbc",
                "JDBC Configuration",
                "Configure JDBC datasources using the dataSource element in server.xml. " +
                "Specify the JDBC driver and connection properties.",
                "configuration",
                0
            ),
            new DocumentChunk(
                "https://example.com/features",
                "Liberty Features",
                "Enable features in the featureManager element. Common features include " +
                "servlet, jaxrs, and cdi.",
                "features",
                0
            )
        );
        
        embeddingService.generateAndStoreEmbeddings(chunks);
        
        // Act
        List<DocumentChunk> results = embeddingService.findSimilar("How to configure SSL?", 2);
        
        // Assert
        assertNotNull(results);
        assertFalse(results.isEmpty());
        // The SSL configuration chunk should be most relevant
        assertTrue(results.get(0).getTitle().contains("SSL") || 
                  results.get(0).getContent().contains("SSL"));
    }
    
    @Test
    void testRagQueryProcessing() {
        // Arrange
        List<DocumentChunk> chunks = Arrays.asList(
            new DocumentChunk(
                "https://example.com/ssl",
                "SSL Configuration",
                "To configure SSL in WebSphere Liberty, you need to define an SSL " +
                "configuration in your server.xml file using the ssl and keyStore elements.",
                "security",
                0
            )
        );
        
        embeddingService.generateAndStoreEmbeddings(chunks);
        
        RagQueryRequest request = new RagQueryRequest("How do I configure SSL?");
        request.setMaxResults(3);
        
        // Act
        RagQueryResponse response = ragService.query(request);
        
        // Assert
        assertNotNull(response);
        assertNotNull(response.getAnswer());
        assertFalse(response.getAnswer().isEmpty());
        assertEquals("How do I configure SSL?", response.getQuery());
        assertTrue(response.getProcessingTimeMs() >= 0);
    }
    
    @Test
    void testAgentReadiness() {
        // Act
        boolean ready = agent.isReady();
        String status = agent.getStatus();
        
        // Assert
        assertTrue(ready);
        assertNotNull(status);
        assertTrue(status.contains("Ready"));
    }
    
    @Test
    @Disabled("Requires Tavily API key - enable for full integration testing")
    void testFullDocumentationIndexing() throws Exception {
        // This test requires a real Tavily API key
        // Enable it when running full integration tests
        
        String apiKey = System.getenv("TAVILY_API_KEY");
        if (apiKey == null || apiKey.isEmpty()) {
            fail("TAVILY_API_KEY environment variable not set");
        }
        
        TavilyClient tavilyClient = new TavilyClient(apiKey);
        DocumentCrawlerService realCrawler = new DocumentCrawlerService(tavilyClient);
        
        LibertyDocumentationAgent realAgent = new LibertyDocumentationAgent(
            ragService, realCrawler, embeddingService
        );
        
        // Index a small subset of documentation
        int chunksIndexed = realAgent.indexDocumentation(
            "https://www.ibm.com/docs/en/was-liberty/core",
            "/docs/en/was-liberty/core.*"
        );
        
        assertTrue(chunksIndexed > 0);
        
        // Query the indexed documentation
        RagQueryResponse response = realAgent.askQuestion(
            "What is WebSphere Liberty?"
        );
        
        assertNotNull(response);
        assertNotNull(response.getAnswer());
        assertFalse(response.getSources().isEmpty());
    }
    
    @Test
    void testChunkSplitting() {
        // Arrange
        StringBuilder largeContent = new StringBuilder();
        for (int i = 0; i < 200; i++) {
            largeContent.append("This is sentence number ").append(i).append(". ");
        }
        
        DocumentCrawlerService realCrawler = new DocumentCrawlerService(mock(TavilyClient.class));
        
        // Act
        List<String> chunks = realCrawler.splitIntoChunks(largeContent.toString());
        
        // Assert
        assertTrue(chunks.size() > 1);
        for (String chunk : chunks) {
            assertTrue(chunk.length() <= realCrawler.getMaxChunkSize());
        }
    }
}

// Made with Bob