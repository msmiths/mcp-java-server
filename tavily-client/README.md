# Tavily REST API Client

A Java client library for the Tavily REST APIs, providing easy access to search, extract, crawl, and map functionality.

## Overview

This library provides a comprehensive Java interface to the Tavily API, which offers:

- **Search API**: Execute web searches with AI-powered relevance ranking
- **Extract API**: Extract and parse content from web pages
- **Crawl API**: Crawl websites with intelligent discovery and extraction
- **Map API**: Generate comprehensive site maps by discovering URLs

## Features

- ✅ Full support for all Tavily API endpoints (search, extract, crawl, map)
- ✅ Type-safe request and response models
- ✅ Comprehensive Javadoc documentation
- ✅ Built-in error handling with custom exceptions
- ✅ HTTP client with configurable timeouts
- ✅ JSON-B for efficient serialization/deserialization
- ✅ Unit tested

## Requirements

- Java 21 or higher
- Maven 3.6 or higher

## Installation

Add the dependency to your `pom.xml`:

```xml
<dependency>
    <groupId>com.ibm.mcp.demo</groupId>
    <artifactId>tavily-client</artifactId>
    <version>1.0.0</version>
</dependency>
```

## Usage

### Initialize the Client

```java
import com.ibm.mcp.tavily.TavilyClient;

// Create client with your API key
TavilyClient client = new TavilyClient("tvly-YOUR_API_KEY");
```

### Search API

Execute a web search query:

```java
import com.ibm.mcp.tavily.model.search.SearchRequest;
import com.ibm.mcp.tavily.model.search.SearchResponse;

SearchRequest request = new SearchRequest("Who is Leo Messi?");
request.setMaxResults(5);
request.setSearchDepth("basic");
request.setIncludeAnswer(true);

SearchResponse response = client.search(request);

// Access the results
System.out.println("Answer: " + response.getAnswer());
response.getResults().forEach(result -> {
    System.out.println("Title: " + result.getTitle());
    System.out.println("URL: " + result.getUrl());
    System.out.println("Content: " + result.getContent());
});
```

### Extract API

Extract content from specific URLs:

```java
import com.ibm.mcp.tavily.model.extract.ExtractRequest;
import com.ibm.mcp.tavily.model.extract.ExtractResponse;

ExtractRequest request = new ExtractRequest("https://example.com");
request.setFormat("markdown");
request.setIncludeImages(true);

ExtractResponse response = client.extract(request);

// Access extracted content
response.getResults().forEach(result -> {
    System.out.println("URL: " + result.getUrl());
    System.out.println("Content: " + result.getRawContent());
});
```

### Crawl API

Crawl a website with intelligent discovery:

```java
import com.ibm.mcp.tavily.model.crawl.CrawlRequest;
import com.ibm.mcp.tavily.model.crawl.CrawlResponse;

CrawlRequest request = new CrawlRequest("https://docs.example.com");
request.setMaxDepth(2);
request.setLimit(50);
request.setInstructions("Find all documentation pages");

CrawlResponse response = client.crawl(request);

// Access crawled pages
response.getResults().forEach(result -> {
    System.out.println("URL: " + result.getUrl());
    System.out.println("Content: " + result.getRawContent());
});
```

### Map API

Generate a site map by discovering URLs:

```java
import com.ibm.mcp.tavily.model.map.MapRequest;
import com.ibm.mcp.tavily.model.map.MapResponse;

MapRequest request = new MapRequest("https://docs.example.com");
request.setMaxDepth(3);
request.setLimit(100);

MapResponse response = client.map(request);

// Access discovered URLs
System.out.println("Base URL: " + response.getBaseUrl());
response.getResults().forEach(url -> {
    System.out.println("Found: " + url);
});
```

### Error Handling

```java
import com.ibm.mcp.tavily.TavilyException;

try {
    SearchRequest request = new SearchRequest("test query");
    SearchResponse response = client.search(request);
} catch (TavilyException e) {
    System.err.println("API Error: " + e.getMessage());
    System.err.println("Status Code: " + e.getStatusCode());
    System.err.println("Response: " + e.getResponseBody());
}
```

### Resource Cleanup

```java
// Close the client when done
client.close();
```

## API Documentation

For detailed information about the Tavily APIs, see:

- [Tavily Search API](https://docs.tavily.com/documentation/api-reference/endpoint/search)
- [Tavily Extract API](https://docs.tavily.com/documentation/api-reference/endpoint/extract)
- [Tavily Crawl API](https://docs.tavily.com/documentation/api-reference/endpoint/crawl)
- [Tavily Map API](https://docs.tavily.com/documentation/api-reference/endpoint/map)

## Building from Source

```bash
# Build the library
mvn clean install

# Run tests
mvn test
```

## License

This library is part of the MCP Java Server project.

## Support

For issues or questions, please refer to the main project documentation.