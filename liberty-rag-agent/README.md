# WebSphere Liberty RAG Agent

A Retrieval-Augmented Generation (RAG) agent that provides intelligent assistance for WebSphere Liberty by searching and querying the official documentation.

## Overview

This RAG agent combines several technologies to provide accurate, context-aware answers about WebSphere Liberty:

- **Document Crawling**: Uses the Tavily API to crawl and extract content from the WebSphere Liberty documentation
- **Embeddings**: Generates semantic embeddings using LangChain4J's all-MiniLM-L6-v2 model
- **Vector Storage**: Stores embeddings in Pinecone for efficient similarity search
- **Answer Generation**: Uses OpenAI's GPT-4 to generate comprehensive answers based on retrieved documentation

## Architecture

```
┌─────────────────────────────────────────────────────────────┐
│                    Liberty RAG Agent                        │
├─────────────────────────────────────────────────────────────┤
│                                                             │
│  ┌──────────────────┐      ┌──────────────────┐             │
│  │ Document Crawler │─────▶│ Embedding Service│             │
│  │   (Tavily API)   │      │  (LangChain4J)   │             │
│  └──────────────────┘      └──────────────────┘             │
│           │                          │                      │
│           │                          ▼                      │
│           │                 ┌──────────────────┐            │
│           │                 │  Vector Store    │            │
│           │                 │   (Pinecone)     │            │
│           │                 └──────────────────┘            │
│           │                         │                       │
│           ▼                         │                       │
│  ┌──────────────────┐               │                       │
│  │   RAG Service    │◀──────────────┘                       │
│  │  (Query + Gen)   │                                       │
│  └──────────────────┘                                       │
│           │                                                 │
│           ▼                                                 │
│  ┌──────────────────┐                                       │
│  │   MCP Tools      │                                       │
│  │  (API Interface) │                                       │
│  └──────────────────┘                                       │
└─────────────────────────────────────────────────────────────┘
```

## Features

- **Intelligent Documentation Search**: Semantic search across WebSphere Liberty documentation
- **Context-Aware Answers**: Generates answers based on relevant documentation chunks
- **Source Attribution**: Provides source URLs for all information
- **MCP Integration**: Exposes functionality as MCP tools for AI assistants
- **Configurable**: Supports custom documentation URLs and search parameters

## Prerequisites

- Java 21 or later
- Maven 3.8 or later
- WebSphere Liberty 26.0.0.2 or later
- API Keys:
  - Tavily API key (for documentation crawling)
  - Pinecone API key (for vector storage)
  - OpenAI API key (for answer generation)

## Configuration

### Environment Variables

Configure the following environment variables in `src/main/liberty/config/server.env`:

```bash
# Tavily API Configuration
TAVILY_API_KEY=your-tavily-api-key-here

# Pinecone Configuration
PINECONE_API_KEY=your-pinecone-api-key-here
PINECONE_ENVIRONMENT=us-west1-gcp
PINECONE_PROJECT_ID=your-project-id-here
PINECONE_INDEX_NAME=liberty-docs
PINECONE_NAMESPACE=default

# OpenAI Configuration
OPENAI_API_KEY=your-openai-api-key-here
```

### Obtaining API Keys

1. **Tavily API**: Sign up at [https://tavily.com](https://tavily.com)
2. **Pinecone**: Sign up at [https://www.pinecone.io](https://www.pinecone.io)
3. **OpenAI**: Sign up at [https://platform.openai.com](https://platform.openai.com)

## Building

Build the project using Maven:

```bash
mvn clean package
```

## Running

### Start the Liberty Server

```bash
mvn liberty:run
```

The server will start on port 9085 (HTTP) and 9445 (HTTPS).

### Automatic Documentation Indexing

**The documentation is automatically indexed on startup!**

When the server starts, it will:
1. Automatically crawl the WebSphere Liberty documentation website
2. Generate embeddings for all documentation chunks
3. Store them in Pinecone for fast retrieval

This process runs in the background and takes 10-30 minutes. The application is available immediately, but answers will improve as indexing progresses.

**Configuration:**
- Set `LIBERTY_DOCS_AUTO_INDEX=false` in server.env to disable auto-indexing
- Set `LIBERTY_DOCS_BASE_URL` to crawl a different documentation URL

**Check indexing status:**
```bash
curl http://localhost:9085/rag/tools/liberty_docs_status
```

**Manual indexing (if needed):**
```bash
curl -X POST http://localhost:9085/rag/tools/liberty_docs_index \
  -H "Content-Type: application/json" \
  -d '{}'
```

## Usage

### MCP Tools

The agent exposes three MCP tools:

#### 1. Query Documentation

Ask questions about WebSphere Liberty:

```json
{
  "name": "liberty_docs_query",
  "arguments": {
    "query": "How do I configure SSL in WebSphere Liberty?",
    "maxResults": 5,
    "includeSources": true
  }
}
```

**Response:**
```json
{
  "answer": "To configure SSL in WebSphere Liberty...",
  "query": "How do I configure SSL in WebSphere Liberty?",
  "processingTimeMs": 1234,
  "sources": [
    {
      "url": "https://www.ibm.com/docs/en/was-liberty/core?topic=...",
      "title": "Configuring SSL",
      "category": "security",
      "relevanceScore": 0.95
    }
  ]
}
```

#### 2. Index Documentation

Manually trigger indexing or refresh the documentation (normally done automatically on startup):

```json
{
  "name": "liberty_docs_index",
  "arguments": {
    "baseUrl": "https://www.ibm.com/docs/en/was-liberty/core"
  }
}
```

**Note:** Documentation is automatically indexed on startup, so manual indexing is typically only needed to refresh the index.

#### 3. Check Status

Check if the agent is ready and view indexing progress:

```json
{
  "name": "liberty_docs_status",
  "arguments": {}
}
```

**Response includes:**
- Agent readiness status
- Indexing completion status
- Number of chunks indexed
- Current indexing state (in progress, completed, or failed)

### Programmatic Usage

```java
@Inject
private LibertyDocumentationAgent agent;

// Index documentation (one-time setup)
int chunksIndexed = agent.indexDocumentation();

// Query the documentation
RagQueryRequest request = new RagQueryRequest("How do I configure SSL?");
request.setMaxResults(5);
RagQueryResponse response = agent.askQuestion(request);

System.out.println(response.getAnswer());
for (SourceReference source : response.getSources()) {
    System.out.println("Source: " + source.getUrl());
}
```

## Project Structure

```
liberty-rag-agent/
├── src/
│   ├── main/
│   │   ├── java/com/ibm/mcp/rag/
│   │   │   ├── agent/
│   │   │   │   └── LibertyDocumentationAgent.java
│   │   │   ├── model/
│   │   │   │   ├── DocumentChunk.java
│   │   │   │   ├── RagQueryRequest.java
│   │   │   │   └── RagQueryResponse.java
│   │   │   ├── service/
│   │   │   │   ├── DocumentCrawlerService.java
│   │   │   │   ├── EmbeddingService.java
│   │   │   │   ├── RagService.java
│   │   │   │   └── VectorStoreService.java
│   │   │   └── tools/
│   │   │       └── LibertyRagTools.java
│   │   ├── liberty/config/
│   │   │   ├── server.xml
│   │   │   └── server.env
│   │   └── resources/
│   │       └── logback.xml
│   └── test/
│       └── java/com/ibm/mcp/rag/
│           ├── model/
│           │   └── DocumentChunkTest.java
│           └── service/
│               ├── DocumentCrawlerServiceTest.java
│               └── EmbeddingServiceTest.java
├── pom.xml
└── README.md
```

## Key Components

### DocumentCrawlerService

Crawls the WebSphere Liberty documentation using the Tavily API:
- Maps the documentation site to discover all pages
- Extracts content from each page
- Splits content into manageable chunks (1000 chars with 200 char overlap)

### EmbeddingService

Generates and manages embeddings:
- Uses all-MiniLM-L6-v2 model (384-dimensional vectors)
- Batch processes document chunks
- Stores embeddings with metadata in Pinecone

### RagService

Orchestrates the RAG pipeline:
- Retrieves relevant documentation chunks using semantic search
- Builds context from retrieved chunks
- Generates answers using GPT-4
- Returns answers with source attribution

### LibertyDocumentationAgent

High-level agent interface:
- Provides simple API for indexing and querying
- Manages the complete RAG workflow
- Exposes functionality as MCP tools

## Testing

Run the unit tests:

```bash
mvn test
```

Run with coverage:

```bash
mvn clean test jacoco:report
```

## Performance Considerations

- **Indexing**: Initial indexing may take 10-30 minutes depending on documentation size
- **Query Time**: Typical query response time is 1-3 seconds
- **Chunk Size**: Default 1000 characters balances context and precision
- **Max Results**: Default 5 chunks provides good context without overwhelming the LLM

## Troubleshooting

### Agent Not Ready

Check the status endpoint to diagnose issues:

```bash
curl http://localhost:9085/rag/tools/liberty_docs_status
```

Common issues:
- Missing API keys in environment variables
- Pinecone index not created
- Documentation not indexed

### Poor Answer Quality

- Increase `maxResults` to retrieve more context
- Verify documentation is properly indexed
- Check that relevant documentation exists for the query

### Slow Performance

- Reduce `maxResults` to retrieve fewer chunks
- Ensure Pinecone index is in the same region
- Check network connectivity to external services

## License

Copyright IBM Corporation 2026

## Contributing

Contributions are welcome! Please ensure:
- All code includes comprehensive JavaDoc
- Unit tests cover new functionality
- Code follows existing style conventions

## Support

For issues and questions:
- Check the [WebSphere Liberty documentation](https://www.ibm.com/docs/en/was-liberty/core)
- Review the logs in `logs/liberty-rag-agent.log`
- Contact the development team

---

Made with Bob