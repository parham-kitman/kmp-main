import SwiftUI

struct NewsView: View {
    @StateObject private var viewModel: NewsViewModel
    @State private var searchText = ""

    init(viewModel: NewsViewModel) {
        _viewModel = StateObject(wrappedValue: viewModel)
    }

    var body: some View {
        Group {
            if viewModel.isLoading && viewModel.articles.isEmpty {
                LoadingView(message: "Loading AI news feed...")
            } else if let errorMessage = viewModel.errorMessage, viewModel.articles.isEmpty {
                ErrorStateView(
                    title: "Couldn’t Load News",
                    error: NSError(
                        domain: "NewsView",
                        code: 1,
                        userInfo: [NSLocalizedDescriptionKey: errorMessage]
                    ),
                    onRetry: {
                        Task { await viewModel.loadArticles() }
                    }
                )
            } else {
                let filtered = filteredArticles(viewModel.articles)
                if filtered.isEmpty {
                    EmptyStateView(
                        title: "No News",
                        message: viewModel.articles.isEmpty ? "No articles are available from trusted sources." : "No articles match your search.",
                        systemImage: "newspaper"
                    )
                } else {
                    ScrollView {
                        LazyVStack(alignment: .leading, spacing: DesignSystem.Spacing.md) {
                            ForEach(filtered) { article in
                                articleRow(article)
                            }
                        }
                        .padding(.horizontal, DesignSystem.Spacing.lg)
                        .padding(.vertical, DesignSystem.Spacing.md)
                    }
                    .background(DesignSystem.Colors.surface)
                }
            }
        }
        .navigationTitle("News")
        .searchable(text: $searchText, prompt: "Search AI blogs")
        .task {
            await viewModel.onAppear()
        }
        .refreshable {
            await viewModel.loadArticles()
        }
    }

    private func filteredArticles(_ articles: [NewsArticleRow]) -> [NewsArticleRow] {
        let query = searchText.trimmingCharacters(in: .whitespacesAndNewlines).lowercased()
        guard !query.isEmpty else { return articles }

        return articles.filter { article in
            article.title.lowercased().contains(query) ||
                article.summary.lowercased().contains(query) ||
                article.sourceName.lowercased().contains(query)
        }
    }

    @ViewBuilder
    private func articleRow(_ article: NewsArticleRow) -> some View {
        if let destination = URL(string: article.url) {
            Link(destination: destination) {
                articleCard(article)
            }
            .buttonStyle(.plain)
        } else {
            articleCard(article)
        }
    }

    private func articleCard(_ article: NewsArticleRow) -> some View {
        VStack(alignment: .leading, spacing: DesignSystem.Spacing.sm) {
            Text(article.title)
                .font(.headline)
                .foregroundStyle(.primary)
                .lineLimit(2)

            Text(article.summary)
                .font(.subheadline)
                .foregroundStyle(.secondary)
                .lineLimit(3)

            HStack(spacing: DesignSystem.Spacing.sm) {
                metadataChip(text: article.sourceName, icon: "building.2")

                if let publishedAt = article.publishedAt {
                    metadataChip(text: relativeDate(publishedAt), icon: "calendar")
                }

                Spacer(minLength: DesignSystem.Spacing.sm)

                Image(systemName: "arrow.up.right.square")
                    .font(.caption)
                    .foregroundStyle(.secondary)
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

    private func relativeDate(_ date: Date) -> String {
        let formatter = RelativeDateTimeFormatter()
        formatter.unitsStyle = .abbreviated
        return formatter.localizedString(for: date, relativeTo: Date())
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
        NewsView(viewModel: NewsViewModel(service: PreviewNewsService()))
    }
}
#endif
