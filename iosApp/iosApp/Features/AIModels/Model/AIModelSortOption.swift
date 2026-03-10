import Foundation

enum AIModelSortOption: String, CaseIterable, Identifiable {
    case relevance
    case popularity
    case newest
    case nameAscending

    var id: String { rawValue }

    var title: String {
        switch self {
        case .relevance:
            return "Relevance"
        case .popularity:
            return "Popularity"
        case .newest:
            return "Newest"
        case .nameAscending:
            return "Name (A-Z)"
        }
    }
}
