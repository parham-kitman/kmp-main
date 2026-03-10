import Foundation
import Testing
@testable import TestKMP

@Suite("AIModelsViewModel")
@MainActor
struct AIModelsViewModelTests {

    @Test("loadInitial success populates models and keeps error nil")
    func loadInitialSuccess() async {
        let service = MockAIModelsService()
        let sut = AIModelsViewModel(service: service)

        await sut.loadInitial()

        #expect(sut.models.isEmpty == false)
        #expect(sut.errorMessage == nil)
        #expect(sut.isLoading == false)
        #expect(service.loadModelsCalls.count == 1)
        let firstCall = try! #require(service.loadModelsCalls.first)
        #expect(firstCall.query == nil)
    }

    @Test("loadInitial failure clears models and exposes error")
    func loadInitialFailure() async {
        let service = MockAIModelsService()
        service.loadModelsHandler = { _, _, _, _, _ in
            throw MockAIModelsServiceError.forced("forced-load-error")
        }
        let sut = AIModelsViewModel(service: service)

        await sut.loadInitial()

        #expect(sut.models.isEmpty)
        #expect(sut.errorMessage == "forced-load-error")
        #expect(sut.isLoading == false)
    }

    @Test("loadInitial cancellation does not surface user-facing error")
    func loadInitialCancellation() async {
        let service = MockAIModelsService()
        service.loadModelsHandler = { _, _, _, _, _ in
            throw CancellationError()
        }
        let sut = AIModelsViewModel(service: service)

        await sut.loadInitial()

        #expect(sut.errorMessage == nil)
        #expect(sut.models.isEmpty)
        #expect(sut.isLoading == false)
    }

    @Test("loadNextPageIfNeeded expands list and keeps pagination healthy")
    func loadNextPage() async {
        let rows = makeRows(count: 25, source: .huggingFace)
        let service = MockAIModelsService(models: rows)
        let sut = AIModelsViewModel(service: service)

        await sut.loadInitial()
        #expect(sut.models.count == 20)
        #expect(sut.hasMorePages == true)

        let trigger = try! #require(sut.models.last)
        sut.loadNextPageIfNeeded(currentItem: trigger)
        await waitFor { service.loadModelsCalls.count >= 2 }

        #expect(sut.models.count == 25)
        #expect(sut.paginationError == nil)
        #expect(sut.isLoadingNextPage == false)
    }

    @Test("loadNextPageIfNeeded does nothing when item is not the last row")
    func loadNextPageGuard_nonLastItem() async {
        let rows = makeRows(count: 25, source: .huggingFace)
        let service = MockAIModelsService(models: rows)
        let sut = AIModelsViewModel(service: service)

        await sut.loadInitial()
        #expect(service.loadModelsCalls.count == 1)

        let first = try! #require(sut.models.first)
        sut.loadNextPageIfNeeded(currentItem: first)
        try? await Task.sleep(nanoseconds: 150_000_000)

        #expect(service.loadModelsCalls.count == 1)
        #expect(sut.models.count == 20)
    }

    @Test("loadNextPageIfNeeded does nothing when hasMorePages is false")
    func loadNextPageGuard_noMorePages() async {
        let rows = makeRows(count: 10, source: .huggingFace)
        let service = MockAIModelsService(models: rows)
        let sut = AIModelsViewModel(service: service)

        await sut.loadInitial()
        #expect(sut.hasMorePages == false)
        #expect(service.loadModelsCalls.count == 1)

        let trigger = try! #require(sut.models.last)
        sut.loadNextPageIfNeeded(currentItem: trigger)
        try? await Task.sleep(nanoseconds: 150_000_000)

        #expect(service.loadModelsCalls.count == 1)
        #expect(sut.isLoadingNextPage == false)
    }

    @Test("loadNextPageIfNeeded handles failure then retry succeeds")
    func loadNextPageFailureThenRetry() async {
        let rows = makeRows(count: 25, source: .huggingFace)
        let service = MockAIModelsService(models: rows)
        var shouldFailNextPage = true
        service.loadModelsHandler = { _, limit, _, _, _ in
            if limit > 20 && shouldFailNextPage {
                shouldFailNextPage = false
                throw MockAIModelsServiceError.forced("next-page-failed")
            }
            return Array(rows.prefix(max(limit, 1)))
        }
        let sut = AIModelsViewModel(service: service)

        await sut.loadInitial()
        let trigger = try! #require(sut.models.last)
        sut.loadNextPageIfNeeded(currentItem: trigger)
        await waitFor { sut.isLoadingNextPage == false }

        #expect(sut.paginationError == "next-page-failed")
        #expect(sut.models.count == 20)

        await sut.retryLoadNextPage()

        #expect(sut.paginationError == nil)
        #expect(sut.models.count == 25)
        #expect(sut.isLoadingNextPage == false)
    }

    @Test("updateSource triggers reload and resets selectedPipelineTag")
    func updateSourceReloads() async {
        let service = MockAIModelsService()
        let sut = AIModelsViewModel(service: service)

        await sut.loadInitial()
        #expect(service.loadModelsCalls.count == 1)

        sut.updateSource(.replicate)
        await waitFor { service.loadModelsCalls.count >= 2 }

        #expect(sut.selectedSource == .replicate)
        #expect(sut.selectedPipelineTag == nil)
        let latest = try! #require(service.loadModelsCalls.last)
        #expect(latest.source == .replicate)
    }

    @Test("updateSearchText debounces and triggers a single search")
    func updateSearchTextDebounce() async {
        let service = MockAIModelsService()
        let sut = AIModelsViewModel(service: service)

        sut.updateSearchText("ll")
        sut.updateSearchText("llama")

        await waitFor(timeoutNanoseconds: 1_500_000_000) { service.loadModelsCalls.count == 1 }
        let firstCall = try! #require(service.loadModelsCalls.first)
        #expect(firstCall.query == "llama")
    }

    @Test("ranking metadata is preserved from service to view model models")
    func rankingMetadataIsExposed() async {
        let ranked = AIModelRow(
            id: "hf/ranked",
            name: "Ranked",
            provider: "Hugging Face",
            imageURL: nil,
            summary: "Ranked model",
            tags: ["chat"],
            pipelineTag: "text-generation",
            likes: 10,
            downloads: 10,
            runs: nil,
            author: "author",
            rankingScore: 0.99,
            rankingReasons: ["strong query match", "high popularity"]
        )
        let service = MockAIModelsService(models: [ranked])
        let sut = AIModelsViewModel(service: service)

        await sut.loadInitial()

        let first = try! #require(sut.models.first)
        #expect(first.rankingScore == 0.99)
        #expect(first.rankingReasons == ["strong query match", "high popularity"])
    }
}

private func makeRows(count: Int, source: AIModelCatalogSource) -> [AIModelRow] {
    let provider = source == .huggingFace ? "Hugging Face" : "Replicate"
    let pipelineTag = source == .huggingFace ? "text-generation" : "text-to-image"
    return (0..<count).map { index in
        AIModelRow(
            id: "\(source.rawValue)-\(index)",
            name: "Model \(index)",
            provider: provider,
            imageURL: nil,
            summary: "Summary \(index)",
            tags: [pipelineTag],
            pipelineTag: pipelineTag,
            likes: nil,
            downloads: nil,
            runs: nil,
            author: nil
        )
    }
}

@MainActor
private func waitFor(
    timeoutNanoseconds: UInt64 = 1_000_000_000,
    condition: @escaping @MainActor () -> Bool
) async {
    let start = DispatchTime.now().uptimeNanoseconds
    while !condition() {
        if DispatchTime.now().uptimeNanoseconds - start > timeoutNanoseconds {
            break
        }
        await Task.yield()
        try? await Task.sleep(nanoseconds: 20_000_000)
    }
}
