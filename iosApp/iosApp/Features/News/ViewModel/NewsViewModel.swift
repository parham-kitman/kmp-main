import Foundation

@MainActor
final class NewsViewModel: ObservableObject {
    @Published private(set) var articles: [NewsArticleRow] = []
    @Published private(set) var isLoading = false
    @Published private(set) var errorMessage: String?

    private let service: NewsServiceProtocol

    init(service: NewsServiceProtocol) {
        self.service = service
    }

    func onAppear() async {
        guard articles.isEmpty else { return }
        await loadArticles()
    }

    func loadArticles() async {
        isLoading = true
        errorMessage = nil
        defer { isLoading = false }

        do {
            articles = try await service.loadArticles()
        } catch {
            if isCancellation(error) { return }
            articles = []
            errorMessage = error.localizedDescription
        }
    }

    private func isCancellation(_ error: Error) -> Bool {
        if error is CancellationError { return true }
        return error.localizedDescription.lowercased().contains("cancel")
    }
}
