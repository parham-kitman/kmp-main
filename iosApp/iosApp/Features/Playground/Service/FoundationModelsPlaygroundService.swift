import Foundation

#if canImport(FoundationModels)
import FoundationModels
#endif

final class FoundationModelsPlaygroundService: PlaygroundServiceProtocol {
    func modelAvailability() -> PlaygroundModelAvailability {
#if canImport(FoundationModels)
        if #available(iOS 26.0, *) {
            let model = SystemLanguageModel.default
            if case .available = model.availability {
                return .available
            }

            return .unavailable(reason: "Apple Intelligence on-device model is unavailable: \(String(describing: model.availability)).")
        }

        return .unavailable(reason: "Foundation Models requires iOS 26.0 or newer.")
#else
        return .unavailable(reason: "Foundation Models framework is unavailable in this build/runtime.")
#endif
    }

    func respond(to prompt: String) async throws -> String {
#if canImport(FoundationModels)
        guard #available(iOS 26.0, *) else {
            throw PlaygroundServiceError.modelUnavailable(reason: "Foundation Models requires iOS 26.0 or newer.")
        }

        let model = SystemLanguageModel.default
        guard case .available = model.availability else {
            throw PlaygroundServiceError.modelUnavailable(reason: "Apple Intelligence on-device model is unavailable.")
        }

        let session = LanguageModelSession(instructions: "You are a concise, helpful on-device assistant in the app playground.")

        let response = try await session.respond(to: prompt)
        let text = response.content.trimmingCharacters(in: .whitespacesAndNewlines)
        guard !text.isEmpty else {
            throw PlaygroundServiceError.emptyResponse
        }

        return text
#else
        throw PlaygroundServiceError.modelUnavailable(reason: "Foundation Models framework is unavailable in this build/runtime.")
#endif
    }
}
