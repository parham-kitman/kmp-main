import SwiftUI

struct SkillDetailView: View {
    @StateObject private var viewModel: SkillDetailViewModel

    init(viewModel: SkillDetailViewModel) {
        _viewModel = StateObject(wrappedValue: viewModel)
    }

    var body: some View {
        Group {
            if viewModel.detail == nil && viewModel.errorMessage == nil {
                LoadingView(message: "Loading skill details...")
            } else if let errorMessage = viewModel.errorMessage, viewModel.detail == nil {
                ErrorStateView(
                    title: "Couldn’t Load Skill",
                    error: NSError(
                        domain: "SkillDetailView",
                        code: 1,
                        userInfo: [NSLocalizedDescriptionKey: errorMessage]
                    ),
                    onRetry: {
                        Task { await viewModel.loadDetail() }
                    }
                )
            } else if let detail = viewModel.detail {
                ScrollView {
                    VStack(alignment: .leading, spacing: DesignSystem.Spacing.lg) {
                        headerCard(detail)
                        bodySection(detail)
                        referencesSection(detail)
                    }
                    .padding(DesignSystem.Spacing.lg)
                }
            }
        }
        .background(DesignSystem.Colors.surface.ignoresSafeArea())
        .navigationTitle("Skill Details")
        .navigationBarTitleDisplayMode(.inline)
        .task {
            await viewModel.onAppear()
        }
    }

    private func headerCard(_ detail: SkillDetailRow) -> some View {
        VStack(alignment: .leading, spacing: DesignSystem.Spacing.sm) {
            Text(detail.name)
                .font(.title3)
                .fontWeight(.semibold)
                .foregroundStyle(.primary)
                .textSelection(.enabled)

            Text(detail.summary)
                .font(.subheadline)
                .foregroundStyle(.secondary)

            HStack(spacing: DesignSystem.Spacing.sm) {
                metadataChip(text: detail.sourceLabel, icon: "shippingbox")
                metadataChip(text: detail.isOfficial ? "Official" : "Community", icon: "checkmark.seal")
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

    private func bodySection(_ detail: SkillDetailRow) -> some View {
        VStack(alignment: .leading, spacing: DesignSystem.Spacing.sm) {
            Text("Instructions")
                .font(.headline)
                .foregroundStyle(.primary)

            Text(detail.markdownBody)
                .font(.subheadline)
                .foregroundStyle(.secondary)
                .frame(maxWidth: .infinity, alignment: .leading)
                .textSelection(.enabled)
                .padding(DesignSystem.Spacing.md)
                .background(DesignSystem.Colors.surfaceSecondary)
                .overlay(
                    RoundedRectangle(cornerRadius: DesignSystem.CornerRadius.card)
                        .stroke(DesignSystem.Colors.borderSubtle, lineWidth: 1)
                )
                .clipShape(.rect(cornerRadius: DesignSystem.CornerRadius.card))
        }
    }

    private func referencesSection(_ detail: SkillDetailRow) -> some View {
        VStack(alignment: .leading, spacing: DesignSystem.Spacing.sm) {
            Text("References")
                .font(.headline)
                .foregroundStyle(.primary)

            if detail.references.isEmpty {
                Text("No references found.")
                    .font(.subheadline)
                    .foregroundStyle(.secondary)
            } else {
                VStack(alignment: .leading, spacing: DesignSystem.Spacing.sm) {
                    ForEach(detail.references, id: \.self) { reference in
                        if let url = URL(string: reference.url) {
                            Link(destination: url) {
                                HStack(spacing: DesignSystem.Spacing.xs) {
                                    Text(reference.title)
                                        .font(.subheadline)
                                        .lineLimit(2)
                                    Image(systemName: "arrow.up.right.square")
                                        .font(.caption)
                                }
                                .foregroundStyle(DesignSystem.Colors.accent)
                            }
                        }
                    }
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
    }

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

#if DEBUG
#Preview {
    NavigationStack {
        SkillDetailView(
            viewModel: SkillDetailViewModel(
                skillId: "preview",
                service: PreviewSkillsService()
            )
        )
    }
}
#endif
