import Foundation
import Shared

enum AppLinkOpenMode {
    case inApp
    case external
    case blocked
}

enum AppLinkFeature {
    case aiModels
    case mcpServers
    case skills
    case news
    case unknown
}

struct AppLinkOpenDecision {
    let mode: AppLinkOpenMode
    let url: URL?
    let reason: String?
}

protocol AppLinkHandlingServiceProtocol {
    func decide(url: URL, feature: AppLinkFeature) -> AppLinkOpenDecision
}

final class SharedAppLinkHandlingService: AppLinkHandlingServiceProtocol {
    private let useCase: LinkHandlingUseCase

    init(useCase: LinkHandlingUseCase = Shared.LinkHandlingUseCaseFactory().make()) {
        self.useCase = useCase
    }

    func decide(url: URL, feature: AppLinkFeature) -> AppLinkOpenDecision {
        let decision = useCase.decide(
            rawUrl: url.absoluteString,
            context: LinkOpenContext(feature: feature.toSharedFeature(), source: "ios")
        )

        let normalized = decision.normalizedUrl.flatMap(URL.init(string:))

        switch decision.mode {
        case .inApp:
            return AppLinkOpenDecision(mode: .inApp, url: normalized ?? url, reason: decision.reason)
        case .external:
            return AppLinkOpenDecision(mode: .external, url: normalized ?? url, reason: decision.reason)
        default:
            return AppLinkOpenDecision(mode: .blocked, url: nil, reason: decision.reason)
        }
    }
}

private extension AppLinkFeature {
    func toSharedFeature() -> LinkFeature {
        switch self {
        case .aiModels:
            return .aiModels
        case .mcpServers:
            return .mcpServers
        case .skills:
            return .skills
        case .news:
            return .news
        case .unknown:
            return .unknown
        }
    }
}
