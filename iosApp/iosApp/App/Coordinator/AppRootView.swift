import SwiftUI

struct AppRootView: View {
    @StateObject private var coordinator: AppCoordinator

    @MainActor
    init(coordinator: AppCoordinator) {
        _coordinator = StateObject(wrappedValue: coordinator)
    }

    @MainActor
    init() {
        _coordinator = StateObject(wrappedValue: AppCoordinator())
    }

    var body: some View {
        TabView(selection: $coordinator.selectedTab) {
            AIModelsCoordinatorView(
                container: coordinator.container,
                openURLHandler: coordinator.handleOpenURL
            )
                .tabItem {
                    Label("AI Models", systemImage: "brain.head.profile")
                }
                .tag(AppTab.aiModels)

            MCPServersCoordinatorView(
                container: coordinator.container,
                openURLHandler: coordinator.handleOpenURL
            )
                .tabItem {
                    Label("MCP Servers", systemImage: "server.rack")
                }
                .tag(AppTab.mcpServers)

            SkillsCoordinatorView(
                container: coordinator.container,
                openURLHandler: coordinator.handleOpenURL
            )
                .tabItem {
                    Label("Skills", systemImage: "wand.and.stars")
                }
                .tag(AppTab.skills)

            NewsCoordinatorView(
                container: coordinator.container,
                openURLHandler: coordinator.handleOpenURL
            )
                .tabItem {
                    Label("News", systemImage: "newspaper")
                }
                .tag(AppTab.news)

            PlaygroundCoordinatorView(
                container: coordinator.container,
                openURLHandler: coordinator.handleOpenURL
            )
                .tabItem {
                    Label("Playground", systemImage: "bubble.left.and.text.bubble.right")
                }
                .tag(AppTab.playground)
        }
        .tint(DesignSystem.Colors.accent)
        .background(DesignSystem.Colors.surface)
        .environment(
            \.openURL,
            OpenURLAction { url in
                coordinator.handleOpenURL(url)
            }
        )
        .sheet(item: $coordinator.inAppBrowserRoute) { route in
            InAppBrowserView(url: route.url)
                .ignoresSafeArea()
        }
    }
}

#Preview {
    AppRootView()
}
