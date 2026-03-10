import SwiftUI

struct MCPServersView: View {
    @StateObject private var viewModel: MCPServersViewModel
    @State private var searchText = ""
    @State private var selectedCategory: String?

    init(viewModel: MCPServersViewModel) {
        _viewModel = StateObject(wrappedValue: viewModel)
    }

    var body: some View {
        Group {
            if viewModel.isLoading && viewModel.servers.isEmpty {
                LoadingView(message: "Loading MCP servers...")
            } else if let errorMessage = viewModel.errorMessage, viewModel.servers.isEmpty {
                ErrorStateView(
                    title: "Couldn’t Load MCP Servers",
                    error: NSError(
                        domain: "MCPServersView",
                        code: 1,
                        userInfo: [NSLocalizedDescriptionKey: errorMessage]
                    ),
                    onRetry: {
                        Task { await viewModel.loadServers() }
                    }
                )
            } else {
                let filteredServers = filtered(servers: viewModel.servers)
                if filteredServers.isEmpty {
                    EmptyStateView(
                        title: "No Servers",
                        message: viewModel.servers.isEmpty ? "No MCP servers are available right now." : "No servers match your filters.",
                        systemImage: "server.rack"
                    )
                } else {
                    ScrollView {
                        LazyVStack(alignment: .leading, spacing: DesignSystem.Spacing.md) {
                            ForEach(filteredServers) { server in
                                NavigationLink {
                                    MCPServerDetailView(server: server)
                                } label: {
                                    serverRow(server)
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
        .navigationTitle("MCP Servers")
        .toolbar {
            ToolbarItem(placement: .topBarTrailing) {
                if !viewModel.servers.isEmpty {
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

                            ForEach(categories(from: viewModel.servers), id: \.self) { category in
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
        .searchable(text: $searchText, prompt: "Search MCP servers")
        .task {
            await viewModel.onAppear()
        }
        .refreshable {
            await viewModel.loadServers()
        }
    }

    private func serverRow(_ server: MCPServerRow) -> some View {
        VStack(alignment: .leading, spacing: DesignSystem.Spacing.sm) {
            HStack(alignment: .top, spacing: DesignSystem.Spacing.sm) {
                VStack(alignment: .leading, spacing: DesignSystem.Spacing.xs) {
                    Text(server.name)
                        .font(.headline)
                        .foregroundStyle(.primary)
                        .lineLimit(2)

                    Text(server.summary)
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
                metadataChip(text: server.category, icon: "tag")
                metadataChip(text: sourceCountLabel(for: server.sourceLabel), icon: "shippingbox")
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

    private func categories(from servers: [MCPServerRow]) -> [String] {
        Array(Set(servers.map(\.category))).sorted { lhs, rhs in
            lhs.localizedCaseInsensitiveCompare(rhs) == .orderedAscending
        }
    }

    private func filtered(servers: [MCPServerRow]) -> [MCPServerRow] {
        let normalizedQuery = searchText.trimmingCharacters(in: .whitespacesAndNewlines).lowercased()

        return servers.filter { server in
            let matchesCategory = selectedCategory == nil || server.category == selectedCategory
            guard matchesCategory else { return false }

            guard !normalizedQuery.isEmpty else { return true }

            if server.name.lowercased().contains(normalizedQuery) { return true }
            if server.summary.lowercased().contains(normalizedQuery) { return true }
            if server.category.lowercased().contains(normalizedQuery) { return true }
            return server.capabilities.contains { $0.lowercased().contains(normalizedQuery) }
        }
    }

    private func sourceCountLabel(for sourceLabel: String) -> String {
        let sources = sourceLabel
            .split(separator: "+")
            .map { $0.trimmingCharacters(in: .whitespacesAndNewlines) }
            .filter { !$0.isEmpty }

        let count = max(1, sources.count)
        return count <= 1 ? "1 source" : "+\(count) sources"
    }
}

#if DEBUG
#Preview {
    NavigationStack {
        MCPServersView(viewModel: MCPServersViewModel(service: PreviewMCPServersService()))
    }
}
#endif
