import SwiftUI
import UIKit

struct PlaygroundView: View {
    @StateObject private var viewModel: PlaygroundViewModel

    @MainActor
    init(viewModel: PlaygroundViewModel) {
        _viewModel = StateObject(wrappedValue: viewModel)
    }

    var body: some View {
        VStack(spacing: DesignSystem.Spacing.md) {
            availabilityBanner

            PlaygroundMessagesList(
                messages: viewModel.messages,
                isSending: viewModel.isSending,
                workflow: viewModel.selectedWorkflow,
                onCopyAssistantText: { text in
                    UIPasteboard.general.string = text
                },
                onTapReadAloud: { _ in
                    viewModel.showPlaceholderNotice("Read aloud is coming soon.")
                }
            )
        }
        .navigationTitle("")
        .navigationBarTitleDisplayMode(.inline)
        .background(DesignSystem.Colors.surface)
        .toolbar {
            ToolbarItem(placement: .topBarLeading) {
                Menu {
                    ForEach(PlaygroundModelOption.allCases) { option in
                        Button {
                            viewModel.selectModel(option)
                        } label: {
                            if option == viewModel.selectedModel {
                                Label(option.rawValue, systemImage: "checkmark")
                            } else {
                                Text(option.rawValue)
                            }
                        }
                    }
                } label: {
                    Label(viewModel.selectedModel.rawValue, systemImage: "cpu")
                        .labelStyle(.titleAndIcon)
                }
            }

            ToolbarItem(placement: .principal) {
                Menu {
                    ForEach(PlaygroundWorkflow.allCases) { workflow in
                        Button {
                            viewModel.selectWorkflow(workflow)
                        } label: {
                            if workflow == viewModel.selectedWorkflow {
                                Label(workflow.title, systemImage: "checkmark")
                            } else {
                                Text(workflow.title)
                            }
                        }
                        .disabled(!workflow.isAvailable)
                    }
                } label: {
                    HStack(spacing: DesignSystem.Spacing.xs) {
                        Text(viewModel.workflowTitle)
                            .font(.headline)
                            .foregroundStyle(.primary)
                        Image(systemName: "chevron.down")
                            .font(.caption)
                            .foregroundStyle(.secondary)
                    }
                }
                .accessibilityLabel("Select workflow")
            }

            ToolbarItemGroup(placement: .topBarTrailing) {
                Button {
                    viewModel.startNewChat()
                } label: {
                    Image(systemName: "square.and.pencil")
                }
                .accessibilityLabel("New Chat")

                Menu {
                    Button {
                        viewModel.showPlaceholderNotice("Chat history is coming soon.")
                    } label: {
                        Label("History", systemImage: "clock.arrow.circlepath")
                    }

                    Button {
                        viewModel.showPlaceholderNotice("Pinned chats are coming soon.")
                    } label: {
                        Label("Pinned", systemImage: "pin")
                    }

                    Button {
                        viewModel.showPlaceholderNotice("Search chats is coming soon.")
                    } label: {
                        Label("Search", systemImage: "magnifyingglass")
                    }
                } label: {
                    Image(systemName: "ellipsis.circle")
                }
                .accessibilityLabel("History and more")
            }

        }
        .safeAreaInset(edge: .bottom) {
            PlaygroundInputComposer(
                inputText: $viewModel.inputText,
                isSending: viewModel.isSending,
                canSend: viewModel.canSend,
                onTapAdd: {
                    viewModel.showPlaceholderNotice("Attach/add action is coming soon.")
                },
                onTapMic: {
                    viewModel.showPlaceholderNotice("Voice input is coming soon.")
                },
                onSend: {
                    Task { await viewModel.send() }
                }
            )
            .padding(.horizontal, DesignSystem.Spacing.lg)
            .padding(.top, DesignSystem.Spacing.xs)
            .padding(.bottom, DesignSystem.Spacing.xs)
            .background(.ultraThinMaterial)
        }
        .task {
            viewModel.refreshAvailability()
        }
        .alert(
            "Coming Soon",
            isPresented: Binding(
                get: { viewModel.placeholderNotice != nil },
                set: { if !$0 { viewModel.clearPlaceholderNotice() } }
            )
        ) {
            Button("OK", role: .cancel) {}
        } message: {
            Text(viewModel.placeholderNotice ?? "")
        }
    }

    @ViewBuilder
    private var availabilityBanner: some View {
        switch viewModel.availability {
        case .available:
            Text("Local model available")
                .font(.footnote)
                .foregroundStyle(.green)
                .frame(maxWidth: .infinity, alignment: .leading)
                .padding(.horizontal)
                .padding(.top, 8)
        case .unavailable(let reason):
            Text(reason)
                .font(.footnote)
                .foregroundStyle(.orange)
                .frame(maxWidth: .infinity, alignment: .leading)
                .padding(.horizontal)
                .padding(.top, 8)
        }
    }

}

#Preview {
    NavigationStack {
        PlaygroundView(viewModel: PlaygroundViewModel(service: SharedPlaygroundService()))
    }
}
