import Foundation

#if DEBUG
struct PreviewMCPServersService: MCPServersServiceProtocol {
    func loadServers() async throws -> [MCPServerRow] {
        [
            MCPServerRow(
                id: "modelcontextprotocol/servers",
                name: "modelcontextprotocol/servers",
                category: "Official",
                capabilities: ["filesystem", "search", "tools"],
                summary: "Reference MCP server collection maintained by the MCP project.",
                repositoryURL: "https://github.com/modelcontextprotocol/servers",
                sourceLabel: "Official"
            )
        ]
    }
}
#endif
