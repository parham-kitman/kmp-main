import Foundation
import Testing
@testable import TestKMP

@Suite("PlaygroundViewModel")
@MainActor
struct PlaygroundViewModelTests {

    @Test("selectWorkflow unavailable shows placeholder and keeps selection")
    func selectWorkflowUnavailable() {
        let service = MockPlaygroundService(availability: .available)
        let sut = PlaygroundViewModel(service: service)

        sut.selectWorkflow(.image)

        #expect(sut.selectedWorkflow == .text)
        #expect(sut.placeholderNotice == "Image Workflow is coming soon.")
    }

    @Test("selectModel updates selection and helper message")
    func selectModelUpdatesHelperMessage() {
        let service = MockPlaygroundService(availability: .available)
        let sut = PlaygroundViewModel(service: service)

        sut.selectModel(.appleFoundation)

        #expect(sut.selectedModel == .appleFoundation)
        #expect(sut.messages.count == 1)
        let helper = sut.messages.first
        #expect(helper?.role == .system)
        #expect(helper?.text.contains("Current selected model") == true)
    }

    @Test("startNewChat resets to helper message")
    func startNewChatResetsState() async {
        let service = MockPlaygroundService(availability: .available)
        let sut = PlaygroundViewModel(service: service)
        sut.inputText = "hello"

        await sut.send()
        #expect(sut.messages.count >= 2)

        sut.startNewChat()

        #expect(sut.inputText.isEmpty)
        #expect(sut.messages.count == 1)
        #expect(sut.messages.first?.role == .system)
    }

    @Test("first send replaces helper message with conversation")
    func firstSendReplacesHelperMessage() async {
        let service = MockPlaygroundService(availability: .available)
        let sut = PlaygroundViewModel(service: service)
        #expect(sut.messages.count == 1)
        #expect(sut.messages.first?.role == .system)

        sut.inputText = "hi"
        await sut.send()

        #expect(sut.messages.count == 2)
        #expect(sut.messages.first?.role == .user)
        #expect(sut.messages.last?.role == .assistant)
    }

    @Test("send success appends assistant response and clears error")
    func sendSuccess() async {
        let service = MockPlaygroundService(availability: .available)
        let sut = PlaygroundViewModel(service: service)
        sut.inputText = "Hello model"

        await sut.send()

        #expect(service.respondCallCount == 1)
        #expect(service.latestPrompt == "Hello model")
        #expect(sut.errorMessage == nil)
        #expect(sut.isSending == false)
        #expect(sut.messages.contains(where: { $0.role == .assistant && $0.text == "mock-response" }))
    }

    @Test("send failure appends error message and sets error")
    func sendFailure() async {
        let service = MockPlaygroundService(availability: .available)
        service.respondHandler = { _ in
            throw MockPlaygroundServiceError.forced("playground-send-failed")
        }
        let sut = PlaygroundViewModel(service: service)
        sut.inputText = "Hello model"

        await sut.send()

        #expect(service.respondCallCount == 1)
        #expect(sut.errorMessage == "playground-send-failed")
        #expect(sut.isSending == false)
        #expect(sut.messages.contains(where: { $0.role == .system && $0.text.contains("playground-send-failed") }))
    }

    @Test("send cancellation does not set user-facing error")
    func sendCancellation() async {
        let service = MockPlaygroundService(availability: .available)
        service.respondHandler = { _ in
            throw CancellationError()
        }
        let sut = PlaygroundViewModel(service: service)
        sut.inputText = "Hello model"

        await sut.send()

        #expect(service.respondCallCount == 1)
        #expect(sut.errorMessage == nil)
        #expect(sut.isSending == false)
        #expect(sut.messages.contains(where: { $0.role == .assistant }) == false)
    }

    @Test("send does nothing when model unavailable")
    func sendUnavailableModel() async {
        let service = MockPlaygroundService(availability: .unavailable(reason: "Unavailable"))
        let sut = PlaygroundViewModel(service: service)
        sut.inputText = "Hello model"

        await sut.send()

        #expect(service.respondCallCount == 0)
        #expect(sut.isSending == false)
        #expect(sut.messages.contains(where: { $0.role == .assistant }) == false)
    }
}
