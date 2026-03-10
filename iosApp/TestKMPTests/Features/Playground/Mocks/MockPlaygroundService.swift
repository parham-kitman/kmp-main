import Foundation
@testable import TestKMP

enum MockPlaygroundServiceError: LocalizedError {
    case forced(String)

    var errorDescription: String? {
        switch self {
        case .forced(let message):
            return message
        }
    }
}

final class MockPlaygroundService: PlaygroundServiceProtocol {
    private(set) var modelAvailabilityCallCount = 0
    private(set) var respondCallCount = 0
    private(set) var latestPrompt: String?

    var availability: PlaygroundModelAvailability
    var respondHandler: ((String) async throws -> String)?

    init(availability: PlaygroundModelAvailability = .available) {
        self.availability = availability
    }

    func modelAvailability() -> PlaygroundModelAvailability {
        modelAvailabilityCallCount += 1
        return availability
    }

    func respond(to prompt: String) async throws -> String {
        respondCallCount += 1
        latestPrompt = prompt

        if let respondHandler {
            return try await respondHandler(prompt)
        }

        return "mock-response"
    }
}
