import Foundation

struct AIModelRow: Identifiable, Hashable {
    let id: String
    let name: String
    let provider: String
    let imageURL: String?
    let summary: String
    let tags: [String]
    let pipelineTag: String?
    let likes: Int?
    let downloads: Int?
    let runs: Int?
    let author: String?
    let rankingScore: Double?
    let rankingReasons: [String]

    init(
        id: String,
        name: String,
        provider: String,
        imageURL: String?,
        summary: String,
        tags: [String],
        pipelineTag: String?,
        likes: Int?,
        downloads: Int?,
        runs: Int?,
        author: String?,
        rankingScore: Double? = nil,
        rankingReasons: [String] = []
    ) {
        self.id = id
        self.name = name
        self.provider = provider
        self.imageURL = imageURL
        self.summary = summary
        self.tags = tags
        self.pipelineTag = pipelineTag
        self.likes = likes
        self.downloads = downloads
        self.runs = runs
        self.author = author
        self.rankingScore = rankingScore
        self.rankingReasons = rankingReasons
    }
}

struct AIModelDetail: Identifiable, Hashable {
    let id: String
    let name: String
    let provider: String
    let imageURL: String?
    let subtitle: String?
    let author: String?
    let libraryName: String?
    let revision: String?
    let pipelineTag: String?
    let tags: [String]
    let likes: Int?
    let downloads: Int?
    let runs: Int?
    let isPrivate: Bool?
    let isDisabled: Bool?
    let inferenceStatus: String?
    let createdAt: Date?
    let lastUpdated: Date?
    let gated: String?
    let license: String?
    let languages: [String]
    let fileCount: Int
    let spaceCount: Int
    let safetensorsTotalBytes: Int64?
    let usedStorageBytes: Int64?
    let parameterCount: Int64?
    let precisionType: String?
    let modelType: String?
    let architectures: [String]
    let replicateExample: AIModelReplicateExample?
}

struct AIModelReplicateExample: Hashable {
    let id: String?
    let status: String?
    let createdAt: Date?
    let completedAt: Date?
    let inputKeyValues: [AIModelKeyValue]
    let metricsKeyValues: [AIModelKeyValue]
    let outputURLs: [String]
}

struct AIModelKeyValue: Hashable {
    let key: String
    let value: String
}

extension AIModelDetail {
    var isReplicateProvider: Bool {
        provider.localizedCaseInsensitiveContains("replicate")
    }

    var visibilityLabel: String {
        guard let isPrivate else { return "Unknown" }
        return isPrivate ? "Private" : "Public"
    }

    var disabledLabel: String {
        guard let isDisabled else { return "Unknown" }
        return isDisabled ? "Disabled" : "Active"
    }

    var inferenceLabel: String {
        guard let inferenceStatus else { return "Unknown" }
        return inferenceStatus.capitalized
    }

    var shortRevision: String {
        guard let revision else { return "Unknown" }
        return String(revision.prefix(8))
    }
}

extension Int64 {
    var formattedBytes: String {
        let formatter = ByteCountFormatter()
        formatter.countStyle = .file
        formatter.allowedUnits = [.useKB, .useMB, .useGB, .useTB]
        formatter.includesUnit = true
        formatter.isAdaptive = true
        return formatter.string(fromByteCount: self)
    }

    var formattedParameters: String {
        switch self {
        case 1_000_000_000...:
            return "\(Self.formatOneDecimal(Double(self) / 1_000_000_000))B"
        case 1_000_000...:
            return "\(Self.formatOneDecimal(Double(self) / 1_000_000))M"
        case 1_000...:
            return "\(Self.formatOneDecimal(Double(self) / 1_000))K"
        default:
            return "\(self)"
        }
    }

    private static func formatOneDecimal(_ value: Double) -> String {
        let raw = String(format: "%.1f", value)
        return raw.hasSuffix(".0") ? String(raw.dropLast(2)) : raw
    }
}
