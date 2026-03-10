import SwiftUI

struct AIModelsTaskFilterMenu: View {
    @Binding var selectedPipelineTag: HFPipelineTag?

    var body: some View {
        Menu {
            Picker("Task", selection: $selectedPipelineTag) {
                Text("All Tasks")
                    .tag(Optional<HFPipelineTag>.none)

                ForEach(HFPipelineTag.filterableCases) { pipelineTag in
                    Label(pipelineTag.displayName, systemImage: pipelineTag.iconName)
                        .tag(Optional(pipelineTag))
                }
            }
        } label: {
            Image(systemName: selectedPipelineTag == nil ? "line.3.horizontal.decrease.circle" : "line.3.horizontal.decrease.circle.fill")
        }
        .accessibilityLabel("Filter by task")
    }
}
