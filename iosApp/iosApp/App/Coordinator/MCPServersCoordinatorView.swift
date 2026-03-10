import SwiftUI

struct MCPServersCoordinatorView: View {
    private let container: AppDIContainerImpl
    private let openURLHandler: (URL, AppLinkFeature) -> OpenURLAction.Result

    init(
        container: AppDIContainerImpl,
        openURLHandler: @escaping (URL, AppLinkFeature) -> OpenURLAction.Result
    ) {
        self.container = container
        self.openURLHandler = openURLHandler
    }

    var body: some View {
        NavigationStack {
            MCPServersView(viewModel: container.makeMCPServersViewModel())
                .background(DesignSystem.Colors.surface)
        }
        .environment(
            \.openURL,
            OpenURLAction { url in
                openURLHandler(url, .mcpServers)
            }
        )
    }
}
