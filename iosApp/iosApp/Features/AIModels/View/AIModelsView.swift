import SwiftUI

struct AIModelsView: View {
    @StateObject private var viewModel: AIModelsViewModel
    @State private var isFilterSheetPresented: Bool = false

    init(viewModel: AIModelsViewModel) {
        _viewModel = StateObject(wrappedValue: viewModel)
    }

    var body: some View {
        Group {
            if viewModel.isLoading && viewModel.models.isEmpty {
                LoadingView(message: "Loading AI models...")
            } else if let errorMessage = viewModel.errorMessage, viewModel.models.isEmpty {
                ErrorStateView(
                    title: "Couldn’t Load Models",
                    error: NSError(
                        domain: "AIModelsView",
                        code: 1,
                        userInfo: [NSLocalizedDescriptionKey: errorMessage]
                    ),
                    onRetry: {
                        Task { await viewModel.loadInitial() }
                    }
                )
            } else if viewModel.models.isEmpty {
                EmptyStateView(
                    title: "No Models",
                    message: "Try another query.",
                    systemImage: "magnifyingglass"
                )
            } else {
                ScrollView {
                    LazyVStack(alignment: .leading, spacing: DesignSystem.Spacing.md) {
                        ForEach(viewModel.models) { model in
                            NavigationLink {
                                AIModelDetailView(
                                    viewModel: viewModel.makeDetailViewModel(
                                        modelId: model.id,
                                        source: viewModel.selectedSource
                                    )
                                )
                            } label: {
                                AIModelCardView(model: model)
                            }
                            .buttonStyle(.plain)
                            .onAppear {
                                viewModel.loadNextPageIfNeeded(currentItem: model)
                            }
                        }
                    }
                    .padding(.horizontal, DesignSystem.Spacing.lg)
                    .padding(.vertical, DesignSystem.Spacing.md)
                }
                .overlay(alignment: .bottom) {
                    if viewModel.isLoadingNextPage {
                        ProgressView()
                            .padding(.vertical, DesignSystem.Spacing.sm)
                    } else if let paginationError = viewModel.paginationError {
                        Button("Retry loading more") {
                            Task { await viewModel.retryLoadNextPage() }
                        }
                        .buttonStyle(.bordered)
                        .frame(minHeight: DesignSystem.Layout.minimumTapTarget)
                        .padding(.vertical, DesignSystem.Spacing.sm)
                        .accessibilityHint(paginationError)
                    }
                }
            }
        }
        .navigationTitle("")
        .navigationBarTitleDisplayMode(.inline)
        .toolbar {
            ToolbarItem(placement: .principal) {
                AIModelsProviderTitleMenu(
                    selectedSource: viewModel.selectedSource,
                    onSelectSource: { viewModel.updateSource($0) }
                )
            }

            ToolbarItem(placement: .topBarTrailing) {
                Button {
                    isFilterSheetPresented = true
                } label: {
                    Image(systemName: viewModel.selectedPipelineTag == nil && viewModel.selectedSortOption == .relevance
                        ? "line.3.horizontal.decrease.circle"
                        : "line.3.horizontal.decrease.circle.fill"
                    )
                }
                .accessibilityLabel("Filter and sort models")
            }
        }
        .searchable(text: $viewModel.searchText, placement: .navigationBarDrawer(displayMode: .always))
        .onChange(of: viewModel.searchText) { _, newValue in
            viewModel.updateSearchText(newValue)
        }
        .onSubmit(of: .search) {
            Task { await viewModel.search() }
        }
        .task {
            await viewModel.onAppear()
        }
        .refreshable {
            await viewModel.loadInitial()
        }
        .sheet(isPresented: $isFilterSheetPresented) {
            AIModelsFilterSheet(
                source: viewModel.selectedSource,
                selectedPipelineTag: viewModel.selectedPipelineTag,
                selectedSortOption: viewModel.selectedSortOption,
                onApply: { pipelineTag, sortOption in
                    viewModel.applyFilters(pipelineTag: pipelineTag, sortOption: sortOption)
                },
                onReset: {
                    viewModel.resetFilters()
                }
            )
            .presentationDetents([.medium, .large])
            .presentationDragIndicator(.visible)
        }
    }
}

#if DEBUG
#Preview {
    NavigationStack {
        AIModelsView(viewModel: AIModelsViewModel(service: PreviewAIModelsService()))
    }
}
#endif
