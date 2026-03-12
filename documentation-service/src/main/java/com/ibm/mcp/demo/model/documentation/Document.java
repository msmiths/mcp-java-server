package com.ibm.mcp.demo.model.documentation;

import java.util.List;
import java.util.Objects;

/**
 * Represents a single documentation document from the database.
 */
public class Document {
    private String id;
    private String title;
    private String category;
    private String content;
    private List<String> tags;
    private String lastUpdated;
    private String author;

    public Document() {
    }

    public Document(
        String id,
        String title,
        String category,
        String content,
        List<String> tags,
        String lastUpdated,
        String author
    ) {
        this.id = id;
        this.title = title;
        this.category = category;
        this.content = content;
        this.tags = tags;
        this.lastUpdated = lastUpdated;
        this.author = author;
    }

    // Getters and Setters
    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public List<String> getTags() {
        return tags;
    }

    public void setTags(List<String> tags) {
        this.tags = tags;
    }

    public String getLastUpdated() {
        return lastUpdated;
    }

    public void setLastUpdated(String lastUpdated) {
        this.lastUpdated = lastUpdated;
    }

    public String getAuthor() {
        return author;
    }

    public void setAuthor(String author) {
        this.author = author;
    }

    @Override
    public String toString() {
        return "Document {\n" +
               "  id='" + id + "\',\n" +
               "  title='" + title + "\',\n" +
               "  category='" + category + "\',\n" +
               "  content='" + content + "\',\n" +
               "  tags=" + tags +
               "  lastUpdated='" + lastUpdated + "\',\n" +
               "  author='" + author + "\',\n" +
               "}";
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Document document = (Document) o;
        return Objects.equals(id, document.id) &&
                Objects.equals(title, document.title) &&
                Objects.equals(category, document.category) &&
                Objects.equals(content, document.content) &&
                Objects.equals(tags, document.tags) &&
                Objects.equals(lastUpdated, document.lastUpdated) &&
                Objects.equals(author, document.author);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, title, category, content, tags, lastUpdated, author);
    }
}

// Made with Bob