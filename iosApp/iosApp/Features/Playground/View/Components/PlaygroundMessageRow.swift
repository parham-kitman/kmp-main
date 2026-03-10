import SwiftUI

struct PlaygroundMessageRow: View {
    let message: PlaygroundChatMessage
    let workflow: PlaygroundWorkflow
    let onCopyAssistantText: (String) -> Void
    let onTapReadAloud: (String) -> Void

    var body: some View {
        VStack(alignment: .leading, spacing: DesignSystem.Spacing.xs) {
            HStack {
                if message.role == .assistant || message.role == .system {
                    PlaygroundMessageBubble(message: message, workflow: workflow)
                    Spacer(minLength: DesignSystem.Spacing.lg)
                } else {
                    Spacer(minLength: DesignSystem.Spacing.lg)
                    PlaygroundMessageBubble(message: message, workflow: workflow)
                }
            }

            if message.role == .assistant {
                PlaygroundAssistantMessageActions(
                    messageText: message.text,
                    onCopy: onCopyAssistantText,
                    onReadAloud: onTapReadAloud
                )
            }
        }
    }
}
