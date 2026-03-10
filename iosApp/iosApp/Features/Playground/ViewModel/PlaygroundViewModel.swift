import Foundation

@MainActor
final class PlaygroundViewModel: ObservableObject {
    @Published var inputText: String = ""
    @Published private(set) var messages: [PlaygroundChatMessage] = []
    @Published private(set) var isSending = false
    @Published private(set) var errorMessage: String?
    @Published private(set) var availability: PlaygroundModelAvailability = .unavailable(reason: "Checking model availability...")
    @Published private(set) var selectedWorkflow: PlaygroundWorkflow = .text
    @Published private(set) var selectedModel: PlaygroundModelOption = .appleFoundation
    @Published var placeholderNotice: String?

    private let service: PlaygroundServiceProtocol

    init(service: PlaygroundServiceProtocol) {
        self.service = service
        self.availability = service.modelAvailability()
        self.messages = [makeHelperSystemMessage()]
    }

    var canSend: Bool {
        if isSending { return false }
        if inputText.trimmingCharacters(in: .whitespacesAndNewlines).isEmpty { return false }
        if case .available = availability {
            return true
        }
        return false
    }

    func refreshAvailability() {
        availability = service.modelAvailability()
    }

    var workflowTitle: String {
        selectedWorkflow.title
    }

    func selectWorkflow(_ workflow: PlaygroundWorkflow) {
        guard workflow.isAvailable else {
            placeholderNotice = "\(workflow.title) is coming soon."
            return
        }

        selectedWorkflow = workflow
        refreshHelperMessageIfNeeded()
    }

    func selectModel(_ model: PlaygroundModelOption) {
        selectedModel = model
        refreshHelperMessageIfNeeded()
    }

    func showPlaceholderNotice(_ message: String) {
        placeholderNotice = message
    }

    func clearPlaceholderNotice() {
        placeholderNotice = nil
    }

    func startNewChat() {
        guard !isSending else { return }
        inputText = ""
        messages = [makeHelperSystemMessage()]
    }

    func send() async {
        let prompt = inputText.trimmingCharacters(in: .whitespacesAndNewlines)
        guard !prompt.isEmpty else { return }
        guard !isSending else { return }
        guard canSend else { return }

        inputText = ""
        errorMessage = nil
        isSending = true

        if messages.count == 1, let first = messages.first, isHelperMessage(first) {
            messages.removeAll(keepingCapacity: true)
        }

        messages.append(PlaygroundChatMessage(role: .user, text: prompt))

        do {
            let response = try await service.respond(to: prompt)
            messages.append(PlaygroundChatMessage(role: .assistant, text: response))
        } catch {
            if isCancellation(error) {
                isSending = false
                return
            }
            let text = error.localizedDescription
            errorMessage = text
            messages.append(PlaygroundChatMessage(role: .system, text: "Error: \(text)"))
        }

        isSending = false
    }

    private func isHelperMessage(_ message: PlaygroundChatMessage) -> Bool {
        guard message.role == .system else { return false }
        return message.text.hasPrefix("Helper:") || message.text.hasPrefix("Helper\n") || message.text.contains("## Helper")
    }

    private func makeHelperSystemMessage() -> PlaygroundChatMessage {
        let text = """
        Helper

        You can try different models and workflows here.
        \(selectedWorkflow.helperSummary)
        Current selected model: \(selectedModel.rawValue)
        Change model from the Model button in the top-left.
        """

        return PlaygroundChatMessage(role: .system, text: text)
    }

    private func refreshHelperMessageIfNeeded() {
        guard messages.count == 1, let firstMessage = messages.first, firstMessage.role == .system else {
            return
        }

        messages = [makeHelperSystemMessage()]
    }

    private func isCancellation(_ error: Error) -> Bool {
        if error is CancellationError { return true }
        return error.localizedDescription.lowercased().contains("cancel")
    }
}
