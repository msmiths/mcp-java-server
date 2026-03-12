package com.ibm.mcp.demo.tools;

import java.io.IOException;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.ibm.mcp.demo.model.news.NewsResponse;
import com.ibm.mcp.demo.services.NewsService;

import io.openliberty.mcp.annotations.Tool;
import io.openliberty.mcp.annotations.ToolArg;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;

/**
 * MCP Tools for accessing GNews API functionality.
 * Provides tools for searching news articles and getting top headlines.
 */
@ApplicationScoped
public class NewsTools {

    private static final Logger logger = LoggerFactory.getLogger(NewsTools.class);

    @Inject
    private NewsService newsService;

    /**
     * Search for news articles matching the given query.
     * 
     * @param query The search keywords (required, max 200 characters)
     * @param lang The language code (optional, e.g., "en" for English)
     * @param country The country code (optional, e.g., "us" for United States)
     * @param max Maximum number of articles to return (optional, 1-100, default depends on subscription)
     * @param in Search in specific fields (optional, comma-separated: "title", "description", "content")
     * @param from Filter articles from this date (optional, ISO 8601 format, e.g., "2024-01-01T00:00:00Z")
     * @param to Filter articles to this date (optional, ISO 8601 format, e.g., "2024-12-31T23:59:59Z")
     * @param sortBy Sort order (optional, "publishedAt" for newest first or "relevance" for best match)
     * @return NewsResponse containing the matching articles
     */
    @Tool(
        name = "search_news",
        title = "Search for news articles",
        description = "Search for news articles matching keywords with advanced filtering options. " +
                      "Supports filtering by language, country, date range, and sorting. " +
                      "Returns articles with title, description, content, URL, image, publication date, and source " +
                      "information."
    )
    public NewsResponse searchNews(
        @ToolArg(
            name = "query",
            description = "This parameter allows you to specify your search keywords to find the news articles you are " +
                          "looking for. The keywords will be used to return the most relevant articles. It is possible " +
                          "to use logical operators with keywords, see the section on query syntax. Maximum 200 " +
                          "characters."
        )
        String query,
        @ToolArg(
            name = "lang",
            description = "This parameter allows you to specify the language of the news articles returned by the API. " +
                          "You have to set as value the 2 letters code of the language you want to filter."
        )
        String lang,
        @ToolArg(
            name = "country",
            description = "This parameter allows you to specify the country where the news articles returned by the " +
                          "API were published, the contents of the articles are not necessarily related to the " +
                          "specified country. You have to set as value the 2 letters code of the country you want to " +
                          "filter."
        )
        String country,
        @ToolArg(
            name = "max",
            description = "This parameter allows you to specify the number of news articles returned by the API. The " +
                          "minimum value of this parameter is 1 and the maximum value is 100. The value you can set " +
                          "depends on your subscription."
        )
        Integer max,
        @ToolArg(
            name = "in",
            description = "This parameter allows you to choose in which attributes the keywords are searched. The " +
                          "attributes that can be set are title, description and content. It is possible to combine " +
                          "several attributes by separating them with a comma. For example: title,description"
        )
        String in,
        @ToolArg(
            name = "from",
            description = "This parameter allows you to filter the articles that have a publication date greater than " +
                          "or equal to the specified value. The date must comply with ISO 8601 format.\n" +
                          "For example: 2025-07-18T21:32:58.500Z"
        )
        String from,
        @ToolArg(
            name = "to",
            description = "This parameter allows you to filter the articles that have a publication date smaller than " +
                          "or equal to the specified value. The date must comply with ISO 8601 format.\n" +
                          "For example: 2025-07-18T21:32:58.500Z"
        )
        String to,
        @ToolArg(
            name = "sortBy",
            description = "This parameter allows you to choose with which type of sorting the articles should be " +
                          "returned. Two values are possible:\n" +
                          "publishedAt = sort by publication date, the articles with the most recent publication " +
                          "date are returned first.\n" +
                          "relevance = sort by best match to keywords, the articles with the best match are returned " +
                          "first"
        )
        String sortBy
    ) {
        
        logger.info(
            "Searching news with query: {}, lang: {}, country: {}, max: {}", 
            query,
            lang,
            country,
            max
        );
        
        try {
            NewsResponse response = newsService.searchNews(query, lang, country, max, in, from, to, sortBy);
            logger.info("Found {} articles", response.getTotalArticles());
            return response;
        } catch (IOException | InterruptedException e) {
            logger.error("Error searching news", e);
            throw new RuntimeException("Failed to search news: " + e.getMessage(), e);
        }
    }

    /**
     * Get top headlines based on category and language.
     * 
     * @param category The news category (optional, one of: "general", "world", "nation", "business", 
     *                "technology", "entertainment", "sports", "science", "health")
     * @param lang The language code (optional, e.g., "en" for English)
     * @param country The country code (optional, e.g., "us" for United States)
     * @param max Maximum number of articles to return (optional, 1-100, default depends on subscription)
     * @param from Filter articles from this date (optional, ISO 8601 format, e.g., "2024-01-01T00:00:00Z")
     * @param to Filter articles to this date (optional, ISO 8601 format, e.g., "2024-12-31T23:59:59Z")
     * @return NewsResponse containing the top headlines
     */
    @Tool(
        name = "get_top_headlines",
        title = "Get top news headlines",
        description = "Get trending news articles based on Google News rankings. Can be filtered by category (general, " +
                      "world, business, technology, sports, science, health, entertainment), language, country, and " +
                      "date range. Returns the most relevant and trending articles."
    )
    public NewsResponse getTopHeadlines(
        @ToolArg(
            name = "category",
            description = "This parameter allows you to change the category for the request. The available categories " +
                          "are : general, world, nation, business, technology, entertainment, sports, science and " +
                          "health."
        )
        String category,
        @ToolArg(
            name = "lang",
            description = "This parameter allows you to specify the language of the news articles returned by the API. " +
                          "You have to set as value the 2 letters code of the language you want to filter."
        )
        String lang,
        @ToolArg(
            name = "country",
            description = "This setting allows you to filter articles by country. Most articles will come from " +
                          "sources originating in that country, and the others will be relevant to that country. You " +
                          "have to set as value the 2 letters code of the country you want to filter."
        )
        String country,
        @ToolArg(
            name = "max",
            description = "This parameter allows you to specify the number of news articles returned by the API. The " +
                          "minimum value of this parameter is 1 and the maximum value is 100. The value you can set " +
                          "depends on your subscription."
        )
        Integer max,
        @ToolArg(
            name = "from",
            description = "This parameter allows you to filter the articles that have a publication date greater than " +
                          "or equal to the specified value. The date must comply with ISO 8601 format.\n" + 
                          "For example: 2025-07-18T21:32:58.500Z"
        )
        String from,
        @ToolArg(
            name = "to",
            description = "This parameter allows you to filter the articles that have a publication date smaller than " +
                          "or equal to the specified value. The date must comply with ISO 8601 format.\n" +
                          "For example: 2025-07-18T21:32:58.500Z"
        )
        String to
    ) {
        
        logger.info(
            "Getting top headlines with category: {}, lang: {}, country: {}, max: {}", 
            category,
            lang,
            country,
            max
        );
        
        try {
            NewsResponse response = newsService.getTopHeadlines(category, lang, country, max, from, to);
            logger.info("Found {} top headlines", response.getTotalArticles());
            return response;
        } catch (IOException | InterruptedException e) {
            logger.error("Error getting top headlines", e);
            throw new RuntimeException("Failed to get top headlines: " + e.getMessage(), e);
        }
    }
}

// Made with Bob