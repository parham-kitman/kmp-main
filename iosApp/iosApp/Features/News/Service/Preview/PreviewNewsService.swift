import Foundation

#if DEBUG
struct PreviewNewsService: NewsServiceProtocol {
    func loadArticles() async throws -> [NewsArticleRow] {
        [
            NewsArticleRow(
                id: "https://openai.com/news/example",
                title: "OpenAI News Example",
                summary: "A preview item for the News tab.",
                url: "https://openai.com/news/example",
                sourceName: "OpenAI",
                publishedAt: Date()
            ),
        ]
    }
}
#endif
