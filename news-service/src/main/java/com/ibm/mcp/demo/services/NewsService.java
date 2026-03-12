package com.ibm.mcp.demo.services;

import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.HashMap;
import java.util.Map;
import java.util.stream.Collectors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.ibm.mcp.demo.model.news.NewsResponse;

import jakarta.annotation.PostConstruct;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.json.bind.Jsonb;
import jakarta.json.bind.JsonbBuilder;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.executable.ValidateOnExecution;

/**
 * Service class for interacting with the GNews API.
 * Provides methods to search for news articles and get top headlines.
 */
@ApplicationScoped
@ValidateOnExecution
public class NewsService {

    static final String SUPPORTED_LANG_CODES =
        "ar|bn|bg|ca|zh|cs|nl|en|et|fi|fr|de|el|gu|he|hi|hu|id|it|ja|ko|lv|lt|ml|mr|no|pl|pt|pa|ro|ru|sk|sl|es|sv|ta|te|th|tr|uk|vi";

    static final String LANG_VALIDATION_MESSAGE =
        "lang must be one of the supported GNews API language codes: " +
        "ar, bn, bg, ca, zh, cs, nl, en, et, fi, fr, de, el, gu, he, hi, hu, id, it, ja, ko, " +
        "lv, lt, ml, mr, no, pl, pt, pa, ro, ru, sk, sl, es, sv, ta, te, th, tr, uk, vi";

    static final String SUPPORTED_COUNTRY_CODES =
        "ar|au|at|bd|be|bw|br|bg|ca|cl|cn|co|cu|cz|eg|ee|et|fi|fr|de|gh|gr|hk|hu|in|id|ie|il|it|jp|ke|lv|lb|lt|my|mx|ma|na|nl|nz|ng|no|pk|pe|ph|pl|pt|ro|ru|sa|sn|sg|sk|si|za|kr|es|se|ch|tw|tz|th|tr|ug|ua|ae|gb|us|ve|vn|zw";

    static final String COUNTRY_VALIDATION_MESSAGE =
        "country must be one of the supported GNews API country codes: " +
        "ar, au, at, bd, be, bw, br, bg, ca, cl, cn, co, cu, cz, eg, ee, et, fi, fr, de, gh, gr, hk, hu, " +
        "in, id, ie, il, it, jp, ke, lv, lb, lt, my, mx, ma, na, nl, nz, ng, no, pk, pe, ph, pl, pt, ro, " +
        "ru, sa, sn, sg, sk, si, za, kr, es, se, ch, tw, tz, th, tr, ug, ua, ae, gb, us, ve, vn, zw";

    private static final Logger logger = LoggerFactory.getLogger(NewsService.class);
    private static final String BASE_URL = "https://gnews.io/api/v4";
    private static final int TIMEOUT_SECONDS = 30;

    private HttpClient httpClient;
    private Jsonb jsonb;
    private String apiKey;

    @PostConstruct
    public void init() {
        this.httpClient = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(TIMEOUT_SECONDS))
            .build();
        this.jsonb = JsonbBuilder.create();
        
        // Get API key from environment variable
        this.apiKey = System.getenv("GNEWS_API_KEY");
        if (this.apiKey == null || this.apiKey.isEmpty()) {
            logger.warn("GNEWS_API_KEY environment variable is not set. API calls will fail.");
        }
    }

    /**
     * Search for news articles matching the given query.
     *
     * @param query The search keywords (required)
     * @param lang The language code (optional, e.g., "en")
     * @param country The country code (optional, e.g., "us")
     * @param max Maximum number of articles to return (optional, 1-100)
     * @param in Search in specific fields (optional, e.g., "title,description,content")
     * @param from Filter articles from this date (optional, ISO 8601 format)
     * @param to Filter articles to this date (optional, ISO 8601 format)
     * @param sortBy Sort order (optional, "publishedAt" or "relevance")
     * @return NewsResponse containing the articles
     * @throws IOException if the API call fails
     * @throws InterruptedException if the request is interrupted
     */
    public NewsResponse searchNews(
        String query,
        @Pattern(regexp = SUPPORTED_LANG_CODES, message = LANG_VALIDATION_MESSAGE)
        String lang,
        @Pattern(regexp = SUPPORTED_COUNTRY_CODES, message = COUNTRY_VALIDATION_MESSAGE)
        String country,
        Integer max,
        String in,
        String from,
        String to,
        String sortBy
    ) throws IOException, InterruptedException {
        
        if (query == null || query.trim().isEmpty()) {
            throw new IllegalArgumentException("Query parameter is required");
        }

        Map<String, String> params = new HashMap<>();
        params.put("q", query);
        params.put("apikey", apiKey);
        
        if (lang != null && !lang.isEmpty()) params.put("lang", lang);
        if (country != null && !country.isEmpty()) params.put("country", country);
        if (max != null) params.put("max", String.valueOf(max));
        if (in != null && !in.isEmpty()) params.put("in", in);
        if (from != null && !from.isEmpty()) params.put("from", from);
        if (to != null && !to.isEmpty()) params.put("to", to);
        if (sortBy != null && !sortBy.isEmpty()) params.put("sortby", sortBy);

        String url = BASE_URL + "/search?" + buildQueryString(params);
        logger.debug("Calling GNews search API: {}", url.replace(apiKey, "***"));

        return makeRequest(url);
    }

    /**
     * Get top headlines based on category and language.
     *
     * @param category The news category (optional, e.g., "general", "world", "business", "technology", "sports", "science", "health", "entertainment")
     * @param lang The language code (optional, e.g., "en")
     * @param country The country code (optional, e.g., "us")
     * @param max Maximum number of articles to return (optional, 1-100)
     * @param from Filter articles from this date (optional, ISO 8601 format)
     * @param to Filter articles to this date (optional, ISO 8601 format)
     * @return NewsResponse containing the top headlines
     * @throws IOException if the API call fails
     * @throws InterruptedException if the request is interrupted
     */
    public NewsResponse getTopHeadlines(
        String category,
        @Pattern(regexp = SUPPORTED_LANG_CODES, message = LANG_VALIDATION_MESSAGE)
        String lang,
        @Pattern(regexp = SUPPORTED_COUNTRY_CODES, message = COUNTRY_VALIDATION_MESSAGE)
        String country,
        Integer max,
        String from,
        String to
    ) throws IOException, InterruptedException {
        
        Map<String, String> params = new HashMap<>();
        params.put("apikey", apiKey);
        
        if (category != null && !category.isEmpty()) params.put("category", category);
        if (lang != null && !lang.isEmpty()) params.put("lang", lang);
        if (country != null && !country.isEmpty()) params.put("country", country);
        if (max != null) params.put("max", String.valueOf(max));
        if (from != null && !from.isEmpty()) params.put("from", from);
        if (to != null && !to.isEmpty()) params.put("to", to);

        String url = BASE_URL + "/top-headlines?" + buildQueryString(params);
        logger.debug("Calling GNews top-headlines API: {}", url.replace(apiKey, "***"));

        return makeRequest(url);
    }

    /**
     * Make an HTTP GET request to the specified URL and parse the response.
     *
     * @param url The URL to request
     * @return NewsResponse parsed from the JSON response
     * @throws IOException if the request fails
     * @throws InterruptedException if the request is interrupted
     */
    private NewsResponse makeRequest(String url) throws IOException, InterruptedException {
        HttpRequest request = HttpRequest.newBuilder()
            .uri(URI.create(url))
            .timeout(Duration.ofSeconds(TIMEOUT_SECONDS))
            .GET()
            .build();

        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

        if (response.statusCode() != 200) {
            logger.error(
                "GNews API returned status code: {} with body: {}", 
                response.statusCode(),
                response.body()
            );
            throw new IOException("GNews API request failed with status code: " + response.statusCode());
        }

        logger.debug("GNews API response: {}", response.body());
        
        try {
            return jsonb.fromJson(response.body(), NewsResponse.class);
        } catch (Exception e) {
            logger.error("Failed to parse GNews API response", e);
            throw new IOException("Failed to parse GNews API response: " + e.getMessage(), e);
        }
    }

    /**
     * Build a URL query string from a map of parameters.
     *
     * @param params Map of parameter names to values
     * @return URL-encoded query string
     */
    private String buildQueryString(Map<String, String> params) {
        return params.entrySet().stream()
                .map(entry -> URLEncoder.encode(entry.getKey(), StandardCharsets.UTF_8) + "=" +
                             URLEncoder.encode(entry.getValue(), StandardCharsets.UTF_8))
                .collect(Collectors.joining("&"));
    }
}

// Made with Bob