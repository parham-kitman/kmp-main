import SwiftUI

struct PlaygroundMessagesList: View {
    let messages: [PlaygroundChatMessage]
    let isSending: Bool
    let workflow: PlaygroundWorkflow
    let onCopyAssistantText: (String) -> Void
    let onTapReadAloud: (String) -> Void

    var body: some View {
        ScrollViewReader { proxy in
            ScrollView {
                LazyVStack(alignment: .leading, spacing: DesignSystem.Spacing.sm) {
                    ForEach(messages) { message in
                        PlaygroundMessageRow(
                            message: message,
                            workflow: workflow,
                            onCopyAssistantText: onCopyAssistantText,
                            onTapReadAloud: onTapReadAloud
                        )
                        .id(message.id)
                    }

                    if isSending {
                        HStack {
                            PlaygroundMessageBubble(
                                message: PlaygroundChatMessage(role: .assistant, text: "Thinking..."),
                                workflow: workflow
                            )
                            Spacer(minLength: DesignSystem.Spacing.lg)
                        }
                        .id("typing-indicator")
                    }
                }
                .padding(.horizontal, DesignSystem.Spacing.lg)
                .padding(.vertical, DesignSystem.Spacing.md)
            }
            .background(DesignSystem.Colors.surface)
            .onChange(of: messages.count) {
                let lastID: AnyHashable = isSending
                    ? "typing-indicator"
                    : (messages.last?.id.uuidString ?? "typing-indicator")
                withAnimation {
                    proxy.scrollTo(lastID, anchor: .bottom)
                }
            }
        }
    }
}
