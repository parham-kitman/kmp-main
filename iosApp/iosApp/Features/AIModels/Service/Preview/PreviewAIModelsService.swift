import Foundation

#if DEBUG
struct PreviewAIModelsService: AIModelsServiceProtocol {
    private let models: [AIModelRow] = [
        AIModelRow(
            id: "preview/llama",
            name: "Llama 3 8B",
            provider: "Hugging Face",
            imageURL: nil,
            summary: "Preview model for SwiftUI canvas",
            tags: ["chat", "instruct"],
            pipelineTag: "text-generation",
            likes: 5400,
            downloads: 920000,
            runs: nil,
            author: "meta-llama"
        )
    ]

    func loadModels(query: String?, limit: Int, pipelineTag: String?, source: AIModelCatalogSource, sortOption: AIModelSortOption) async throws -> [AIModelRow] {
        Array(models.prefix(max(limit, 1)))
    }

    func loadModelDetail(modelId: String, source: AIModelCatalogSource) async throws -> AIModelDetail {
        let model = models.first(where: { $0.id == modelId }) ?? models[0]
        return AIModelDetail(
            id: model.id,
            name: model.name,
            provider: model.provider,
            imageURL: model.imageURL,
            subtitle: model.summary,
            author: model.author,
            libraryName: nil,
            revision: nil,
            pipelineTag: model.pipelineTag,
            tags: model.tags,
            likes: model.likes,
            downloads: model.downloads,
            runs: model.runs,
            isPrivate: nil,
            isDisabled: nil,
            inferenceStatus: nil,
            createdAt: nil,
            lastUpdated: nil,
            gated: nil,
            license: nil,
            languages: [],
            fileCount: 0,
            spaceCount: 0,
            safetensorsTotalBytes: nil,
            usedStorageBytes: nil,
            parameterCount: nil,
            precisionType: nil,
            modelType: nil,
            architectures: [],
            replicateExample: nil
        )
    }
}
#endif
