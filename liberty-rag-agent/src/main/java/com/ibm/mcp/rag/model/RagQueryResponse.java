package com.ibm.mcp.rag.model;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Represents the response from a RAG query about WebSphere Liberty documentation.
 * 
 * <p>This class contains the generated answer based on retrieved documentation,
 * along with the source documents that were used to generate the answer.</p>
 * 
 * <p>Example usage:</p>
 * <pre>{@code
 * RagQueryResponse response = new RagQueryResponse();
 * response.setAnswer("To configure SSL in WebSphere Liberty...");
 * response.addSource(new SourceReference("https://...", "SSL Configuration", 0.95));
 * }</pre>
 * 
 * @author IBM MCP Team
 * @version 1.0.0
 */
public class RagQueryResponse {
    
    /**
     * The generated answer to the user's query.
     */
    private String answer;
    
    /**
     * List of source documents that were used to generate the answer.
     */
    private List<SourceReference> sources;
    
    /**
     * The original query that was processed.
     */
    private String query;
    
    /**
     * The time taken to process the query in milliseconds.
     */
    private long processingTimeMs;
    
    /**
     * Default constructor for JSON-B deserialization.
     */
    public RagQueryResponse() {
        this.sources = new ArrayList<>();
    }
    
    /**
     * Constructs a new RagQueryResponse with the specified answer.
     * 
     * @param answer the generated answer
     */
    public RagQueryResponse(String answer) {
        this();
        this.answer = answer;
    }
    
    /**
     * Gets the generated answer.
     * 
     * @return the answer string
     */
    public String getAnswer() {
        return answer;
    }
    
    /**
     * Sets the generated answer.
     * 
     * @param answer the answer to set
     */
    public void setAnswer(String answer) {
        this.answer = answer;
    }
    
    /**
     * Gets the list of source references.
     * 
     * @return the list of sources
     */
    public List<SourceReference> getSources() {
        return sources;
    }
    
    /**
     * Sets the list of source references.
     * 
     * @param sources the sources to set
     */
    public void setSources(List<SourceReference> sources) {
        this.sources = sources != null ? sources : new ArrayList<>();
    }
    
    /**
     * Adds a source reference to the response.
     * 
     * @param source the source reference to add
     */
    public void addSource(SourceReference source) {
        if (this.sources == null) {
            this.sources = new ArrayList<>();
        }
        this.sources.add(source);
    }
    
    /**
     * Gets the original query.
     * 
     * @return the query string
     */
    public String getQuery() {
        return query;
    }
    
    /**
     * Sets the original query.
     * 
     * @param query the query to set
     */
    public void setQuery(String query) {
        this.query = query;
    }
    
    /**
     * Gets the processing time in milliseconds.
     * 
     * @return the processing time
     */
    public long getProcessingTimeMs() {
        return processingTimeMs;
    }
    
    /**
     * Sets the processing time in milliseconds.
     * 
     * @param processingTimeMs the processing time to set
     */
    public void setProcessingTimeMs(long processingTimeMs) {
        this.processingTimeMs = processingTimeMs;
    }
    
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        RagQueryResponse that = (RagQueryResponse) o;
        return processingTimeMs == that.processingTimeMs &&
               Objects.equals(answer, that.answer) &&
               Objects.equals(sources, that.sources) &&
               Objects.equals(query, that.query);
    }
    
    @Override
    public int hashCode() {
        return Objects.hash(answer, sources, query, processingTimeMs);
    }
    
    @Override
    public String toString() {
        return "RagQueryResponse{" +
               "query='" + query + '\'' +
               ", answerLength=" + (answer != null ? answer.length() : 0) +
               ", sourcesCount=" + (sources != null ? sources.size() : 0) +
               ", processingTimeMs=" + processingTimeMs +
               '}';
    }
    
    /**
     * Represents a reference to a source document used in generating the answer.
     */
    public static class SourceReference {
        
        /**
         * The URL of the source document.
         */
        private String url;
        
        /**
         * The title of the source document.
         */
        private String title;
        
        /**
         * The relevance score of this source (0.0 to 1.0).
         */
        private double relevanceScore;
        
        /**
         * The category of the source document.
         */
        private String category;
        
        /**
         * Default constructor for JSON-B deserialization.
         */
        public SourceReference() {
        }
        
        /**
         * Constructs a new SourceReference with the specified details.
         * 
         * @param url the URL of the source document
         * @param title the title of the source document
         * @param relevanceScore the relevance score (0.0 to 1.0)
         */
        public SourceReference(String url, String title, double relevanceScore) {
            this.url = url;
            this.title = title;
            this.relevanceScore = relevanceScore;
        }
        
        /**
         * Gets the URL of the source document.
         * 
         * @return the URL
         */
        public String getUrl() {
            return url;
        }
        
        /**
         * Sets the URL of the source document.
         * 
         * @param url the URL to set
         */
        public void setUrl(String url) {
            this.url = url;
        }
        
        /**
         * Gets the title of the source document.
         * 
         * @return the title
         */
        public String getTitle() {
            return title;
        }
        
        /**
         * Sets the title of the source document.
         * 
         * @param title the title to set
         */
        public void setTitle(String title) {
            this.title = title;
        }
        
        /**
         * Gets the relevance score.
         * 
         * @return the relevance score (0.0 to 1.0)
         */
        public double getRelevanceScore() {
            return relevanceScore;
        }
        
        /**
         * Sets the relevance score.
         * 
         * @param relevanceScore the relevance score to set (0.0 to 1.0)
         */
        public void setRelevanceScore(double relevanceScore) {
            this.relevanceScore = relevanceScore;
        }
        
        /**
         * Gets the category of the source document.
         * 
         * @return the category
         */
        public String getCategory() {
            return category;
        }
        
        /**
         * Sets the category of the source document.
         * 
         * @param category the category to set
         */
        public void setCategory(String category) {
            this.category = category;
        }
        
        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (o == null || getClass() != o.getClass()) return false;
            SourceReference that = (SourceReference) o;
            return Double.compare(that.relevanceScore, relevanceScore) == 0 &&
                   Objects.equals(url, that.url) &&
                   Objects.equals(title, that.title) &&
                   Objects.equals(category, that.category);
        }
        
        @Override
        public int hashCode() {
            return Objects.hash(url, title, relevanceScore, category);
        }
        
        @Override
        public String toString() {
            return "SourceReference{" +
                   "url='" + url + '\'' +
                   ", title='" + title + '\'' +
                   ", relevanceScore=" + relevanceScore +
                   ", category='" + category + '\'' +
                   '}';
        }
    }
}

// Made with Bob