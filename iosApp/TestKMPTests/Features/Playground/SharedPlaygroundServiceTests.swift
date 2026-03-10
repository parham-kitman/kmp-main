import Foundation
import Shared
import Testing
@testable import TestKMP

@Suite("SharedPlaygroundService")
struct SharedPlaygroundServiceTests {

    @Test("model availability maps available status")
    func modelAvailabilityAvailable() {
        let useCase = MockPlaygroundChatUseCase(
            availability: ModelAvailability(
                status: .available,
                runtime: .onDevice,
                capability: nil,
                reason: nil
            )
        )
        let sut = SharedPlaygroundService(useCase: useCase)

        let availability = sut.modelAvailability()

        #expect(availability == .available)
        #expect(useCase.modelAvailabilityCallCount == 1)
    }

    @Test("model availability maps unavailable with shared reason")
    func modelAvailabilityUnavailableWithReason() {
        let useCase = MockPlaygroundChatUseCase(
            availability: ModelAvailability(
                status: .unavailable,
                runtime: .onDevice,
                capability: nil,
                reason: "No local model"
            )
        )
        let sut = SharedPlaygroundService(useCase: useCase)

        let availability = sut.modelAvailability()

        #expect(availability == .unavailable(reason: "No local model"))
    }

    @Test("model availability uses fallback reason when shared reason is nil")
    func modelAvailabilityUnavailableFallbackReason() {
        let useCase = MockPlaygroundChatUseCase(
            availability: ModelAvailability(
                status: .unavailable,
                runtime: .unknown,
                capability: nil,
                reason: nil
            )
        )
        let sut = SharedPlaygroundService(useCase: useCase)

        let availability = sut.modelAvailability()

        #expect(availability == .unavailable(reason: "Model is unavailable"))
    }

    @Test("respond forwards prompt through shared use case request")
    func respondSuccess() async throws {
        let useCase = MockPlaygroundChatUseCase(
            availability: ModelAvailability(
                status: .available,
                runtime: .onDevice,
                capability: nil,
                reason: nil
            )
        )
        useCase.sendRequestResult = .success(
            PlaygroundInferenceResponse(
                text: "shared-response",
                modelId: "test-model",
                finishReason: .stop
            )
        )

        let sut = SharedPlaygroundService(useCase: useCase)
        let text = try await sut.respond(to: "hello shared")

        #expect(text == "shared-response")
        #expect(useCase.sendRequestCallCount == 1)
        #expect(useCase.latestRequest?.prompt == "hello shared")
    }

    @Test("respond throws when shared model is unavailable")
    func respondFailureWhenUnavailable() async {
        let useCase = MockPlaygroundChatUseCase(
            availability: ModelAvailability(
                status: .unavailable,
                runtime: .onDevice,
                capability: nil,
                reason: "No local model"
            )
        )

        let sut = SharedPlaygroundService(useCase: useCase)

        do {
            _ = try await sut.respond(to: "hello shared")
            #expect(Bool(false), "Expected respond(to:) to throw")
        } catch {
            #expect(useCase.sendRequestCallCount == 0)
        }
    }
}

private final class MockPlaygroundChatUseCase: NSObject, PlaygroundChatUseCase {
    private let availability: ModelAvailability

    private(set) var modelAvailabilityCallCount = 0
    private(set) var sendRequestCallCount = 0
    private(set) var latestRequest: PlaygroundInferenceRequest?

    var sendRequestResult: Result<PlaygroundInferenceResponse, Error> = .success(
        PlaygroundInferenceResponse(text: "ok", modelId: nil, finishReason: .other)
    )

    init(availability: ModelAvailability) {
        self.availability = availability
        super.init()
    }

    func modelAvailability() -> ModelAvailability {
        modelAvailabilityCallCount += 1
        return availability
    }

    func __send(request: PlaygroundInferenceRequest, completionHandler: @escaping @Sendable (PlaygroundInferenceResponse?, (any Error)?) -> Void) {
        sendRequestCallCount += 1
        latestRequest = request

        switch sendRequestResult {
        case .success(let response):
            completionHandler(response, nil)
        case .failure(let error):
            completionHandler(nil, error)
        }
    }

    @nonobjc
    func __send(request: PlaygroundInferenceRequest) async throws -> PlaygroundInferenceResponse {
        sendRequestCallCount += 1
        latestRequest = request

        switch sendRequestResult {
        case .success(let response):
            return response
        case .failure(let error):
            throw error
        }
    }

    func __send(prompt: String, completionHandler: @escaping @Sendable (String?, (any Error)?) -> Void) {
        completionHandler("unused", nil)
    }

    @nonobjc
    func __send(prompt: String) async throws -> String {
        "unused"
    }
}