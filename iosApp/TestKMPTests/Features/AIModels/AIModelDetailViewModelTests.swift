import Testing
@testable import TestKMP

@Suite("AIModelDetailViewModel")
@MainActor
struct AIModelDetailViewModelTests {

    @Test("loadModelDetail success populates detail")
    func loadDetailSuccess() async {
        let service = MockAIModelsService()
        let sut = AIModelDetailViewModel(
            modelId: "hf/meta-llama-3-8b",
            source: .huggingFace,
            service: service
        )

        await sut.loadModelDetail()

        #expect(sut.detail?.id == "hf/meta-llama-3-8b")
        #expect(sut.errorMessage == nil)
        #expect(sut.isLoading == false)
        #expect(service.loadDetailCalls.count == 1)
    }

    @Test("loadModelDetail failure exposes error")
    func loadDetailFailure() async {
        let service = MockAIModelsService()
        service.loadDetailHandler = { _, _ in
            throw MockAIModelsServiceError.forced("forced-detail-error")
        }
        let sut = AIModelDetailViewModel(
            modelId: "hf/meta-llama-3-8b",
            source: .huggingFace,
            service: service
        )

        await sut.loadModelDetail()

        #expect(sut.detail == nil)
        #expect(sut.errorMessage == "forced-detail-error")
        #expect(sut.isLoading == false)
    }

    @Test("loadModelDetailIfNeeded calls service only once")
    func loadIfNeededOnlyOnce() async {
        let service = MockAIModelsService()
        let sut = AIModelDetailViewModel(
            modelId: "hf/meta-llama-3-8b",
            source: .huggingFace,
            service: service
        )

        await sut.loadModelDetailIfNeeded()
        await sut.loadModelDetailIfNeeded()

        #expect(service.loadDetailCalls.count == 1)
    }

    @Test("loadModelDetail cancellation does not expose user-facing error")
    func loadDetailCancellation() async {
        let service = MockAIModelsService()
        service.loadDetailHandler = { _, _ in
            throw CancellationError()
        }
        let sut = AIModelDetailViewModel(
            modelId: "hf/meta-llama-3-8b",
            source: .huggingFace,
            service: service
        )

        await sut.loadModelDetail()

        #expect(sut.detail == nil)
        #expect(sut.errorMessage == nil)
        #expect(sut.isLoading == false)
    }
}
