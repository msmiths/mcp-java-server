# GNews API Integration

This document describes the GNews API integration that has been added to the MCP Java Server project.

## Overview

The news service provides two MCP tools for accessing news articles via the GNews API:
1. **search_news** - Search for news articles matching specific keywords
2. **get_top_headlines** - Get trending news headlines by category

## Components

### Model Classes

Located in `src/main/java/com/ibm/mcp/demo/model/news/`:

- **Article.java** - Represents a news article with fields:
  - `id` - Unique identifier
  - `title` - Article title
  - `description` - Brief description
  - `content` - Full article content
  - `url` - Article URL
  - `image` - Main image URL
  - `publishedAt` - Publication date (ISO 8601)
  - `lang` - Language code
  - `source` - Source information

- **Source.java** - Represents the news source with fields:
  - `id` - Source identifier
  - `name` - Source name
  - `url` - Source homepage
  - `country` - Source country code

- **NewsResponse.java** - API response wrapper with fields:
  - `totalArticles` - Total number of articles found
  - `articles` - List of Article objects

### Service Layer

**NewsService.java** (`src/main/java/com/ibm/mcp/demo/services/`)

Handles HTTP communication with the GNews API:
- Uses Java 11+ HttpClient for API calls
- Implements JSON parsing with JSON-B
- Provides methods for search and top headlines
- Handles error cases and logging

### MCP Tools

**NewsTools.java** (`src/main/java/com/ibm/mcp/demo/tools/`)

Exposes two MCP tools:

#### 1. search_news

Search for news articles with advanced filtering.

**Parameters:**
- `query` (required) - Search keywords (max 200 characters)
- `lang` (optional) - Language code (e.g., "en")
- `country` (optional) - Country code (e.g., "us")
- `max` (optional) - Maximum articles to return (1-100)
- `in` (optional) - Search in fields: "title", "description", "content"
- `from` (optional) - Start date (ISO 8601 format)
- `to` (optional) - End date (ISO 8601 format)
- `sortBy` (optional) - Sort by "publishedAt" or "relevance"

**Example:**
```json
{
  "query": "artificial intelligence",
  "lang": "en",
  "country": "us",
  "max": 10,
  "sortBy": "publishedAt"
}
```

#### 2. get_top_headlines

Get trending news headlines.

**Parameters:**
- `category` (optional) - One of: "general", "world", "nation", "business", "technology", "entertainment", "sports", "science", "health"
- `lang` (optional) - Language code (e.g., "en")
- `country` (optional) - Country code (e.g., "us")
- `max` (optional) - Maximum articles to return (1-100)
- `from` (optional) - Start date (ISO 8601 format)
- `to` (optional) - End date (ISO 8601 format)

**Example:**
```json
{
  "category": "technology",
  "lang": "en",
  "max": 5
}
```

## Configuration

### API Key Setup

1. Get your API key from [GNews.io](https://gnews.io/)
2. Add it to `src/main/liberty/config/server.env`:
   ```
   GNEWS_API_KEY=your_actual_api_key_here
   ```

### Dependencies

The following dependency was added to `pom.xml`:

```xml
<dependency>
    <groupId>jakarta.json.bind</groupId>
    <artifactId>jakarta.json.bind-api</artifactId>
    <version>3.0.0</version>
    <scope>provided</scope>
</dependency>
```

## API Documentation

Full GNews API documentation: https://docs.gnews.io/

### Supported Languages

Use 2-letter ISO 639-1 codes: ar, zh, nl, en, fr, de, el, he, hi, it, ja, ml, mr, no, pt, ro, ru, es, sv, ta, te, uk

### Supported Countries

Use 2-letter ISO 3166-1 codes: au, br, ca, cn, eg, fr, de, gr, hk, in, ie, il, it, jp, nl, no, pk, pe, ph, pt, ro, ru, sg, es, se, ch, tw, ua, gb, us

### Categories

- general
- world
- nation
- business
- technology
- entertainment
- sports
- science
- health

## Usage Example

Once the server is running, the MCP tools can be invoked by MCP clients:

```json
{
  "method": "tools/call",
  "params": {
    "name": "search_news",
    "arguments": {
      "query": "climate change",
      "lang": "en",
      "max": 5,
      "sortBy": "relevance"
    }
  }
}
```

## Error Handling

The service handles various error scenarios:
- Missing API key (logs warning)
- HTTP errors (throws IOException with status code)
- JSON parsing errors (throws IOException with details)
- Network timeouts (30 second timeout configured)

All errors are logged with appropriate context for debugging.

## Building and Running

1. Ensure your API key is configured in `server.env`
2. Build the project:
   ```bash
   mvn clean package
   ```
3. Deploy to Liberty server or run with:
   ```bash
   mvn liberty:dev
   ```

## Testing

To test the news service:

1. Start the MCP server
2. Use an MCP client to call the tools
3. Verify the response contains article data

Example test query:
```bash
# Search for recent AI news
curl -X POST http://localhost:9080/mcp/tools/call \
  -H "Content-Type: application/json" \
  -d '{
    "name": "search_news",
    "arguments": {
      "query": "artificial intelligence",
      "lang": "en",
      "max": 3
    }
  }'
```

## Rate Limits

GNews API has rate limits based on your subscription plan. Check your plan details at https://gnews.io/pricing

## Support

For issues with:
- GNews API: https://gnews.io/docs
- MCP Server: Check server logs in Liberty
- Integration: Review the service and tool implementations