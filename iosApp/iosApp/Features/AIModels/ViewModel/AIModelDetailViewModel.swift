//
//  AIModelDetailViewModel.swift
//  iosApp
//
//  Created by Parham on 21/02/2026.
//


import Foundation

@MainActor
final class AIModelDetailViewModel: ObservableObject {
    @Published private(set) var detail: AIModelDetail?
    @Published private(set) var isLoading = false
    @Published private(set) var errorMessage: String?
    private var hasRequestedInitialLoad = false

    private let modelId: String
    private let source: AIModelCatalogSource
    private let service: AIModelsServiceProtocol

    init(
        modelId: String,
        source: AIModelCatalogSource,
        service: AIModelsServiceProtocol
    ) {
        self.modelId = modelId
        self.source = source
        self.service = service
    }

    func loadModelDetailIfNeeded() async {
        guard !hasRequestedInitialLoad else { return }
        hasRequestedInitialLoad = true
        await loadModelDetail()
    }

    func loadModelDetail() async {
        guard !isLoading else { return }

        isLoading = true
        errorMessage = nil
        defer { isLoading = false }

        do {
            detail = try await service.loadModelDetail(modelId: modelId, source: source)
        } catch {
            if isCancellation(error) { return }
            errorMessage = error.localizedDescription
        }
    }

    private func isCancellation(_ error: Error) -> Bool {
        if error is CancellationError { return true }
        return error.localizedDescription.lowercased().contains("cancel")
    }
}
