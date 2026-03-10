import SwiftUI

struct AIModelDetailHeaderCardView: View {
    let model: AIModelDetail

    var body: some View {
        let pipelineTag = HFPipelineTag(rawValue: model.pipelineTag ?? "")

        VStack(alignment: .leading, spacing: DesignSystem.Spacing.sm) {
            if let imageURL = model.imageURL,
               let url = URL(string: imageURL) {
                AsyncImage(url: url) { phase in
                    switch phase {
                    case .success(let image):
                        image
                            .resizable()
                            .scaledToFit()
                    default:
                        RoundedRectangle(cornerRadius: DesignSystem.CornerRadius.card)
                            .fill(DesignSystem.Colors.surface)
                            .overlay {
                                Image(systemName: "photo")
                                    .font(.title2)
                                    .foregroundStyle(.secondary)
                            }
                    }
                }
                .frame(maxWidth: .infinity)
                .frame(minHeight: 120, maxHeight: 260)
                .clipShape(.rect(cornerRadius: DesignSystem.CornerRadius.card))
                .overlay(
                    RoundedRectangle(cornerRadius: DesignSystem.CornerRadius.card)
                        .stroke(DesignSystem.Colors.borderSubtle, lineWidth: 1)
                )
            }

            Text(model.name)
                .font(.title3)
                .fontWeight(.semibold)
                .foregroundStyle(.primary)

            if model.isReplicateProvider {
                if let subtitle = model.subtitle?.trimmingCharacters(in: .whitespacesAndNewlines), !subtitle.isEmpty {
                    Text(subtitle)
                        .font(.subheadline)
                        .foregroundStyle(.secondary)
                        .lineLimit(3)
                }
            } else {
                HStack(spacing: DesignSystem.Spacing.sm) {
                    Image(systemName: pipelineTag?.iconName ?? "shippingbox")
                        .foregroundStyle(.secondary)
                    Text(pipelineTag?.displayName ?? "Unknown Task")
                        .font(.subheadline)
                        .foregroundStyle(.secondary)
                }
            }

            HStack(spacing: DesignSystem.Spacing.sm) {
                metadataChip(text: model.provider, icon: "shippingbox")
                if let author = model.author {
                    metadataChip(text: author, icon: "person")
                }
                if let gated = model.gated {
                    metadataChip(text: gated.capitalized, icon: "lock")
                }
                metadataChip(text: model.visibilityLabel, icon: model.isPrivate == true ? "eye.slash" : "eye")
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

    @ViewBuilder
    private func metadataChip(text: String, icon: String) -> some View {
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
