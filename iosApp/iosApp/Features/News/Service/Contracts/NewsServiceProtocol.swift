import Foundation

protocol NewsServiceProtocol {
    func loadArticles() async throws -> [NewsArticleRow]
}
