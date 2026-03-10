import Foundation
import SwiftUI

struct AIModelCardView: View {
    let model: AIModelRow

    var body: some View {
        let subtitle = subtitleText

        VStack(alignment: .leading, spacing: DesignSystem.Spacing.sm) {
            HStack(alignment: .top, spacing: DesignSystem.Spacing.sm) {
                if let imageURL = model.imageURL,
                   let url = URL(string: imageURL) {
                    AsyncImage(url: url) { phase in
                        switch phase {
                        case .success(let image):
                            image
                                .resizable()
                                .scaledToFill()
                        default:
                            RoundedRectangle(cornerRadius: DesignSystem.CornerRadius.button)
                                .fill(DesignSystem.Colors.surface)
                        }
                    }
                    .frame(width: 44, height: 44)
                    .clipShape(.rect(cornerRadius: DesignSystem.CornerRadius.button))
                    .overlay(
                        RoundedRectangle(cornerRadius: DesignSystem.CornerRadius.button)
                            .stroke(DesignSystem.Colors.borderSubtle, lineWidth: 1)
                    )
                }

                VStack(alignment: .leading, spacing: DesignSystem.Spacing.xs) {
                    Text(model.name)
                        .font(.headline)
                        .foregroundStyle(.primary)
                        .lineLimit(2)

                    Text(subtitle)
                        .font(.subheadline)
                        .foregroundStyle(.secondary)
                        .lineLimit(2)
                }

                Spacer(minLength: DesignSystem.Spacing.sm)

                Image(systemName: "chevron.right")
                    .font(.caption)
                    .foregroundStyle(.secondary)
            }

            HStack(spacing: DesignSystem.Spacing.sm) {
                if isReplicateProvider {
                    if let runs = model.runs {
                        infoBadge(icon: "play.circle", text: runs.compactAbbreviated)
                    }
                } else {
                    if let downloads = model.downloads {
                        infoBadge(icon: "arrow.down.circle", text: downloads.compactAbbreviated)
                    }
                    if let likes = model.likes {
                        infoBadge(icon: "heart", text: likes.compactAbbreviated)
                    }
                }

                if let author = model.author {
                    infoBadge(icon: "person", text: author)
                }
            }
        }
        .padding(DesignSystem.Spacing.lg)
        .frame(maxWidth: .infinity, alignment: .leading)
        .background(DesignSystem.Colors.surfaceSecondary)
        .overlay(
            RoundedRectangle(cornerRadius: DesignSystem.CornerRadius.card)
                .stroke(DesignSystem.Colors.borderSubtle, lineWidth: 1)
        )
        .clipShape(.rect(cornerRadius: DesignSystem.CornerRadius.card))
    }

    private var isReplicateProvider: Bool {
        model.provider.localizedCaseInsensitiveContains("replicate")
    }

    private var subtitleText: String {
        if isReplicateProvider {
            let trimmed = model.summary.trimmingCharacters(in: .whitespacesAndNewlines)
            return trimmed.isEmpty ? "Model" : trimmed
        }

        if let pipelineTag = model.pipelineTag, !pipelineTag.isEmpty {
            return pipelineTag
                .split(separator: "-")
                .map { $0.capitalized }
                .joined(separator: " ")
        }

        return "Unknown Task"
    }

    @ViewBuilder
    private func infoBadge(icon: String, text: String) -> some View {
        HStack(spacing: DesignSystem.Spacing.xs) {
            Image(systemName: icon)
                .font(.caption)
            Text(text)
                .font(.caption)
                .lineLimit(1)
        }
        .foregroundStyle(.secondary)
        .padding(.horizontal, DesignSystem.Spacing.sm)
        .padding(.vertical, DesignSystem.Spacing.xs)
        .background(DesignSystem.Colors.surface)
        .overlay(
            RoundedRectangle(cornerRadius: DesignSystem.CornerRadius.button)
                .stroke(DesignSystem.Colors.borderSubtle, lineWidth: 1)
        )
        .clipShape(.rect(cornerRadius: DesignSystem.CornerRadius.button))
    }
}
