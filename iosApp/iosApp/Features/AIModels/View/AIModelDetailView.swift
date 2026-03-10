import SwiftUI

struct AIModelDetailView: View {
    @StateObject private var viewModel: AIModelDetailViewModel

    init(viewModel: AIModelDetailViewModel) {
        _viewModel = StateObject(wrappedValue: viewModel)
    }

    var body: some View {
        Group {
            if viewModel.isLoading && viewModel.detail == nil {
                LoadingView(message: "Loading model details...")
            } else if let errorMessage = viewModel.errorMessage, viewModel.detail == nil {
                ErrorStateView(
                    title: "Couldn’t Load Model Details",
                    error: NSError(
                        domain: "AIModelDetailView",
                        code: 1,
                        userInfo: [NSLocalizedDescriptionKey: errorMessage]
                    ),
                    onRetry: {
                        Task { await viewModel.loadModelDetail() }
                    }
                )
            } else if let detail = viewModel.detail {
                ScrollView {
                    VStack(alignment: .leading, spacing: DesignSystem.Spacing.lg) {
                        AIModelDetailHeaderCardView(model: detail)
                        AIModelDetailStatsSectionView(model: detail)

                        if !detail.isReplicateProvider {
                            AIModelDetailSizeSectionView(model: detail)
                            AIModelDetailRuntimeSectionView(model: detail)
                        }

                        if let replicateExample = detail.replicateExample {
                            AIModelDetailReplicateExampleSectionView(example: replicateExample)
                        }

                        AIModelDetailMetadataSectionView(model: detail)
                        AIModelDetailTagsSectionView(model: detail)
                    }
                    .padding(DesignSystem.Spacing.lg)
                }
                .background(DesignSystem.Colors.surface)
            } else {
                LoadingView(message: "Loading model details...")
            }
        }
        .navigationTitle("Model Details")
        .navigationBarTitleDisplayMode(.inline)
        .task {
            await viewModel.loadModelDetailIfNeeded()
        }
        .onAppear {
            Task { await viewModel.loadModelDetailIfNeeded() }
        }
    }
}
