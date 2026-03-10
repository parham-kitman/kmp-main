import Foundation
@testable import TestKMP

enum MockAIModelsServiceError: LocalizedError {
    case forced(String)

    var errorDescription: String? {
        switch self {
        case .forced(let message):
            return message
        }
    }
}

final class MockAIModelsService: AIModelsServiceProtocol {
    struct LoadModelsCall: Equatable {
        let query: String?
        let limit: Int
        let pipelineTag: String?
        let source: AIModelCatalogSource
        let sortOption: AIModelSortOption
    }

    struct LoadDetailCall: Equatable {
        let modelId: String
        let source: AIModelCatalogSource
    }

    static let sampleRows: [AIModelRow] = [
        AIModelRow(id: "hf/meta-llama-3-8b", name: "Llama 3 8B", provider: "Hugging Face", imageURL: nil, summary: "General purpose chat model", tags: ["chat", "instruct"], pipelineTag: "text-generation", likes: 5400, downloads: 920000, runs: nil, author: "meta-llama"),
        AIModelRow(id: "replicate/flux-1-dev", name: "FLUX 1 Dev", provider: "Replicate", imageURL: nil, summary: "Image generation model", tags: ["image", "diffusion"], pipelineTag: "text-to-image", likes: nil, downloads: nil, runs: 12034, author: "black-forest-labs"),
        AIModelRow(id: "hf/mistral-7b-instruct", name: "Mistral 7B Instruct", provider: "Hugging Face", imageURL: nil, summary: "Instruction tuned LLM", tags: ["chat", "instruct"], pipelineTag: "text-generation", likes: 3200, downloads: 640000, runs: nil, author: "mistralai"),
    ]

    private let allModels: [AIModelRow]
    private(set) var loadModelsCalls: [LoadModelsCall] = []
    private(set) var loadDetailCalls: [LoadDetailCall] = []

    var loadModelsHandler: ((String?, Int, String?, AIModelCatalogSource, AIModelSortOption) async throws -> [AIModelRow])?
    var loadDetailHandler: ((String, AIModelCatalogSource) async throws -> AIModelDetail)?

    init(models: [AIModelRow] = MockAIModelsService.sampleRows) {
        self.allModels = models
    }

    func loadModels(query: String?, limit: Int, pipelineTag: String?, source: AIModelCatalogSource, sortOption: AIModelSortOption) async throws -> [AIModelRow] {
        loadModelsCalls.append(
            LoadModelsCall(query: query, limit: limit, pipelineTag: pipelineTag, source: source, sortOption: sortOption)
        )

        if let handler = loadModelsHandler {
            return try await handler(query, limit, pipelineTag, source, sortOption)
        }

        let trimmed = query?.trimmingCharacters(in: .whitespacesAndNewlines) ?? ""
        let bySource = allModels.filter {
            switch source {
            case .huggingFace: return $0.provider == "Hugging Face"
            case .replicate: return $0.provider == "Replicate"
            }
        }
        let byTask = applyPipelineFilter(bySource, pipelineTag: pipelineTag)

        let filtered: [AIModelRow]
        if trimmed.isEmpty {
            filtered = byTask
        } else {
            let normalized = trimmed.lowercased()
            filtered = byTask.filter { model in
                let haystack = [
                    model.id,
                    model.name,
                    model.provider,
                    model.summary,
                    model.tags.joined(separator: " "),
                ].joined(separator: " ").lowercased()
                return haystack.contains(normalized)
            }
        }

        let sorted: [AIModelRow]
        switch sortOption {
        case .relevance:
            sorted = filtered
        case .popularity:
            sorted = filtered.sorted { ($0.downloads ?? $0.runs ?? 0) > ($1.downloads ?? $1.runs ?? 0) }
        case .newest:
            sorted = filtered
        case .nameAscending:
            sorted = filtered.sorted { $0.name.localizedCaseInsensitiveCompare($1.name) == .orderedAscending }
        }

        return Array(sorted.prefix(max(limit, 1)))
    }

    func loadModelDetail(modelId: String, source: AIModelCatalogSource) async throws -> AIModelDetail {
        loadDetailCalls.append(LoadDetailCall(modelId: modelId, source: source))

        if let handler = loadDetailHandler {
            return try await handler(modelId, source)
        }

        let model = allModels.first(where: { $0.id == modelId })

        return AIModelDetail(
            id: model?.id ?? modelId,
            name: model?.name ?? "Model",
            provider: model?.provider ?? source.title,
            imageURL: model?.imageURL,
            subtitle: model?.summary,
            author: model?.author,
            libraryName: nil,
            revision: nil,
            pipelineTag: model?.pipelineTag,
            tags: model?.tags ?? [],
            likes: model?.likes,
            downloads: model?.downloads,
            runs: model?.runs,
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

    private func applyPipelineFilter(_ rows: [AIModelRow], pipelineTag: String?) -> [AIModelRow] {
        guard let pipelineTag, !pipelineTag.isEmpty else { return rows }
        return rows.filter { row in
            guard let rowPipelineTag = row.pipelineTag else { return false }
            return rowPipelineTag.caseInsensitiveCompare(pipelineTag) == .orderedSame
        }
    }
}
