import Foundation
import Shared

final class SharedSkillsService: SkillsServiceProtocol {
    private let useCase: SkillsUseCase

    init(useCase: SkillsUseCase = Shared.SkillsUseCaseFactory().make()) {
        self.useCase = useCase
    }

    func loadSkills() async throws -> [SkillRow] {
        try await useCase.loadSkills()
        let state = useCase.state.value

        if let errorMessage = state.errorMessage, !errorMessage.isEmpty {
            throw NSError(domain: "SharedSkillsService", code: 1, userInfo: [NSLocalizedDescriptionKey: errorMessage])
        }

        return state.skills.map { skill in
            SkillRow(
                id: skill.id,
                name: skill.name,
                summary: skill.summary,
                category: skill.category,
                sourceLabel: skill.sourceLabel,
                isOfficial: skill.isOfficial
            )
        }
    }

    func loadSkillDetail(skillId: String) async throws -> SkillDetailRow {
        let detail = try await useCase.loadSkillDetail(skillId: skillId)
        return SkillDetailRow(
            id: detail.id,
            name: detail.name,
            summary: detail.summary,
            sourceLabel: detail.sourceLabel,
            isOfficial: detail.isOfficial,
            repositoryFullName: detail.repositoryFullName,
            skillFilePath: detail.skillFilePath,
            markdownBody: detail.markdownBody,
            references: detail.references.map {
                SkillReferenceRow(
                    title: $0.title,
                    url: $0.url
                )
            },
            headings: detail.headings
        )
    }
}
