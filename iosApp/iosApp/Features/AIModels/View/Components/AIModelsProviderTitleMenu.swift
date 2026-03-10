import SwiftUI

struct AIModelsProviderTitleMenu: View {
    let selectedSource: AIModelCatalogSource
    let onSelectSource: (AIModelCatalogSource) -> Void

    var body: some View {
        Menu {
            Picker(
                "Provider",
                selection: Binding(
                    get: { selectedSource },
                    set: onSelectSource
                )
            ) {
                ForEach(AIModelCatalogSource.allCases) { source in
                    Text(source.title)
                        .tag(source)
                }
            }
        } label: {
            HStack(spacing: DesignSystem.Spacing.xs) {
                Text(selectedSource.title)
                    .font(.headline)
                    .foregroundStyle(.primary)
                Image(systemName: "chevron.down")
                    .font(.caption)
                    .foregroundStyle(.secondary)
            }
        }
        .accessibilityLabel("Select model provider")
    }
}
