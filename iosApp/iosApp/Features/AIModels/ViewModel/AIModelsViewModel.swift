import Foundation

@MainActor
final class AIModelsViewModel: ObservableObject {
    @Published var searchText: String = ""
    @Published private(set) var selectedPipelineTag: HFPipelineTag?
    @Published private(set) var selectedSortOption: AIModelSortOption = .relevance
    @Published private(set) var selectedSource: AIModelCatalogSource = .huggingFace
    @Published private(set) var models: [AIModelRow] = []
    @Published private(set) var isLoading: Bool = false
    @Published private(set) var errorMessage: String?
    @Published private(set) var isLoadingNextPage: Bool = false
    @Published private(set) var hasMorePages: Bool = true
    @Published private(set) var paginationError: String?

    private let service: AIModelsServiceProtocol
    private var searchTask: Task<Void, Never>?
    private let pageSize = 20
    private var currentLimit = 20
    private var activeQuery = ""
    private var activePipelineTag: String?
    private var activeSortOption: AIModelSortOption = .relevance
    private var activeSource: AIModelCatalogSource = .huggingFace

    init(service: AIModelsServiceProtocol) {
        self.service = service
    }

    func makeDetailViewModel(modelId: String, source: AIModelCatalogSource? = nil) -> AIModelDetailViewModel {
        AIModelDetailViewModel(
            modelId: modelId,
            source: source ?? selectedSource,
            service: service
        )
    }

    func onAppear() async {
        guard models.isEmpty else { return }
        await loadInitial()
    }

    func loadInitial() async {
        currentLimit = pageSize
        activeQuery = searchText.trimmingCharacters(in: .whitespacesAndNewlines)
        activePipelineTag = selectedSource == .huggingFace ? selectedPipelineTag?.rawValue : nil
        activeSortOption = selectedSortOption
        activeSource = selectedSource
        await loadModels(limit: currentLimit, query: activeQuery, reset: true)
    }

    func updateSearchText(_ text: String) {
        searchText = text
        searchTask?.cancel()
        searchTask = Task { [weak self] in
            try? await Task.sleep(nanoseconds: 350_000_000)
            guard !Task.isCancelled else { return }
            await self?.loadInitial()
        }
    }

    func search() async {
        searchTask?.cancel()
        await loadInitial()
    }

    func updatePipelineTag(_ tag: HFPipelineTag?) {
        selectedPipelineTag = tag
        searchTask?.cancel()
        Task { [weak self] in
            await self?.loadInitial()
        }
    }

    func updateSortOption(_ option: AIModelSortOption) {
        selectedSortOption = option
        searchTask?.cancel()
        Task { [weak self] in
            await self?.loadInitial()
        }
    }

    func applyFilters(pipelineTag: HFPipelineTag?, sortOption: AIModelSortOption) {
        let sourceAwareTag = selectedSource.filterablePipelineTags.contains(pipelineTag ?? .unknown) ? pipelineTag : nil
        let hasChanged = selectedPipelineTag != sourceAwareTag || selectedSortOption != sortOption
        selectedPipelineTag = sourceAwareTag
        selectedSortOption = sortOption
        guard hasChanged else { return }

        searchTask?.cancel()
        Task { [weak self] in
            await self?.loadInitial()
        }
    }

    func resetFilters() {
        applyFilters(pipelineTag: nil, sortOption: .relevance)
    }

    func updateSource(_ source: AIModelCatalogSource) {
        guard source != selectedSource else { return }
        selectedSource = source
        selectedPipelineTag = nil
        searchTask?.cancel()

        Task { [weak self] in
            await self?.loadInitial()
        }
    }

    func loadNextPageIfNeeded(currentItem: AIModelRow) {
        guard hasMorePages else { return }
        guard !isLoadingNextPage else { return }
        guard currentItem.id == models.last?.id else { return }

        isLoadingNextPage = true

        Task {
            await loadNextPage()
        }
    }

    func retryLoadNextPage() async {
        guard !isLoadingNextPage else { return }
        isLoadingNextPage = true
        await loadNextPage()
    }

    private func loadNextPage() async {
        guard hasMorePages else { return }

        paginationError = nil
        defer { isLoadingNextPage = false }

        let nextLimit = currentLimit + pageSize
        do {
            let nextModels = try await queryModels(limit: nextLimit, query: activeQuery)
            if nextModels.count <= models.count {
                hasMorePages = false
                return
            }

            currentLimit = nextLimit
            hasMorePages = nextModels.count >= currentLimit
            models = nextModels
        } catch {
            if isCancellation(error) { return }
            paginationError = error.localizedDescription
        }
    }

    private func loadModels(limit: Int, query: String, reset: Bool) async {
        isLoading = true
        if reset {
            errorMessage = nil
            paginationError = nil
            hasMorePages = true
        }
        defer { isLoading = false }

        do {
            let loadedModels = try await queryModels(limit: limit, query: query)
            models = loadedModels
            hasMorePages = loadedModels.count >= limit
        } catch {
            if isCancellation(error) { return }
            errorMessage = error.localizedDescription
            if reset {
                models = []
            }
        }
    }

    private func queryModels(limit: Int, query: String) async throws -> [AIModelRow] {
        return try await service.loadModels(
            query: query.isEmpty ? nil : query,
            limit: limit,
            pipelineTag: activePipelineTag,
            source: activeSource,
            sortOption: activeSortOption
        )
    }

    private func isCancellation(_ error: Error) -> Bool {
        if error is CancellationError { return true }
        let description = error.localizedDescription.lowercased()
        return description.contains("cancel")
    }

}

