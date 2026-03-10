import SwiftUI

struct PlaygroundCoordinatorView: View {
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
            PlaygroundView(viewModel: container.makePlaygroundViewModel())
                .background(DesignSystem.Colors.surface)
        }
        .environment(
            \.openURL,
            OpenURLAction { url in
                openURLHandler(url, .unknown)
            }
        )
    }
}
