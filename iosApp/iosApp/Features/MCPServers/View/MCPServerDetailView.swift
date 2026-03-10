import SwiftUI

struct MCPServerDetailView: View {
    let server: MCPServerRow

    var body: some View {
        ScrollView {
            VStack(alignment: .leading, spacing: DesignSystem.Spacing.lg) {
                headerCard
                summarySection
                capabilitiesSection
                metadataSection
            }
            .padding(DesignSystem.Spacing.lg)
        }
        .background(DesignSystem.Colors.surface.ignoresSafeArea())
        .navigationTitle("Server Details")
        .navigationBarTitleDisplayMode(.inline)
    }

    private var headerCard: some View {
        VStack(alignment: .leading, spacing: DesignSystem.Spacing.sm) {
            Text(server.name)
                .font(.title3)
                .fontWeight(.semibold)
                .foregroundStyle(.primary)
                .textSelection(.enabled)

            HStack(spacing: DesignSystem.Spacing.sm) {
                metadataChip(text: server.category, icon: "tag")
                metadataChip(text: server.sourceLabel, icon: "shippingbox")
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

    private var summarySection: some View {
        VStack(alignment: .leading, spacing: DesignSystem.Spacing.sm) {
            Text("Overview")
                .font(.headline)
                .foregroundStyle(.primary)

            Text(server.summary)
                .font(.subheadline)
                .foregroundStyle(.secondary)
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

    private var capabilitiesSection: some View {
        VStack(alignment: .leading, spacing: DesignSystem.Spacing.sm) {
            Text("Capabilities")
                .font(.headline)
                .foregroundStyle(.primary)

            if server.capabilities.isEmpty {
                Text("No capability metadata")
                    .font(.subheadline)
                    .foregroundStyle(.secondary)
            } else {
                LazyVGrid(columns: [GridItem(.adaptive(minimum: 120), alignment: .leading)], spacing: DesignSystem.Spacing.sm) {
                    ForEach(server.capabilities, id: \.self) { capability in
                        Text(capability)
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

    private var metadataSection: some View {
        VStack(alignment: .leading, spacing: DesignSystem.Spacing.sm) {
            Text("Metadata")
                .font(.headline)
                .foregroundStyle(.primary)

            VStack(alignment: .leading, spacing: DesignSystem.Spacing.sm) {
                metadataRow(label: "Identifier", value: server.id)
                metadataRow(label: "Category", value: server.category)
                metadataRow(label: "Source", value: server.sourceLabel)
                repositoryRow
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

    @ViewBuilder
    private var repositoryRow: some View {
        VStack(alignment: .leading, spacing: DesignSystem.Spacing.xs) {
            Text("Repository")
                .font(.caption)
                .foregroundStyle(.secondary)

            if let repositoryURL = server.repositoryURL,
               let url = URL(string: repositoryURL) {
                Link(destination: url) {
                    HStack(spacing: DesignSystem.Spacing.xs) {
                        Text(repositoryURL)
                            .font(.subheadline)
                            .lineLimit(2)
                            .multilineTextAlignment(.leading)
                        Image(systemName: "arrow.up.right.square")
                            .font(.caption)
                    }
                    .foregroundStyle(DesignSystem.Colors.accent)
                }
            } else {
                Text("Unavailable")
                    .font(.subheadline)
                    .foregroundStyle(.primary)
            }
        }
    }
}

#if DEBUG
#Preview {
    NavigationStack {
        MCPServerDetailView(
            server: MCPServerRow(
                id: "modelcontextprotocol/servers",
                name: "MCP Servers",
                category: "Official",
                capabilities: ["filesystem", "search", "tools"],
                summary: "Reference MCP server collection maintained by the MCP project.",
                repositoryURL: "https://github.com/modelcontextprotocol/servers",
                sourceLabel: "awesome-mcp-servers"
            )
        )
    }
}
#endif
