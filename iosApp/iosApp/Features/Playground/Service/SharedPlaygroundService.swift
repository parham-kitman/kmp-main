import Foundation
import Shared

final class SharedPlaygroundService: PlaygroundServiceProtocol {
    private let useCase: PlaygroundChatUseCase
    private let nativeService: FoundationModelsPlaygroundService

    init(
        useCase: PlaygroundChatUseCase = PlaygroundChatUseCaseKt.createPlaygroundChatUseCase(),
        nativeService: FoundationModelsPlaygroundService = FoundationModelsPlaygroundService()
    ) {
        self.useCase = useCase
        self.nativeService = nativeService

        PlaygroundLocalInferenceAdapterRegistry.shared.register(
            adapter: IOSFoundationModelsSharedAdapter(service: nativeService)
        )
    }

    func modelAvailability() -> PlaygroundModelAvailability {
        let availability = useCase.modelAvailability()
        switch availability.status {
        case .available:
            return .available
        default:
            return .unavailable(reason: availability.reason ?? "Model is unavailable")
        }
    }

    func respond(to prompt: String) async throws -> String {
        let availability = useCase.modelAvailability()
        guard availability.status == .available else {
            throw PlaygroundServiceError.modelUnavailable(
                reason: availability.reason ?? "Model is unavailable"
            )
        }

        let request = PlaygroundInferenceRequest(
            prompt: prompt,
            systemPrompt: nil,
            temperature: nil,
            maxOutputTokens: nil
        )

        let response = try await useCase.send(request: request)
        return response.text
    }
}

private final class IOSFoundationModelsSharedAdapter: NSObject, PlaygroundLocalInferenceAdapter {
    private let service: FoundationModelsPlaygroundService

    init(service: FoundationModelsPlaygroundService) {
        self.service = service
        super.init()
    }

    @objc
    func modelAvailability() -> ModelAvailability {
        switch service.modelAvailability() {
        case .available:
            return ModelAvailability(
                status: .available,
                runtime: .onDevice,
                capability: ModelCapability(
                    modelId: "apple-foundation-model",
                    supportsStreaming: false,
                    maxContextTokens: nil,
                    maxOutputTokens: nil
                ),
                reason: nil
            )
        case .unavailable(let reason):
            return ModelAvailability(
                status: .unavailable,
                runtime: .onDevice,
                capability: nil,
                reason: reason
            )
        }
    }

    func __respond(request: PlaygroundInferenceRequest, completionHandler: @escaping @Sendable (PlaygroundInferenceResponse?, (any Error)?) -> Void) {
        Task {
            do {
                let text = try await service.respond(to: request.prompt)
                completionHandler(
                    PlaygroundInferenceResponse(
                        text: text,
                        modelId: "apple-foundation-model",
                        finishReason: .other
                    ),
                    nil
                )
            } catch {
                completionHandler(
                    PlaygroundInferenceResponse(
                        text: "Error: \(error.localizedDescription)",
                        modelId: "apple-foundation-model",
                        finishReason: .other
                    ),
                    nil
                )
            }
        }
    }

    @nonobjc
    func __respond(request: PlaygroundInferenceRequest) async throws -> PlaygroundInferenceResponse {
        do {
            let text = try await service.respond(to: request.prompt)
            return PlaygroundInferenceResponse(
                text: text,
                modelId: "apple-foundation-model",
                finishReason: .other
            )
        } catch {
            return PlaygroundInferenceResponse(
                text: "Error: \(error.localizedDescription)",
                modelId: "apple-foundation-model",
                finishReason: .other
            )
        }
    }
}
