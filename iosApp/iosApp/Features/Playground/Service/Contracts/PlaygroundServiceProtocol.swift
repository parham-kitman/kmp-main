import Foundation

enum PlaygroundModelAvailability: Equatable {
    case available
    case unavailable(reason: String)
}

enum PlaygroundServiceError: LocalizedError {
    case modelUnavailable(reason: String)
    case requestInProgress
    case emptyResponse

    var errorDescription: String? {
        switch self {
        case .modelUnavailable(let reason):
            return reason
        case .requestInProgress:
            return "A request is already in progress."
        case .emptyResponse:
            return "The model returned an empty response."
        }
    }
}

protocol PlaygroundServiceProtocol {
    func modelAvailability() -> PlaygroundModelAvailability
    func respond(to prompt: String) async throws -> String
}
