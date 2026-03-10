import SwiftUI

struct AIModelDetailStatsSectionView: View {
    let model: AIModelDetail

    var body: some View {
        VStack(alignment: .leading, spacing: DesignSystem.Spacing.sm) {
            Text("Overview")
                .font(.headline)
                .foregroundStyle(.primary)

            LazyVGrid(columns: [GridItem(.flexible()), GridItem(.flexible())], spacing: DesignSystem.Spacing.sm) {
                if model.isReplicateProvider {
                    AIModelDetailStatCard(title: "Runs", value: model.runs?.compactAbbreviated ?? "—", icon: "play.circle")
                } else {
                    AIModelDetailStatCard(title: "Downloads", value: model.downloads?.compactAbbreviated ?? "—", icon: "arrow.down.circle")
                }
                AIModelDetailStatCard(title: "Likes", value: model.likes?.compactAbbreviated ?? "—", icon: "heart")
                AIModelDetailStatCard(title: "Files", value: "\(model.fileCount)", icon: "doc")
                AIModelDetailStatCard(title: "Spaces", value: "\(model.spaceCount)", icon: "square.stack.3d.up")
            }
        }
    }
}

struct AIModelDetailSizeSectionView: View {
    let model: AIModelDetail

    var body: some View {
        VStack(alignment: .leading, spacing: DesignSystem.Spacing.sm) {
            Text("Model Size")
                .font(.headline)
                .foregroundStyle(.primary)

            LazyVGrid(columns: [GridItem(.flexible()), GridItem(.flexible())], spacing: DesignSystem.Spacing.sm) {
                AIModelDetailStatCard(title: "Safetensors", value: model.safetensorsTotalBytes?.formattedBytes ?? "Unknown", icon: "externaldrive")
                AIModelDetailStatCard(title: "Storage", value: model.usedStorageBytes?.formattedBytes ?? "Unknown", icon: "internaldrive")
                AIModelDetailStatCard(title: "Parameters", value: model.parameterCount?.formattedParameters ?? "Unknown", icon: "cpu")
                AIModelDetailStatCard(title: "Precision", value: model.precisionType ?? "Unknown", icon: "dial.medium")
            }
        }
    }
}

struct AIModelDetailRuntimeSectionView: View {
    let model: AIModelDetail

    var body: some View {
        VStack(alignment: .leading, spacing: DesignSystem.Spacing.sm) {
            Text("Runtime")
                .font(.headline)
                .foregroundStyle(.primary)

            VStack(alignment: .leading, spacing: DesignSystem.Spacing.sm) {
                metadataRow(label: "Inference", value: model.inferenceLabel)
                metadataRow(label: "Model Status", value: model.disabledLabel)
                metadataRow(label: "Visibility", value: model.visibilityLabel)
            }
            .padding(DesignSystem.Spacing.md)
            .frame(maxWidth: .infinity, alignment: .leading)
            .background(DesignSystem.Colors.surfaceSecondary)
            .overlay(
                RoundedRectangle(cornerRadius: DesignSystem.CornerRadius.card)
                    .stroke(DesignSystem.Colors.borderSubtle, lineWidth: 1)
            )
            .clipShape(.rect(cornerRadius: DesignSystem.CornerRadius.card))
        }
    }

    private func metadataRow(label: String, value: String) -> some View {
        VStack(alignment: .leading, spacing: DesignSystem.Spacing.xs) {
            Text(label)
                .font(.caption)
                .foregroundStyle(.secondary)
            Text(value)
                .font(.subheadline)
                .foregroundStyle(.primary)
        }
    }
}

struct AIModelDetailTagsSectionView: View {
    let model: AIModelDetail

    var body: some View {
        VStack(alignment: .leading, spacing: DesignSystem.Spacing.sm) {
            Text("Tags")
                .font(.headline)
                .foregroundStyle(.primary)

            if model.tags.isEmpty {
                Text("No tags available")
                    .font(.subheadline)
                    .foregroundStyle(.secondary)
            } else {
                LazyVGrid(columns: [GridItem(.adaptive(minimum: 120), alignment: .leading)], spacing: DesignSystem.Spacing.sm) {
                    ForEach(model.tags, id: \.self) { tag in
                        Text(tag)
                            .font(.caption)
                            .foregroundStyle(.secondary)
                            .padding(.horizontal, DesignSystem.Spacing.sm)
                            .padding(.vertical, DesignSystem.Spacing.xs)
                            .background(DesignSystem.Colors.surfaceSecondary)
                            .overlay(
                                RoundedRectangle(cornerRadius: DesignSystem.CornerRadius.button)
                                    .stroke(DesignSystem.Colors.borderSubtle, lineWidth: 1)
                            )
                            .clipShape(.rect(cornerRadius: DesignSystem.CornerRadius.button))
                    }
                }
            }
        }
    }
}

private struct AIModelDetailStatCard: View {
    let title: String
    let value: String
    let icon: String

    var body: some View {
        VStack(alignment: .leading, spacing: DesignSystem.Spacing.xs) {
            HStack(spacing: DesignSystem.Spacing.xs) {
                Image(systemName: icon)
                    .font(.caption)
                    .foregroundStyle(.secondary)
                Text(title)
                    .font(.caption)
                    .foregroundStyle(.secondary)
            }
            Text(value)
                .font(.headline)
                .foregroundStyle(.primary)
        }
        .frame(maxWidth: .infinity, alignment: .leading)
        .padding(DesignSystem.Spacing.md)
        .background(DesignSystem.Colors.surfaceSecondary)
        .overlay(
            RoundedRectangle(cornerRadius: DesignSystem.CornerRadius.card)
                .stroke(DesignSystem.Colors.borderSubtle, lineWidth: 1)
        )
        .clipShape(.rect(cornerRadius: DesignSystem.CornerRadius.card))
    }
}
