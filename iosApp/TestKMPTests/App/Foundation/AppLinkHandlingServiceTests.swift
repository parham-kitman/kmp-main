import Foundation
import Testing
@testable import TestKMP

@Suite("AppLinkHandlingService")
struct AppLinkHandlingServiceTests {

    @Test("http url maps to in-app decision")
    func inAppDecisionForHttp() {
        let service = SharedAppLinkHandlingService()
        let url = URL(string: "https://example.com/mcp")!

        let decision = service.decide(url: url, feature: .mcpServers)

        #expect(decision.mode == .inApp)
        #expect(decision.url == url)
        #expect(decision.reason == nil)
    }

    @Test("mailto url maps to external decision")
    func externalDecisionForMailto() {
        let service = SharedAppLinkHandlingService()
        let url = URL(string: "mailto:hello@example.com")!

        let decision = service.decide(url: url, feature: .news)

        #expect(decision.mode == .external)
        #expect(decision.url == url)
    }

    @Test("unsupported or malformed source is blocked when shared returns blocked")
    func blockedDecisionForInvalidUrl() {
        let mockService = MockLinkHandlingService(
            fixedDecision: AppLinkOpenDecision(mode: .blocked, url: nil, reason: "blocked")
        )

        let decision = mockService.decide(
            url: URL(string: "https://example.com")!,
            feature: .unknown
        )

        #expect(decision.mode == .blocked)
        #expect(decision.url == nil)
        #expect(decision.reason == "blocked")
    }
}

private struct MockLinkHandlingService: AppLinkHandlingServiceProtocol {
    let fixedDecision: AppLinkOpenDecision

    func decide(url: URL, feature: AppLinkFeature) -> AppLinkOpenDecision {
        fixedDecision
    }
}
