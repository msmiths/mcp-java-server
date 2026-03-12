package com.ibm.mcp.rag.model;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for {@link DocumentChunk}.
 * 
 * @author IBM MCP Team
 * @version 1.0.0
 */
class DocumentChunkTest {
    
    @Test
    void testConstructorAndGetters() {
        String sourceUrl = "https://example.com/doc";
        String title = "Test Document";
        String content = "This is test content";
        String category = "testing";
        int chunkIndex = 0;
        
        DocumentChunk chunk = new DocumentChunk(sourceUrl, title, content, category, chunkIndex);
        
        assertEquals(sourceUrl, chunk.getSourceUrl());
        assertEquals(title, chunk.getTitle());
        assertEquals(content, chunk.getContent());
        assertEquals(category, chunk.getCategory());
        assertEquals(chunkIndex, chunk.getChunkIndex());
    }
    
    @Test
    void testSetters() {
        DocumentChunk chunk = new DocumentChunk();
        
        chunk.setSourceUrl("https://example.com/doc");
        chunk.setTitle("Test Document");
        chunk.setContent("Test content");
        chunk.setCategory("testing");
        chunk.setChunkIndex(1);
        
        assertEquals("https://example.com/doc", chunk.getSourceUrl());
        assertEquals("Test Document", chunk.getTitle());
        assertEquals("Test content", chunk.getContent());
        assertEquals("testing", chunk.getCategory());
        assertEquals(1, chunk.getChunkIndex());
    }
    
    @Test
    void testGetId() {
        DocumentChunk chunk = new DocumentChunk(
            "https://example.com/doc",
            "Test",
            "Content",
            "category",
            2
        );
        
        assertEquals("https://example.com/doc#chunk-2", chunk.getId());
    }
    
    @Test
    void testEquals() {
        DocumentChunk chunk1 = new DocumentChunk(
            "https://example.com/doc",
            "Test",
            "Content",
            "category",
            0
        );
        
        DocumentChunk chunk2 = new DocumentChunk(
            "https://example.com/doc",
            "Test",
            "Content",
            "category",
            0
        );
        
        DocumentChunk chunk3 = new DocumentChunk(
            "https://example.com/other",
            "Test",
            "Content",
            "category",
            0
        );
        
        assertEquals(chunk1, chunk2);
        assertNotEquals(chunk1, chunk3);
        assertNotEquals(chunk1, null);
        assertNotEquals(chunk1, "not a chunk");
    }
    
    @Test
    void testHashCode() {
        DocumentChunk chunk1 = new DocumentChunk(
            "https://example.com/doc",
            "Test",
            "Content",
            "category",
            0
        );
        
        DocumentChunk chunk2 = new DocumentChunk(
            "https://example.com/doc",
            "Test",
            "Content",
            "category",
            0
        );
        
        assertEquals(chunk1.hashCode(), chunk2.hashCode());
    }
    
    @Test
    void testToString() {
        DocumentChunk chunk = new DocumentChunk(
            "https://example.com/doc",
            "Test Document",
            "Test content",
            "testing",
            0
        );
        
        String str = chunk.toString();
        assertTrue(str.contains("https://example.com/doc"));
        assertTrue(str.contains("Test Document"));
        assertTrue(str.contains("testing"));
        assertTrue(str.contains("chunkIndex=0"));
    }
}

// Made with Bob