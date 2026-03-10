import SwiftUI

struct PlaygroundAssistantMessageActions: View {
    let messageText: String
    let onCopy: (String) -> Void
    let onReadAloud: (String) -> Void

    var body: some View {
        HStack(spacing: DesignSystem.Spacing.md) {
            Button {
                onCopy(messageText)
            } label: {
                Image(systemName: "doc.on.doc")
                    .font(.body)
            }

            Button {
                onReadAloud(messageText)
            } label: {
                Image(systemName: "speaker.wave.2")
                    .font(.body)
            }
        }
        .foregroundStyle(.secondary)
        .padding(.horizontal, DesignSystem.Spacing.sm)
    }
}
