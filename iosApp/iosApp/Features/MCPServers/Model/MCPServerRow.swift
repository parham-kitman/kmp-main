import Foundation

struct MCPServerRow: Identifiable, Hashable {
    let id: String
    let name: String
    let category: String
    let capabilities: [String]
    let summary: String
    let repositoryURL: String?
    let sourceLabel: String
}
