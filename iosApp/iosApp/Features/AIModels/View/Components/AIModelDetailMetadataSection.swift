import SwiftUI

struct AIModelDetailMetadataSectionView: View {
    let model: AIModelDetail

    var body: some View {
        VStack(alignment: .leading, spacing: DesignSystem.Spacing.sm) {
            Text("Metadata")
                .font(.headline)
                .foregroundStyle(.primary)

            VStack(alignment: .leading, spacing: DesignSystem.Spacing.sm) {
                metadataRow(label: "License", value: model.license ?? "Unknown")
                metadataRow(label: "Library", value: model.libraryName ?? "Unknown")
                metadataRow(label: "Model Type", value: model.modelType ?? "Unknown")
                metadataRow(label: "Architectures", value: model.architectures.isEmpty ? "Unknown" : model.architectures.joined(separator: ", "))
                metadataRow(label: "Last Updated", value: model.lastUpdated?.formatted(date: .abbreviated, time: .omitted) ?? "Unknown")
                metadataRow(label: "Created", value: model.createdAt?.formatted(date: .abbreviated, time: .omitted) ?? "Unknown")
                metadataRow(label: "Revision", value: model.shortRevision)
                metadataRow(label: "Languages", value: model.languages.isEmpty ? "Unknown" : model.languages.joined(separator: ", "))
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
                .textSelection(.enabled)
        }
    }
}
