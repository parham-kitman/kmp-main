import Foundation

import FactoryKit

enum AppDIContainer {
    static let shared = AppDIContainerImpl()
}

final class AppDIContainerImpl {
    @MainActor
    func makeAIModelsViewModel() -> AIModelsViewModel {
        return AIModelsViewModel(service: makeAIModelsService())
    }

    @MainActor
    func makeMCPServersViewModel() -> MCPServersViewModel {
        return MCPServersViewModel(service: makeMCPServersService())
    }

    @MainActor
    func makeSkillsViewModel() -> SkillsViewModel {
        return SkillsViewModel(service: makeSkillsService())
    }

    @MainActor
    func makeNewsViewModel() -> NewsViewModel {
        return NewsViewModel(service: makeNewsService())
    }

    @MainActor
    func makePlaygroundViewModel() -> PlaygroundViewModel {
        return PlaygroundViewModel(service: makePlaygroundService())
    }

    func makeAIModelsService() -> AIModelsServiceProtocol {
        return Container.shared.aiModelsService()
    }

    func makeMCPServersService() -> MCPServersServiceProtocol {
        return Container.shared.mcpServersService()
    }

    func makeSkillsService() -> SkillsServiceProtocol {
        return Container.shared.skillsService()
    }

    func makeNewsService() -> NewsServiceProtocol {
        return Container.shared.newsService()
    }

    func makePlaygroundService() -> PlaygroundServiceProtocol {
        return Container.shared.playgroundService()
    }
}

extension Container {
    var aiModelsService: Factory<AIModelsServiceProtocol> {
        self {
            SharedAIModelsService()
        }
        .singleton
    }

    var mcpServersService: Factory<MCPServersServiceProtocol> {
        self {
            SharedMCPServersService()
        }
        .singleton
    }

    var skillsService: Factory<SkillsServiceProtocol> {
        self {
            SharedSkillsService()
        }
        .singleton
    }

    var newsService: Factory<NewsServiceProtocol> {
        self {
            SharedNewsService()
        }
        .singleton
    }

    var playgroundService: Factory<PlaygroundServiceProtocol> {
        self {
            SharedPlaygroundService()
        }
        .singleton
    }
}
