import Foundation

@MainActor
final class MCPServersViewModel: ObservableObject {
    @Published private(set) var servers: [MCPServerRow] = []
    @Published private(set) var isLoading = false
    @Published private(set) var errorMessage: String?

    private let service: MCPServersServiceProtocol

    init(service: MCPServersServiceProtocol) {
        self.service = service
    }

    func onAppear() async {
        guard servers.isEmpty else { return }
        await loadServers()
    }

    func loadServers() async {
        isLoading = true
        errorMessage = nil
        defer { isLoading = false }

        do {
            servers = try await service.loadServers()
        } catch {
            if isCancellation(error) { return }
            servers = []
            errorMessage = error.localizedDescription
        }
    }

    private func isCancellation(_ error: Error) -> Bool {
        if error is CancellationError { return true }
        return error.localizedDescription.lowercased().contains("cancel")
    }
}
