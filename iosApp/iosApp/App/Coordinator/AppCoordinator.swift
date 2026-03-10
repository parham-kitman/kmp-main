import Foundation
import SwiftUI

enum AppTab: Hashable {
    case aiModels
    case mcpServers
    case skills
    case news
    case playground
}

enum AppURLHandlingResult {
    case inApp
    case external(URL)
    case blocked
}

@MainActor
final class AppCoordinator: ObservableObject {
    @Published var selectedTab: AppTab = .aiModels
    @Published var inAppBrowserRoute: InAppBrowserRoute?

    let container: AppDIContainerImpl
    private let linkHandlingService: AppLinkHandlingServiceProtocol

    init(
        container: AppDIContainerImpl = AppDIContainer.shared,
        linkHandlingService: AppLinkHandlingServiceProtocol = SharedAppLinkHandlingService()
    ) {
        self.container = container
        self.linkHandlingService = linkHandlingService
    }

    func decideOpenURL(_ url: URL, feature: AppLinkFeature = .unknown) -> AppURLHandlingResult {
        let decision = linkHandlingService.decide(url: url, feature: feature)
        switch decision.mode {
        case .inApp:
            guard let decisionURL = decision.url else { return .blocked }
            inAppBrowserRoute = InAppBrowserRoute(url: decisionURL)
            return .inApp
        case .external:
            guard let decisionURL = decision.url else { return .blocked }
            return .external(decisionURL)
        case .blocked:
            return .blocked
        }
    }

    func handleOpenURL(_ url: URL, feature: AppLinkFeature = .unknown) -> OpenURLAction.Result {
        switch decideOpenURL(url, feature: feature) {
        case .inApp:
            return .handled
        case .external(let decisionURL):
            return .systemAction(decisionURL)
        case .blocked:
            return .discarded
        }
    }
}
