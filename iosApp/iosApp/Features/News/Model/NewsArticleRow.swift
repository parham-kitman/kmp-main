import Foundation

struct NewsArticleRow: Identifiable, Hashable {
    let id: String
    let title: String
    let summary: String
    let url: String
    let sourceName: String
    let publishedAt: Date?
}
