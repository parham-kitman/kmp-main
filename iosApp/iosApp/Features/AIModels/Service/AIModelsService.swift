import Foundation
import Shared

final class SharedAIModelsService: AIModelsServiceProtocol {
    private let useCase: AIModelsUseCase

    init(useCase: AIModelsUseCase = Shared.AIModelsUseCaseFactory().make()) {
        self.useCase = useCase
    }

    func loadModels(query: String?, limit: Int, pipelineTag: String?, source: AIModelCatalogSource, sortOption: AIModelSortOption) async throws -> [AIModelRow] {
        // Keep wrapper as an interop adapter only; cross-platform query defaults live in shared.
        let normalizedQuery = query?.trimmingCharacters(in: .whitespacesAndNewlines) ?? ""
        let searchQuery = AIModelSearchQuery(
            query: normalizedQuery,
            limit: clampToInt32(limit),
            pipelineTag: pipelineTag,
            source: source.toSharedSource(),
            sortOrder: sortOption.toSharedSortOrder()
        )
        try await useCase.search(query: searchQuery)
        return try currentRows()
    }

    func loadModelDetail(modelId: String, source: AIModelCatalogSource) async throws -> AIModelDetail {
        let detail = try await useCase.loadDetail(
            modelId: modelId,
            source: source.toSharedSource()
        )

        return AIModelDetail(
            id: detail.id,
            name: detail.name,
            provider: detail.provider,
            imageURL: detail.imageUrl,
            subtitle: detail.subtitle,
            author: detail.author,
            libraryName: detail.libraryName,
            revision: detail.revision,
            pipelineTag: detail.pipelineTag,
            tags: detail.tags,
            likes: detail.likes?.intValue,
            downloads: detail.downloads?.intValue,
            runs: detail.runs?.intValue,
            isPrivate: detail.isPrivate?.boolValue,
            isDisabled: detail.isDisabled?.boolValue,
            inferenceStatus: detail.inferenceStatus,
            createdAt: dateFromEpochMillis(detail.createdAtEpochMillis),
            lastUpdated: dateFromEpochMillis(detail.lastUpdatedEpochMillis),
            gated: detail.gated,
            license: detail.license,
            languages: detail.languages,
            fileCount: Int(detail.fileCount),
            spaceCount: Int(detail.spaceCount),
            safetensorsTotalBytes: detail.safetensorsTotalBytes?.int64Value,
            usedStorageBytes: detail.usedStorageBytes?.int64Value,
            parameterCount: detail.parameterCount?.int64Value,
            precisionType: detail.precisionType,
            modelType: detail.modelType,
            architectures: detail.architectures,
            replicateExample: detail.replicateExample.map { example in
                AIModelReplicateExample(
                    id: example.id,
                    status: example.status,
                    createdAt: dateFromEpochMillis(example.createdAtEpochMillis),
                    completedAt: dateFromEpochMillis(example.completedAtEpochMillis),
                    inputKeyValues: example.inputKeyValues.map {
                        AIModelKeyValue(key: $0.key, value: $0.value)
                    },
                    metricsKeyValues: example.metricsKeyValues.map {
                        AIModelKeyValue(key: $0.key, value: $0.value)
                    },
                    outputURLs: example.outputUrls
                )
            }
        )
    }

    private func currentRows() throws -> [AIModelRow] {
        let state = useCase.state.value

        if let errorMessage = state.errorMessage, !errorMessage.isEmpty {
            throw NSError(domain: "SharedAIModelsService", code: 1, userInfo: [NSLocalizedDescriptionKey: errorMessage])
        }

        return state.models.map { model in
            AIModelRow(
                id: model.id,
                name: model.name,
                provider: model.provider,
                imageURL: model.imageUrl,
                summary: model.summary,
                tags: model.tags,
                pipelineTag: model.pipelineTag,
                likes: model.likes?.intValue,
                downloads: model.downloads?.intValue,
                runs: model.runs?.intValue,
                author: model.author,
                rankingScore: model.rankingScore?.doubleValue,
                rankingReasons: model.rankingReasons
            )
        }
    }

    private func dateFromEpochMillis(_ epochMillis: KotlinLong?) -> Date? {
        guard let epochMillis else { return nil }
        return Date(timeIntervalSince1970: TimeInterval(epochMillis.int64Value) / 1000)
    }

    private func clampToInt32(_ value: Int) -> Int32 {
        if value > Int(Int32.max) { return Int32.max }
        if value < Int(Int32.min) { return Int32.min }
        return Int32(value)
    }
}

private extension AIModelCatalogSource {
    func toSharedSource() -> Shared.AIModelCatalogSource {
        switch self {
        case .huggingFace:
            return Shared.AIModelCatalogSource.huggingFace
        case .replicate:
            return Shared.AIModelCatalogSource.replicate
        }
    }
}

private extension AIModelSortOption {
    func toSharedSortOrder() -> Shared.AIModelSortOrder {
        switch self {
        case .relevance:
            return Shared.AIModelSortOrder.relevance
        case .popularity:
            return Shared.AIModelSortOrder.popularity
        case .newest:
            return Shared.AIModelSortOrder.newest
        case .nameAscending:
            return Shared.AIModelSortOrder.nameAsc
        }
    }
}
