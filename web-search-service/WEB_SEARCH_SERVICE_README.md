# MCP Web Search Service

A Model Context Protocol (MCP) server that provides web search capabilities using the Tavily AI-powered search API.

## Overview

This service exposes web search functionality as an MCP tool, allowing AI assistants and other MCP clients to search the internet and retrieve relevant information. It uses the Tavily API, which provides AI-optimized search results with features like:

- AI-generated answers to queries
- Relevance scoring for results
- Domain filtering (include/exclude specific domains)
- Configurable search depth (basic or advanced)
- Optional raw HTML content extraction
- Related image search

## Features

- **AI-Powered Search**: Leverages Tavily's AI to provide highly relevant search results
- **Flexible Filtering**: Include or exclude specific domains from search results
- **Search Depth Control**: Choose between basic (fast) or advanced (comprehensive) search
- **Rich Results**: Get titles, URLs, content snippets, and relevance scores
- **Optional Enhancements**: Include AI-generated answers, images, or raw HTML content
- **MCP Integration**: Fully integrated with the Model Context Protocol for seamless AI assistant usage

## Prerequisites

- Java 21 or higher
- Maven 3.6 or higher
- Open Liberty 26.0.0.2 or higher with MCP support
- Tavily API key (get one at [https://tavily.com](https://tavily.com))

## Configuration

### Environment Variables

The service requires the following environment variable:

- `TAVILY_API_KEY`: Your Tavily API key (required)

Optional environment variables for Liberty server:
- `HTTP_PORT`: HTTP port (default: 9080)
- `HTTPS_PORT`: HTTPS port (default: 9443)
- `TRUSTSTORE_PASSWORD`: Truststore password
- `TRUSTSTORE_PATH`: Path to truststore file

### Setting up Tavily API Key

1. Sign up for a Tavily account at [https://tavily.com](https://tavily.com)
2. Get your API key from the dashboard
3. Set the environment variable:
   ```bash
   export TAVILY_API_KEY=your_api_key_here
   ```

## Building

Build the service using Maven:

```bash
mvn clean package
```

This will create a WAR file in the `target` directory: `mcp-web-search-service-1.0.0.war`

## Running

### Using Liberty Maven Plugin

Start the server:
```bash
mvn liberty:dev
```

Stop the server:
```bash
mvn liberty:stop
```

### Manual Deployment

1. Copy the WAR file to your Liberty server's `dropins` directory
2. Start the Liberty server
3. The service will be available at `http://localhost:9080/websearch`

## MCP Tool Usage

The service exposes one MCP tool:

### `web_search`

Search the internet using Tavily's AI-powered search engine.

**Parameters:**

- `query` (required): The search query string
- `searchDepth` (optional): "basic" for quick results or "advanced" for comprehensive search (default: "basic")
- `maxResults` (optional): Maximum number of results to return, 1-20 (default: 5)
- `includeAnswer` (optional): Include an AI-generated answer (default: false)
- `includeRawContent` (optional): Include raw HTML content from pages (default: false)
- `includeImages` (optional): Include related images (default: false)
- `includeDomains` (optional): Comma-separated list of domains to include (e.g., "wikipedia.org,github.com")
- `excludeDomains` (optional): Comma-separated list of domains to exclude (e.g., "example.com")

**Example Response:**

```json
{
  "query": "artificial intelligence trends 2024",
  "results": [
    {
      "title": "Top AI Trends in 2024",
      "url": "https://example.com/ai-trends",
      "content": "The latest developments in artificial intelligence...",
      "score": 0.95
    }
  ],
  "answer": "In 2024, the main AI trends include...",
  "responseTime": 1.23
}
```

## API Examples

### Basic Search

```json
{
  "query": "climate change solutions"
}
```

### Advanced Search with Answer

```json
{
  "query": "what is quantum computing",
  "searchDepth": "advanced",
  "maxResults": 10,
  "includeAnswer": true
}
```

### Domain-Filtered Search

```json
{
  "query": "machine learning tutorials",
  "includeDomains": "github.com,stackoverflow.com,medium.com",
  "maxResults": 15
}
```

### Search with Images

```json
{
  "query": "mars rover images",
  "includeImages": true,
  "includeDomains": "nasa.gov"
}
```

## Architecture

The service follows a layered architecture:

1. **Model Layer** (`com.ibm.mcp.demo.model.websearch`):
   - `SearchResult`: Represents a single search result
   - `SearchResponse`: Represents the complete API response

2. **Service Layer** (`com.ibm.mcp.demo.services`):
   - `WebSearchService`: Handles Tavily API communication and response parsing

3. **Tools Layer** (`com.ibm.mcp.demo.tools`):
   - `WebSearchTools`: Exposes MCP tools for web search functionality

## Error Handling

The service handles various error scenarios:

- **Missing API Key**: Logs a warning at startup if `TAVILY_API_KEY` is not set
- **Invalid Query**: Returns error if query parameter is empty or null
- **API Errors**: Logs detailed error information and throws descriptive exceptions
- **Network Issues**: Handles timeouts and connection failures gracefully

## Logging

The service uses SLF4J with Logback for logging. Log levels:

- `DEBUG`: Detailed API request/response information
- `INFO`: General operational information
- `ERROR`: Error conditions and exceptions

Configure logging in `src/main/resources/logback.xml`.

## Development

### Project Structure

```
web-search-service/
├── src/
│   └── main/
│       ├── java/
│       │   └── com/ibm/mcp/demo/
│       │       ├── model/websearch/
│       │       │   ├── SearchResult.java
│       │       │   └── SearchResponse.java
│       │       ├── services/
│       │       │   └── WebSearchService.java
│       │       └── tools/
│       │           └── WebSearchTools.java
│       ├── liberty/config/
│       │   └── server.xml
│       └── resources/
│           └── logback.xml
└── pom.xml
```

### Adding New Features

To extend the service:

1. Add new fields to model classes if needed
2. Update `WebSearchService` to handle new Tavily API parameters
3. Expose new functionality through `WebSearchTools`
4. Update this README with new features

## Troubleshooting

### Service won't start
- Verify `TAVILY_API_KEY` is set
- Check Liberty server logs for errors
- Ensure all required Liberty features are installed

### API calls failing
- Verify your Tavily API key is valid
- Check your internet connection
- Review Tavily API rate limits and quotas
- Check service logs for detailed error messages

### No results returned
- Verify your query is not empty
- Try a different search query
- Check if domain filters are too restrictive
- Increase `maxResults` parameter

## License

This service is part of the MCP Services project.

## Support

For issues and questions:
- Check the main project README
- Review Tavily API documentation at [https://docs.tavily.com](https://docs.tavily.com)
- Check Liberty MCP documentation

---

Made with Bob