import SwiftUI

struct AIModelsFilterSheet: View {
    let source: AIModelCatalogSource
    let selectedPipelineTag: HFPipelineTag?
    let selectedSortOption: AIModelSortOption
    let onApply: (HFPipelineTag?, AIModelSortOption) -> Void
    let onReset: () -> Void

    @Environment(\.dismiss) private var dismiss
    @State private var draftPipelineTag: HFPipelineTag?
    @State private var draftSortOption: AIModelSortOption

    init(
        source: AIModelCatalogSource,
        selectedPipelineTag: HFPipelineTag?,
        selectedSortOption: AIModelSortOption,
        onApply: @escaping (HFPipelineTag?, AIModelSortOption) -> Void,
        onReset: @escaping () -> Void
    ) {
        self.source = source
        self.selectedPipelineTag = selectedPipelineTag
        self.selectedSortOption = selectedSortOption
        self.onApply = onApply
        self.onReset = onReset
        _draftPipelineTag = State(initialValue: selectedPipelineTag)
        _draftSortOption = State(initialValue: selectedSortOption)
    }

    var body: some View {
        NavigationStack {
            Form {
                Section("Sort") {
                    Picker("Sort", selection: $draftSortOption) {
                        ForEach(AIModelSortOption.allCases) { option in
                            Text(option.title).tag(option)
                        }
                    }
                    .pickerStyle(.menu)
                }

                Section("Task") {
                    Picker("Task", selection: $draftPipelineTag) {
                        Text("All Tasks")
                            .tag(Optional<HFPipelineTag>.none)

                        ForEach(source.filterablePipelineTags) { pipelineTag in
                            Label(pipelineTag.displayName, systemImage: pipelineTag.iconName)
                                .tag(Optional(pipelineTag))
                        }
                    }
                    .pickerStyle(.menu)
                }
            }
            .navigationTitle("Filters")
            .navigationBarTitleDisplayMode(.inline)
            .toolbar {
                ToolbarItem(placement: .topBarLeading) {
                    Button("Reset") {
                        onReset()
                        dismiss()
                    }
                }
                ToolbarItem(placement: .topBarTrailing) {
                    Button("Apply") {
                        onApply(draftPipelineTag, draftSortOption)
                        dismiss()
                    }
                    .fontWeight(.semibold)
                }
            }
        }
        .onChange(of: source) { _, _ in
            if let current = draftPipelineTag, !source.filterablePipelineTags.contains(current) {
                draftPipelineTag = nil
            }
        }
    }
}
