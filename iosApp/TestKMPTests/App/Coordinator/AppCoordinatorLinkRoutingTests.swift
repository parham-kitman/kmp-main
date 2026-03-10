import Foundation
import SwiftUI
import Testing
@testable import TestKMP

@Suite("AppCoordinator Link Routing")
@MainActor
struct AppCoordinatorLinkRoutingTests {

    @Test("in-app decision sets browser route and returns handled")
    func inAppDecisionSetsRoute() {
        let expectedURL = URL(string: "https://example.com/skills")!
        let coordinator = AppCoordinator(
            container: AppDIContainer.shared,
            linkHandlingService: MockLinkHandlingService(
                fixedDecision: AppLinkOpenDecision(mode: .inApp, url: expectedURL, reason: nil)
            )
        )

        let result = coordinator.decideOpenURL(expectedURL, feature: .skills)

        switch result {
        case .inApp:
            break
        default:
            Issue.record("Expected in-app result")
        }
        #expect(coordinator.inAppBrowserRoute?.url == expectedURL)
    }

    @Test("external decision returns system action and does not set route")
    func externalDecisionUsesSystemAction() {
        let expectedURL = URL(string: "https://example.com/news")!
        let coordinator = AppCoordinator(
            container: AppDIContainer.shared,
            linkHandlingService: MockLinkHandlingService(
                fixedDecision: AppLinkOpenDecision(mode: .external, url: expectedURL, reason: nil)
            )
        )

        let result = coordinator.decideOpenURL(expectedURL, feature: .news)

        #expect(coordinator.inAppBrowserRoute == nil)
        switch result {
        case .external(let routedURL):
            #expect(routedURL == expectedURL)
        default:
            Issue.record("Expected external result")
        }
    }

    @Test("blocked decision discards and does not set route")
    func blockedDecisionDiscards() {
        let inputURL = URL(string: "https://example.com/blocked")!
        let coordinator = AppCoordinator(
            container: AppDIContainer.shared,
            linkHandlingService: MockLinkHandlingService(
                fixedDecision: AppLinkOpenDecision(mode: .blocked, url: nil, reason: "blocked")
            )
        )

        let result = coordinator.decideOpenURL(inputURL, feature: .mcpServers)

        switch result {
        case .blocked:
            break
        default:
            Issue.record("Expected blocked result")
        }
        #expect(coordinator.inAppBrowserRoute == nil)
    }
}

private struct MockLinkHandlingService: AppLinkHandlingServiceProtocol {
    let fixedDecision: AppLinkOpenDecision

    func decide(url: URL, feature: AppLinkFeature) -> AppLinkOpenDecision {
        fixedDecision
    }
}
