import Foundation
@testable import TestKMP

enum MockMCPServersServiceError: LocalizedError {
    case forced(String)

    var errorDescription: String? {
        switch self {
        case .forced(let message):
            return message
        }
    }
}

final class MockMCPServersService: MCPServersServiceProtocol {
    private(set) var loadServersCallCount = 0
    var loadServersHandler: (() async throws -> [MCPServerRow])?

    private let sampleRows: [MCPServerRow]

    init(sampleRows: [MCPServerRow] = [
        MCPServerRow(
            id: "modelcontextprotocol/servers",
            name: "MCP Servers",
            category: "Official",
            capabilities: ["filesystem", "search", "tools"],
            summary: "Reference MCP server collection maintained by the MCP project.",
            repositoryURL: "https://github.com/modelcontextprotocol/servers",
            sourceLabel: "Official"
        ),
        MCPServerRow(
            id: "acme/mcp-postgres",
            name: "MCP Postgres",
            category: "Databases",
            capabilities: ["postgres", "search"],
            summary: "Postgres MCP server",
            repositoryURL: "https://github.com/acme/mcp-postgres",
            sourceLabel: "github/search"
        ),
    ]) {
        self.sampleRows = sampleRows
    }

    func loadServers() async throws -> [MCPServerRow] {
        loadServersCallCount += 1

        if let loadServersHandler {
            return try await loadServersHandler()
        }

        return sampleRows
    }
}
