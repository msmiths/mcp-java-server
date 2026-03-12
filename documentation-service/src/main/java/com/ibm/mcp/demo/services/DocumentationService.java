package com.ibm.mcp.demo.services;

import java.util.Arrays;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.ibm.mcp.demo.model.documentation.Document;

import jakarta.enterprise.context.ApplicationScoped;

/**
 * Service class for managing library operations such as retrieving rules, users, books, histories,
 * and performing lending and returning operations.
 */
@ApplicationScoped
public class DocumentationService {

    private static final Logger logger = LoggerFactory.getLogger(DocumentationService.class);

    /**
     * Returns the list of documentats from the DB.
     * 
     * @return List<Document>
     *          The list of documents.
     */
    public List<Document> getDocumentation() {
        return createMockedDocumentation();
    }

    /**
     * Create mocked documentation data that simulates a database response.
     */
    private static List<Document> createMockedDocumentation() {
        // Create sample documents
        List<Document> documents = Arrays.asList(
            new Document(
                "doc-001",
                "MCP Java SDK Quick Start Guide",
                "Getting Started",
                "This comprehensive guide covers the basics of setting up and using the MCP Java SDK. " +
                "Learn how to create your first MCP server, define tools, and handle client connections. " +
                "The guide includes step-by-step instructions, code examples, and best practices for " +
                "building robust MCP servers in Java.",
                Arrays.asList("java", "mcp", "quickstart", "tutorial"),
                "2026-02-24",
                "MCP Team"
            ),
            new Document(
                "doc-002",
                "Tool Implementation Best Practices",
                "Development",
                "Learn how to implement robust and efficient MCP tools following industry best practices. " +
                "This guide covers error handling, input validation, response formatting, and performance " +
                "optimization. Includes real-world examples and common pitfalls to avoid when building " +
                "production-ready MCP tools.",
                Arrays.asList("tools", "best-practices", "development", "patterns"),
                "2026-02-23",
                "Engineering Team"
            ),
            new Document(
                "doc-003",
                "Transport Layer Configuration",
                "Configuration",
                "Detailed guide on configuring different transport layers for MCP servers. Covers STDIO " +
                "transport for process-based communication, HTTP/SSE transport for web-based integration, " +
                "and Streamable HTTP for efficient bidirectional communication. Includes configuration " +
                "examples, security considerations, and performance tuning tips.",
                Arrays.asList("transport", "configuration", "stdio", "http", "sse"),
                "2026-02-22",
                "DevOps Team"
            ),
            new Document(
                "doc-004",
                "Resource Management in MCP",
                "Advanced Topics",
                "Understanding how to expose and manage resources in MCP servers. Learn about resource " +
                "URIs, templates, content types, and dynamic resource generation. This guide covers both " +
                "static and dynamic resources, caching strategies, and integration with external data sources.",
                Arrays.asList("resources", "advanced", "uri", "templates"),
                "2026-02-21",
                "Architecture Team"
            ),
            new Document(
                "doc-005",
                "Security and Authentication",
                "Security",
                "Comprehensive guide to securing your MCP server implementations. Covers authentication " +
                "mechanisms, authorization patterns, API key management, OAuth integration, and best " +
                "practices for protecting sensitive data. Includes examples of common security vulnerabilities " +
                "and how to prevent them.",
                Arrays.asList("security", "authentication", "authorization", "oauth"),
                "2026-02-20",
                "Security Team"
            )
        );

        return documents;
    }
}

// Made with Bob
