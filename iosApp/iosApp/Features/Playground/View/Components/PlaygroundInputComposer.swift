import SwiftUI
import UIKit

struct PlaygroundInputComposer: View {
    @Binding var inputText: String
    let isSending: Bool
    let canSend: Bool
    let onTapAdd: () -> Void
    let onTapMic: () -> Void
    let onSend: () -> Void

    @State private var measuredInputHeight: CGFloat = 24

    private var dynamicInputHeight: CGFloat {
        let verticalPadding = DesignSystem.Spacing.xs * 2
        return min(max(measuredInputHeight + verticalPadding, 44), 140)
    }

    var body: some View {
        HStack(alignment: .center, spacing: DesignSystem.Spacing.sm) {
            Button(action: onTapAdd) {
                Image(systemName: "plus")
                    .font(.title3)
                    .frame(width: DesignSystem.Layout.minimumTapTarget, height: DesignSystem.Layout.minimumTapTarget)
                    .background(DesignSystem.Colors.surface)
                    .foregroundStyle(.secondary)
                    .clipShape(.circle)
            }

            ZStack(alignment: .topLeading) {
                if inputText.trimmingCharacters(in: .whitespacesAndNewlines).isEmpty {
                    Text("Ask something...")
                        .font(.body)
                        .foregroundStyle(.secondary)
                        .padding(.horizontal, DesignSystem.Spacing.md)
                        .padding(.vertical, DesignSystem.Spacing.sm)
                }

                PlaygroundAutoSizingInput(
                    text: $inputText,
                    measuredHeight: $measuredInputHeight,
                    isEditable: !isSending
                )
                .frame(height: dynamicInputHeight)
                .padding(.horizontal, DesignSystem.Spacing.sm)
                .padding(.vertical, DesignSystem.Spacing.xs)
            }
            .background(DesignSystem.Colors.surface)
            .overlay(
                RoundedRectangle(cornerRadius: DesignSystem.CornerRadius.button)
                    .stroke(DesignSystem.Colors.borderSubtle, lineWidth: 1)
            )
            .clipShape(.rect(cornerRadius: DesignSystem.CornerRadius.button))

            Button(action: onTapMic) {
                Image(systemName: "mic")
                    .font(.title3)
                    .frame(width: DesignSystem.Layout.minimumTapTarget, height: DesignSystem.Layout.minimumTapTarget)
                    .background(DesignSystem.Colors.surface)
                    .foregroundStyle(.secondary)
                    .clipShape(.circle)
            }

            Button(action: onSend) {
                Group {
                    if isSending {
                        ProgressView()
                    } else {
                        Image(systemName: "arrow.up")
                            .font(.headline)
                            .fontWeight(.semibold)
                    }
                }
                .frame(width: DesignSystem.Layout.minimumTapTarget, height: DesignSystem.Layout.minimumTapTarget)
                .background(DesignSystem.Colors.accent)
                .foregroundStyle(.white)
                .clipShape(.circle)
            }
            .disabled(!canSend)
            .opacity(canSend ? 1 : 0.45)
        }
        .padding(DesignSystem.Spacing.sm)
        .background(DesignSystem.Colors.surfaceSecondary)
        .overlay(
            RoundedRectangle(cornerRadius: DesignSystem.CornerRadius.card)
                .stroke(DesignSystem.Colors.borderSubtle, lineWidth: 1)
        )
        .clipShape(.rect(cornerRadius: DesignSystem.CornerRadius.card))
        .accessibilityElement(children: .contain)
        .accessibilityLabel("Playground composer")
        .toolbar {
            ToolbarItemGroup(placement: .keyboard) {
                Spacer()
                Button("Send", action: onSend)
                    .disabled(!canSend)
            }
        }
    }
}

private struct PlaygroundAutoSizingInput: UIViewRepresentable {
    @Binding var text: String
    @Binding var measuredHeight: CGFloat
    let isEditable: Bool

    func makeCoordinator() -> Coordinator {
        Coordinator(text: $text, measuredHeight: $measuredHeight)
    }

    func makeUIView(context: Context) -> UITextView {
        let textView = UITextView()
        textView.backgroundColor = .clear
        textView.font = .preferredFont(forTextStyle: .body)
        textView.textContainerInset = .init(top: 2, left: 0, bottom: 2, right: 0)
        textView.textContainer.lineFragmentPadding = 0
        textView.isScrollEnabled = false
        textView.delegate = context.coordinator
        textView.setContentCompressionResistancePriority(.defaultLow, for: .horizontal)
        return textView
    }

    func updateUIView(_ uiView: UITextView, context: Context) {
        if uiView.text != text {
            uiView.text = text
        }

        uiView.isEditable = isEditable
        uiView.isSelectable = true

        DispatchQueue.main.async {
            let width = max(uiView.bounds.width, 200)
            let fitSize = uiView.sizeThatFits(CGSize(width: width, height: .greatestFiniteMagnitude))
            let clamped = min(max(fitSize.height, 24), 120)
            if abs(clamped - measuredHeight) > 0.5 {
                measuredHeight = clamped
            }
        }
    }

    final class Coordinator: NSObject, UITextViewDelegate {
        @Binding var text: String
        @Binding var measuredHeight: CGFloat

        init(text: Binding<String>, measuredHeight: Binding<CGFloat>) {
            self._text = text
            self._measuredHeight = measuredHeight
        }

        func textViewDidChange(_ textView: UITextView) {
            text = textView.text
            let width = max(textView.bounds.width, 200)
            let fitSize = textView.sizeThatFits(CGSize(width: width, height: .greatestFiniteMagnitude))
            measuredHeight = min(max(fitSize.height, 24), 120)
        }
    }
}
