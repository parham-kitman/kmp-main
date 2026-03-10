import Foundation

protocol MCPServersServiceProtocol {
    func loadServers() async throws -> [MCPServerRow]
}
