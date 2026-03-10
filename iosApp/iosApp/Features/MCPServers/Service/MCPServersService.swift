import Foundation
import Shared

final class SharedMCPServersService: MCPServersServiceProtocol {
    private let useCase: MCPServersUseCase

    init(useCase: MCPServersUseCase = Shared.MCPServersUseCaseFactory().make()) {
        self.useCase = useCase
    }

    func loadServers() async throws -> [MCPServerRow] {
        try await useCase.loadServers()
        let state = useCase.state.value

        if let errorMessage = state.errorMessage, !errorMessage.isEmpty {
            throw NSError(domain: "SharedMCPServersService", code: 1, userInfo: [NSLocalizedDescriptionKey: errorMessage])
        }

        return state.servers.map { server in
            MCPServerRow(
                id: server.id,
                name: server.name,
                category: server.category,
                capabilities: server.capabilities,
                summary: server.summary,
                repositoryURL: server.repositoryUrl,
                sourceLabel: server.sourceLabel
            )
        }
    }
}
