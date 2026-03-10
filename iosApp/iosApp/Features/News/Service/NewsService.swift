import Foundation
import Shared

final class SharedNewsService: NewsServiceProtocol {
    private let useCase: NewsUseCase

    init(useCase: NewsUseCase = Shared.NewsUseCaseFactory().make()) {
        self.useCase = useCase
    }

    func loadArticles() async throws -> [NewsArticleRow] {
        try await useCase.loadArticles()
        let state = useCase.state.value

        if let errorMessage = state.errorMessage, !errorMessage.isEmpty {
            throw NSError(domain: "SharedNewsService", code: 1, userInfo: [NSLocalizedDescriptionKey: errorMessage])
        }

        return state.articles.map { article in
            NewsArticleRow(
                id: article.id,
                title: article.title,
                summary: article.summary,
                url: article.url,
                sourceName: article.sourceName,
                publishedAt: article.publishedAtEpochMillis.map { Date(timeIntervalSince1970: TimeInterval($0) / 1000.0) }
            )
        }
    }
}
