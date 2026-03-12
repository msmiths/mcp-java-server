package com.ibm.mcp.rag.model;

import java.util.Objects;

/**
 * Represents a chunk of documentation content that has been extracted and processed
 * for embedding and storage in a vector database.
 * 
 * <p>Document chunks are created by splitting larger documentation pages into
 * smaller, semantically meaningful segments that can be efficiently embedded
 * and retrieved during RAG operations.</p>
 * 
 * <p>Example usage:</p>
 * <pre>{@code
 * DocumentChunk chunk = new DocumentChunk(
 *     "https://www.ibm.com/docs/en/was-liberty/core?topic=overview",
 *     "WebSphere Liberty Overview",
 *     "WebSphere Liberty is a lightweight, composable application server...",
 *     "overview",
 *     0
 * );
 * }</pre>
 * 
 * @author IBM MCP Team
 * @version 1.0.0
 */
public class DocumentChunk {
    
    /**
     * The source URL from which this chunk was extracted.
     */
    private String sourceUrl;
    
    /**
     * The title of the documentation page.
     */
    private String title;
    
    /**
     * The actual text content of this chunk.
     */
    private String content;
    
    /**
     * The category or section of the documentation (e.g., "configuration", "security").
     */
    private String category;
    
    /**
     * The index of this chunk within the source document (0-based).
     */
    private int chunkIndex;
    
    /**
     * Default constructor for JSON-B deserialization.
     */
    public DocumentChunk() {
    }
    
    /**
     * Constructs a new DocumentChunk with all required fields.
     * 
     * @param sourceUrl the URL of the source documentation page
     * @param title the title of the documentation page
     * @param content the text content of this chunk
     * @param category the category or section of the documentation
     * @param chunkIndex the index of this chunk within the source document
     */
    public DocumentChunk(String sourceUrl, String title, String content, 
                        String category, int chunkIndex) {
        this.sourceUrl = sourceUrl;
        this.title = title;
        this.content = content;
        this.category = category;
        this.chunkIndex = chunkIndex;
    }
    
    /**
     * Gets the source URL of this chunk.
     * 
     * @return the source URL
     */
    public String getSourceUrl() {
        return sourceUrl;
    }
    
    /**
     * Sets the source URL of this chunk.
     * 
     * @param sourceUrl the source URL to set
     */
    public void setSourceUrl(String sourceUrl) {
        this.sourceUrl = sourceUrl;
    }
    
    /**
     * Gets the title of the documentation page.
     * 
     * @return the title
     */
    public String getTitle() {
        return title;
    }
    
    /**
     * Sets the title of the documentation page.
     * 
     * @param title the title to set
     */
    public void setTitle(String title) {
        this.title = title;
    }
    
    /**
     * Gets the text content of this chunk.
     * 
     * @return the content
     */
    public String getContent() {
        return content;
    }
    
    /**
     * Sets the text content of this chunk.
     * 
     * @param content the content to set
     */
    public void setContent(String content) {
        this.content = content;
    }
    
    /**
     * Gets the category or section of the documentation.
     * 
     * @return the category
     */
    public String getCategory() {
        return category;
    }
    
    /**
     * Sets the category or section of the documentation.
     * 
     * @param category the category to set
     */
    public void setCategory(String category) {
        this.category = category;
    }
    
    /**
     * Gets the index of this chunk within the source document.
     * 
     * @return the chunk index
     */
    public int getChunkIndex() {
        return chunkIndex;
    }
    
    /**
     * Sets the index of this chunk within the source document.
     * 
     * @param chunkIndex the chunk index to set
     */
    public void setChunkIndex(int chunkIndex) {
        this.chunkIndex = chunkIndex;
    }
    
    /**
     * Creates a unique identifier for this chunk based on its source URL and index.
     * 
     * @return a unique identifier string
     */
    public String getId() {
        return sourceUrl + "#chunk-" + chunkIndex;
    }
    
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        DocumentChunk that = (DocumentChunk) o;
        return chunkIndex == that.chunkIndex &&
               Objects.equals(sourceUrl, that.sourceUrl) &&
               Objects.equals(title, that.title) &&
               Objects.equals(content, that.content) &&
               Objects.equals(category, that.category);
    }
    
    @Override
    public int hashCode() {
        return Objects.hash(sourceUrl, title, content, category, chunkIndex);
    }
    
    @Override
    public String toString() {
        return "DocumentChunk{" +
               "sourceUrl='" + sourceUrl + '\'' +
               ", title='" + title + '\'' +
               ", category='" + category + '\'' +
               ", chunkIndex=" + chunkIndex +
               ", contentLength=" + (content != null ? content.length() : 0) +
               '}';
    }
}

// Made with Bob