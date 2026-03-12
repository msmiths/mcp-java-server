# MCP Documentation Server (Java)

A Model Context Protocol (MCP) server implementation in Java that provides documentation from a mocked database. This server demonstrates how to build production-ready MCP servers using the official Java SDK.

## Features

- ✅ **Dual Transport Support**: STDIO and HTTP/SSE transports
- ✅ **Tool Implementation**: `get_documentation_from_database` tool with mocked data
- ✅ **Structured Logging**: Configurable logging with Logback
- ✅ **Error Handling**: Comprehensive error handling and graceful shutdown
- ✅ **Production Ready**: Built with enterprise-grade Java patterns
- ✅ **Embedded Web Server**: Jetty for HTTP/SSE transport

## Architecture

```
┌─────────────────────────────────────────────────────────────┐
│                     AI Agent / Client                       │
└────────────────────┬────────────────────────────────────────┘
                     │
                     │ JSON-RPC over STDIO or HTTP/SSE
                     │
┌────────────────────▼────────────────────────────────────────┐
│              MCP Documentation Server                       │
│  ┌──────────────────────────────────────────────────────┐   │
│  │  Transport Layer (STDIO / HTTP SSE)                  │   │
│  └──────────────────┬───────────────────────────────────┘   │
│                     │                                       │
│  ┌──────────────────▼───────────────────────────────────┐   │
│  │  MCP Server Core                                     │   │
│  │  - Capability Negotiation                            │   │
│  │  - Tool Registry                                     │   │
│  │  - Request Handling                                  │   │
│  └──────────────────┬───────────────────────────────────┘   │
│                     │                                       │
│  ┌──────────────────▼───────────────────────────────────┐   │
│  │  Tool: get_documentation_from_database               │   │
│  │  - Mocked Database Query                             │   │
│  │  - JSON Response Formatting                          │   │
│  └──────────────────────────────────────────────────────┘   │
└─────────────────────────────────────────────────────────────┘
```

## Prerequisites

- Java 17 or higher
- Maven 3.6 or higher

## Building the Project

```bash
cd mcp-java-server
mvn clean package
```

This creates an executable JAR file at:
```
target/mcp-documentation-server-1.0.0.jar
```

## Running the Server

### STDIO Transport (Default)

For process-based communication (recommended for IDE integrations):

```bash
java -jar target/mcp-documentation-server-1.0.0.jar
```

Or explicitly:

```bash
java -jar target/mcp-documentation-server-1.0.0.jar stdio
```

### HTTP/SSE Transport

For web-based communication:

```bash
java -jar target/mcp-documentation-server-1.0.0.jar http 8080
```

The server will start on port 8080 with endpoints:
- SSE endpoint: `http://localhost:8080/mcp/sse`
- Message endpoint: `http://localhost:8080/mcp/message`

## Available Tools

### `get_documentation_from_database`

Retrieves documentation from a mocked database.

**Parameters:** None

**Returns:** JSON object containing:
- `documents`: Array of documentation entries
  - `id`: Document identifier
  - `title`: Document title
  - `category`: Document category
  - `content`: Full documentation content
  - `tags`: Array of tags
  - `lastUpdated`: Last update date
  - `author`: Document author
- `metadata`: Query metadata
  - `totalDocuments`: Total number of documents
  - `database`: Database name
  - `queryTime`: Query execution time
  - `version`: API version

**Example Response:**

```json
{
  "documents": [
    {
      "id": "doc-001",
      "title": "MCP Java SDK Quick Start Guide",
      "category": "Getting Started",
      "content": "This comprehensive guide covers the basics...",
      "tags": ["java", "mcp", "quickstart", "tutorial"],
      "lastUpdated": "2026-02-24",
      "author": "MCP Team"
    }
  ],
  "metadata": {
    "totalDocuments": 5,
    "database": "mocked_documentation_db",
    "queryTime": "15ms",
    "version": "1.0.0"
  }
}
```

## Integration Examples

### Claude Desktop

Add to your Claude Desktop configuration (`~/Library/Application Support/Claude/claude_desktop_config.json` on macOS):

```json
{
  "mcpServers": {
    "documentation": {
      "command": "java",
      "args": [
        "-jar",
        "/path/to/mcp-documentation-server-1.0.0.jar"
      ]
    }
  }
}
```

### Custom MCP Client (Python)

```python
from mcp import ClientSession, StdioServerParameters
from mcp.client.stdio import stdio_client

server_params = StdioServerParameters(
    command="java",
    args=["-jar", "/path/to/mcp-documentation-server-1.0.0.jar"]
)

async with stdio_client(server_params) as (read, write):
    async with ClientSession(read, write) as session:
        await session.initialize()
        
        # List available tools
        tools = await session.list_tools()
        print(f"Available tools: {tools}")
        
        # Call the documentation tool
        result = await session.call_tool("get_documentation_from_database", {})
        print(f"Documentation: {result}")
```

### HTTP/SSE Client (cURL)

```bash
# Start server with HTTP transport
java -jar target/mcp-documentation-server-1.0.0.jar http 8080

# Connect to SSE endpoint
curl -N http://localhost:8080/mcp/sse

# Send a tool call request
curl -X POST http://localhost:8080/mcp/message \
  -H "Content-Type: application/json" \
  -d '{
    "jsonrpc": "2.0",
    "id": 1,
    "method": "tools/call",
    "params": {
      "name": "get_documentation_from_database",
      "arguments": {}
    }
  }'
```

## Project Structure

```
mcp-java-server/
├── pom.xml                          # Maven configuration
├── README.md                        # This file
├── src/
│   └── main/
│       ├── java/
│       │   └── com/
│       │       └── example/
│       │           └── mcp/
│       │               ├── McpDocumentationServer.java  # Main server class
│       │               └── model/
│       │                   ├── Document.java            # Document model
│       │                   ├── DocumentationResponse.java
│       │                   └── Metadata.java            # Metadata model
│       └── resources/
│           └── logback.xml          # Logging configuration
└── target/
    └── mcp-documentation-server-1.0.0.jar  # Built JAR file
```

## Configuration

### Logging

Edit `src/main/resources/logback.xml` to adjust logging levels:

```xml
<logger name="com.example.mcp" level="DEBUG" />
<logger name="io.modelcontextprotocol" level="INFO" />
```

### Server Capabilities

The server is configured with the following capabilities:
- **Tools**: Enabled with list change notifications
- **Logging**: Enabled for structured logging

## Development

### Adding New Tools

1. Create a new tool specification in `McpDocumentationServer.java`:

```java
private static void registerNewTool(McpSyncServer server) {
    McpSchema.JsonSchema schema = new McpSchema.JsonSchema(
        "object",
        Map.of("param", Map.of("type", "string")),
        List.of("param"),
        null, null, null
    );
    
    McpServerFeatures.SyncToolSpecification toolSpec = 
        McpServerFeatures.SyncToolSpecification.builder()
            .tool(McpSchema.Tool.builder()
                .name("new_tool")
                .description("Description of the new tool")
                .inputSchema(schema)
                .build())
            .callHandler((exchange, request) -> {
                // Tool implementation
                return McpSchema.CallToolResult.builder()
                    .content(List.of(new McpSchema.TextContent("Result")))
                    .isError(false)
                    .build();
            })
            .build();
    
    server.addTool(toolSpec);
}
```

2. Register the tool in `createServer()`:

```java
registerNewTool(server);
```

### Running Tests

```bash
mvn test
```

### Building Without Tests

```bash
mvn clean package -DskipTests
```

## Troubleshooting

### Port Already in Use (HTTP mode)

If port 8080 is already in use, specify a different port:

```bash
java -jar target/mcp-documentation-server-1.0.0.jar http 8081
```

### Java Version Issues

Ensure you're using Java 17 or higher:

```bash
java -version
```

### Dependency Issues

Clean and rebuild:

```bash
mvn clean install -U
```

## Technology Stack

- **MCP Java SDK**: 1.0.0
- **Jackson**: 3.0.3 (JSON processing)
- **Jetty**: 11.0.19 (HTTP server)
- **SLF4J + Logback**: Logging
- **Reactor**: Reactive programming support

## License

MIT License

## References

- [MCP Specification](https://modelcontextprotocol.io/specification)
- [MCP Java SDK Documentation](https://modelcontextprotocol.github.io/java-sdk/)
- [MCP Java SDK GitHub](https://github.com/modelcontextprotocol/java-sdk)
- [Spring AI MCP Integration](https://docs.spring.io/spring-ai/reference/2.0-SNAPSHOT/api/mcp/mcp-overview.html)

## Support

For issues and questions:
- MCP Java SDK: https://github.com/modelcontextprotocol/java-sdk/issues
- MCP Specification: https://github.com/modelcontextprotocol/specification/issues

---

**Note**: This is a demonstration server with mocked data. For production use, replace the mocked database with actual database connectivity.