import SwiftUI

struct SkillsView: View {
    @StateObject private var viewModel: SkillsViewModel
    @State private var searchText = ""
    @State private var selectedCategory: String?

    init(viewModel: SkillsViewModel) {
        _viewModel = StateObject(wrappedValue: viewModel)
    }

    var body: some View {
        Group {
            if viewModel.isLoading && viewModel.skills.isEmpty {
                LoadingView(message: "Loading skills...")
            } else if let errorMessage = viewModel.errorMessage, viewModel.skills.isEmpty {
                ErrorStateView(
                    title: "Couldn’t Load Skills",
                    error: NSError(
                        domain: "SkillsView",
                        code: 1,
                        userInfo: [NSLocalizedDescriptionKey: errorMessage]
                    ),
                    onRetry: {
                        Task { await viewModel.loadSkills() }
                    }
                )
            } else {
                let filteredSkills = filtered(skills: viewModel.skills)
                if filteredSkills.isEmpty {
                    EmptyStateView(
                        title: "No Skills",
                        message: viewModel.skills.isEmpty ? "No skills are available right now." : "No skills match your filters.",
                        systemImage: "wand.and.stars"
                    )
                } else {
                    ScrollView {
                        LazyVStack(alignment: .leading, spacing: DesignSystem.Spacing.md) {
                            ForEach(filteredSkills) { skill in
                                NavigationLink {
                                    SkillDetailView(
                                        viewModel: viewModel.makeDetailViewModel(skillId: skill.id)
                                    )
                                } label: {
                                    skillRow(skill)
                                }
                                .buttonStyle(.plain)
                            }
                        }
                        .padding(.horizontal, DesignSystem.Spacing.lg)
                        .padding(.vertical, DesignSystem.Spacing.md)
                    }
                    .background(DesignSystem.Colors.surface)
                }
            }
        }
        .navigationTitle("Skills")
        .toolbar {
            ToolbarItem(placement: .topBarTrailing) {
                if !viewModel.skills.isEmpty {
                    Menu {
                        Picker(
                            "Category",
                            selection: Binding(
                                get: { selectedCategory },
                                set: { selectedCategory = $0 }
                            )
                        ) {
                            Text("All Categories")
                                .tag(Optional<String>.none)

                            ForEach(categories(from: viewModel.skills), id: \.self) { category in
                                Text(category)
                                    .tag(Optional(category))
                            }
                        }
                    } label: {
                        Image(systemName: selectedCategory == nil ? "line.3.horizontal.decrease.circle" : "line.3.horizontal.decrease.circle.fill")
                    }
                    .accessibilityLabel("Filter by category")
                }
            }
        }
        .searchable(text: $searchText, prompt: "Search skills")
        .task {
            await viewModel.onAppear()
        }
        .refreshable {
            await viewModel.loadSkills()
        }
    }

    private func skillRow(_ skill: SkillRow) -> some View {
        VStack(alignment: .leading, spacing: DesignSystem.Spacing.sm) {
            HStack(alignment: .top, spacing: DesignSystem.Spacing.sm) {
                VStack(alignment: .leading, spacing: DesignSystem.Spacing.xs) {
                    Text(skill.name)
                        .font(.headline)
                        .foregroundStyle(.primary)
                        .lineLimit(2)

                    Text(skill.summary)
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
                metadataChip(text: skill.category, icon: "tag")
                metadataChip(text: skill.sourceLabel, icon: "shippingbox")
                if skill.isOfficial {
                    metadataChip(text: "Official", icon: "checkmark.seal")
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

    private func categories(from skills: [SkillRow]) -> [String] {
        Array(Set(skills.map(\.category))).sorted { lhs, rhs in
            lhs.localizedCaseInsensitiveCompare(rhs) == .orderedAscending
        }
    }

    private func filtered(skills: [SkillRow]) -> [SkillRow] {
        let normalizedQuery = searchText.trimmingCharacters(in: .whitespacesAndNewlines).lowercased()

        return skills.filter { skill in
            let matchesCategory = selectedCategory == nil || skill.category == selectedCategory
            guard matchesCategory else { return false }

            guard !normalizedQuery.isEmpty else { return true }

            if skill.name.lowercased().contains(normalizedQuery) { return true }
            if skill.summary.lowercased().contains(normalizedQuery) { return true }
            if skill.category.lowercased().contains(normalizedQuery) { return true }
            if skill.sourceLabel.lowercased().contains(normalizedQuery) { return true }
            return false
        }
    }
}

#if DEBUG
#Preview {
    NavigationStack {
        SkillsView(viewModel: SkillsViewModel(service: PreviewSkillsService()))
    }
}
#endif
