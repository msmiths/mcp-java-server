package com.ibm.mcp.demo.model.news;

import java.util.List;

/**
 * Represents the response from GNews API containing articles and metadata.
 */
public class NewsResponse {
    private int totalArticles;
    private List<Article> articles;

    public NewsResponse() {
    }

    public NewsResponse(int totalArticles, List<Article> articles) {
        this.totalArticles = totalArticles;
        this.articles = articles;
    }

    public int getTotalArticles() {
        return totalArticles;
    }

    public void setTotalArticles(int totalArticles) {
        this.totalArticles = totalArticles;
    }

    public List<Article> getArticles() {
        return articles;
    }

    public void setArticles(List<Article> articles) {
        this.articles = articles;
    }

    @Override
    public String toString() {
        return "NewsResponse{" +
            "totalArticles=" + totalArticles +
            ", articles=" + articles +
            "}";
    }
}

// Made with Bob