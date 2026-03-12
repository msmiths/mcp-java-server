package com.ibm.mcp.demo.model.documentation;

import java.util.List;
import java.util.Objects;

/**
 * Represents the complete response from the documentation database query.
 */
public class DocumentationResponse {
    private List<Document> documents;
    private Metadata metadata;

    public DocumentationResponse() {
    }

    public DocumentationResponse(List<Document> documents, Metadata metadata) {
        this.documents = documents;
        this.metadata = metadata;
    }

    // Getters and Setters
    public List<Document> getDocuments() {
        return documents;
    }

    public void setDocuments(List<Document> documents) {
        this.documents = documents;
    }

    public Metadata getMetadata() {
        return metadata;
    }

    public void setMetadata(Metadata metadata) {
        this.metadata = metadata;
    }

    @Override
    public String toString() {
        return "DocumentationResponse {\n" +
               "  documents=" + documents + ",\n" +
               "  metadata=" + metadata + "\n" +
               "}";
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        DocumentationResponse that = (DocumentationResponse) o;
        return Objects.equals(documents, that.documents) &&
                Objects.equals(metadata, that.metadata);
    }

    @Override
    public int hashCode() {
        return Objects.hash(documents, metadata);
    }
}

// Made with Bob