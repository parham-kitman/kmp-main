import SwiftUI

struct ErrorStateView: View {
    let title: String
    let error: Error
    let retryTitle: String
    let onRetry: (() -> Void)?

    init(
        title: String = "Something went wrong",
        error: Error,
        retryTitle: String = "Try Again",
        onRetry: (() -> Void)? = nil
    ) {
        self.title = title
        self.error = error
        self.retryTitle = retryTitle
        self.onRetry = onRetry
    }

    var body: some View {
        VStack(spacing: DesignSystem.Spacing.md) {
            Image(systemName: "exclamationmark.triangle")
                .font(.system(size: DesignSystem.IconSize.state))
                .foregroundStyle(.orange)

            Text(title)
                .font(.headline)
                .foregroundStyle(.primary)

            Text(error.localizedDescription)
                .font(.subheadline)
                .multilineTextAlignment(.center)
                .foregroundStyle(.secondary)

            if let onRetry {
                Button(retryTitle, action: onRetry)
                    .buttonStyle(.borderedProminent)
                    .frame(minHeight: DesignSystem.Layout.minimumTapTarget)
            }
        }
        .frame(maxWidth: .infinity, maxHeight: .infinity)
        .padding(DesignSystem.Spacing.lg)
    }
}

#Preview {
    ErrorStateView(error: NSError(domain: "Preview", code: -1, userInfo: [NSLocalizedDescriptionKey: "Preview error"]))
}
