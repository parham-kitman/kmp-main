import SwiftUI

struct PlaygroundMessageBubble: View {
    let message: PlaygroundChatMessage
    let workflow: PlaygroundWorkflow

    private var align: HorizontalAlignment {
        message.role == .user ? .trailing : .leading
    }

    var body: some View {
        VStack(alignment: align, spacing: DesignSystem.Spacing.xs) {
            HStack(spacing: DesignSystem.Spacing.xs) {
                if isHelperMessage {
                    Image(systemName: workflow.systemImageName)
                        .font(.caption)
                        .foregroundStyle(.secondary)
                }

                Text(roleLabel)
                    .font(.caption)
                    .foregroundStyle(.secondary)
            }

            PlaygroundMarkdownText(text: message.text, renderAsMarkdown: !isHelperMessage)
        }
        .padding(DesignSystem.Spacing.md)
        .background(backgroundColor)
        .overlay(
            RoundedRectangle(cornerRadius: DesignSystem.CornerRadius.card)
                .stroke(DesignSystem.Colors.borderSubtle, lineWidth: 1)
        )
        .clipShape(.rect(cornerRadius: DesignSystem.CornerRadius.card))
    }

    private var isHelperMessage: Bool {
        guard message.role == .system else { return false }
        return message.text.hasPrefix("Helper:") || message.text.hasPrefix("Helper\n") || message.text.contains("## Helper")
    }

    private var roleLabel: String {
        if isHelperMessage { return "Helper" }

        switch message.role {
        case .user: return "You"
        case .assistant: return "Assistant"
        case .system: return "System"
        }
    }

    private var backgroundColor: Color {
        switch message.role {
        case .user:
            return DesignSystem.Colors.surfaceSecondary
        case .assistant:
            return DesignSystem.Colors.surface
        case .system:
            return DesignSystem.Colors.surfaceSecondary
        }
    }
}
