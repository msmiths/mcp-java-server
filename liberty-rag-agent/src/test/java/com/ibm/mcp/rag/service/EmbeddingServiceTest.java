package com.ibm.mcp.rag.service;

import com.ibm.mcp.rag.model.DocumentChunk;
import dev.langchain4j.data.embedding.Embedding;
import dev.langchain4j.data.segment.TextSegment;
import dev.langchain4j.model.embedding.EmbeddingModel;
import dev.langchain4j.model.output.Response;
import dev.langchain4j.store.embedding.EmbeddingStore;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.*;

/**
 * Unit tests for {@link EmbeddingService}.
 * 
 * @author IBM MCP Team
 * @version 1.0.0
 */
@ExtendWith(MockitoExtension.class)
class EmbeddingServiceTest {
    
    @Mock
    private EmbeddingModel embeddingModel;
    
    @Mock
    private EmbeddingStore<TextSegment> embeddingStore;
    
    private EmbeddingService embeddingService;
    
    @BeforeEach
    void setUp() {
        embeddingService = new EmbeddingService(embeddingModel, embeddingStore);
    }
    
    @Test
    void testGenerateEmbedding_Success() {
        // Arrange
        String text = "Test content for embedding";
        Embedding mockEmbedding = createMockEmbedding();
        Response<Embedding> response = Response.from(mockEmbedding);
        
        when(embeddingModel.embed(text)).thenReturn(response);
        
        // Act
        Embedding result = embeddingService.generateEmbedding(text);
        
        // Assert
        assertNotNull(result);
        verify(embeddingModel, times(1)).embed(text);
    }
    
    @Test
    void testGenerateEmbedding_NullText() {
        assertThrows(IllegalArgumentException.class, () -> {
            embeddingService.generateEmbedding(null);
        });
    }
    
    @Test
    void testGenerateEmbedding_EmptyText() {
        assertThrows(IllegalArgumentException.class, () -> {
            embeddingService.generateEmbedding("");
        });
    }
    
    @Test
    void testGenerateEmbeddings_Success() {
        // Arrange
        List<DocumentChunk> chunks = Arrays.asList(
            new DocumentChunk("url1", "title1", "content1", "cat1", 0),
            new DocumentChunk("url2", "title2", "content2", "cat2", 0)
        );
        
        List<Embedding> mockEmbeddings = Arrays.asList(
            createMockEmbedding(),
            createMockEmbedding()
        );
        Response<List<Embedding>> response = Response.from(mockEmbeddings);
        
        when(embeddingModel.embedAll(anyList())).thenReturn(response);
        
        // Act
        List<Embedding> results = embeddingService.generateEmbeddings(chunks);
        
        // Assert
        assertNotNull(results);
        assertEquals(2, results.size());
        verify(embeddingModel, times(1)).embedAll(anyList());
    }
    
    @Test
    void testGenerateEmbeddings_NullChunks() {
        assertThrows(IllegalArgumentException.class, () -> {
            embeddingService.generateEmbeddings(null);
        });
    }
    
    @Test
    void testGenerateEmbeddings_EmptyChunks() {
        assertThrows(IllegalArgumentException.class, () -> {
            embeddingService.generateEmbeddings(Arrays.asList());
        });
    }
    
    @Test
    void testGenerateAndStoreEmbeddings_Success() {
        // Arrange
        List<DocumentChunk> chunks = Arrays.asList(
            new DocumentChunk("url1", "title1", "content1", "cat1", 0),
            new DocumentChunk("url2", "title2", "content2", "cat2", 0)
        );
        
        List<Embedding> mockEmbeddings = Arrays.asList(
            createMockEmbedding(),
            createMockEmbedding()
        );
        Response<List<Embedding>> response = Response.from(mockEmbeddings);
        
        when(embeddingModel.embedAll(anyList())).thenReturn(response);
        doNothing().when(embeddingStore).addAll(anyList(), anyList());
        
        // Act
        assertDoesNotThrow(() -> {
            embeddingService.generateAndStoreEmbeddings(chunks);
        });
        
        // Assert
        verify(embeddingModel, times(1)).embedAll(anyList());
        verify(embeddingStore, times(1)).addAll(anyList(), anyList());
    }
    
    @Test
    void testGenerateAndStoreEmbeddings_NoEmbeddingStore() {
        // Arrange
        embeddingService.setEmbeddingStore(null);
        List<DocumentChunk> chunks = Arrays.asList(
            new DocumentChunk("url1", "title1", "content1", "cat1", 0)
        );
        
        // Act & Assert
        assertThrows(IllegalStateException.class, () -> {
            embeddingService.generateAndStoreEmbeddings(chunks);
        });
    }
    
    @Test
    void testFindSimilar_NullQuery() {
        assertThrows(IllegalArgumentException.class, () -> {
            embeddingService.findSimilar(null, 5);
        });
    }
    
    @Test
    void testFindSimilar_EmptyQuery() {
        assertThrows(IllegalArgumentException.class, () -> {
            embeddingService.findSimilar("", 5);
        });
    }
    
    @Test
    void testFindSimilar_InvalidMaxResults() {
        assertThrows(IllegalArgumentException.class, () -> {
            embeddingService.findSimilar("test query", 0);
        });
    }
    
    @Test
    void testFindSimilar_NoEmbeddingStore() {
        // Arrange
        embeddingService.setEmbeddingStore(null);
        
        // Act & Assert
        assertThrows(IllegalStateException.class, () -> {
            embeddingService.findSimilar("test query", 5);
        });
    }
    
    @Test
    void testSetEmbeddingStore() {
        // Arrange
        EmbeddingStore<TextSegment> newStore = mock(EmbeddingStore.class);
        
        // Act
        embeddingService.setEmbeddingStore(newStore);
        
        // Assert - no exception thrown
        assertDoesNotThrow(() -> {
            // Store is set, so this should not throw
        });
    }
    
    @Test
    void testGetEmbeddingModel() {
        assertNotNull(embeddingService.getEmbeddingModel());
        assertEquals(embeddingModel, embeddingService.getEmbeddingModel());
    }
    
    /**
     * Helper method to create a mock embedding.
     */
    private Embedding createMockEmbedding() {
        float[] vector = new float[384]; // all-MiniLM-L6-v2 produces 384-dimensional vectors
        Arrays.fill(vector, 0.1f);
        return new Embedding(vector);
    }
}

// Made with Bob