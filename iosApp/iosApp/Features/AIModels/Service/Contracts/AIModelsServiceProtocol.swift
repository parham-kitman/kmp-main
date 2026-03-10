import Foundation

protocol AIModelsServiceProtocol {
    func loadModels(query: String?, limit: Int, pipelineTag: String?, source: AIModelCatalogSource, sortOption: AIModelSortOption) async throws -> [AIModelRow]
    func loadModelDetail(modelId: String, source: AIModelCatalogSource) async throws -> AIModelDetail
}
