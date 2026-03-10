import Foundation
@testable import TestKMP

enum MockNewsServiceError: LocalizedError {
    case forced(String)

    var errorDescription: String? {
        switch self {
        case .forced(let message):
            return message
        }
    }
}

final class MockNewsService: NewsServiceProtocol {
    private(set) var loadArticlesCallCount = 0
    var loadArticlesHandler: (() async throws -> [NewsArticleRow])?

    private let sampleArticles: [NewsArticleRow]

    init(sampleArticles: [NewsArticleRow] = [
        NewsArticleRow(
            id: "https://openai.com/news/example",
            title: "OpenAI update",
            summary: "Summary",
            url: "https://openai.com/news/example",
            sourceName: "OpenAI",
            publishedAt: Date()
        ),
    ]) {
        self.sampleArticles = sampleArticles
    }

    func loadArticles() async throws -> [NewsArticleRow] {
        loadArticlesCallCount += 1

        if let loadArticlesHandler {
            return try await loadArticlesHandler()
        }

        return sampleArticles
    }
}
