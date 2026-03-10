import Foundation
@testable import TestKMP

enum MockSkillsServiceError: LocalizedError {
    case forced(String)

    var errorDescription: String? {
        switch self {
        case .forced(let message):
            return message
        }
    }
}

final class MockSkillsService: SkillsServiceProtocol {
    private(set) var loadSkillsCallCount = 0
    private(set) var loadSkillDetailCalls: [String] = []

    var loadSkillsHandler: (() async throws -> [SkillRow])?
    var loadSkillDetailHandler: ((String) async throws -> SkillDetailRow)?

    private let sampleSkills: [SkillRow]
    private let sampleDetailsById: [String: SkillDetailRow]

    init(
        sampleSkills: [SkillRow] = [
            SkillRow(
                id: "openai/skills:skills/writing/email/skill.md",
                name: "Email Writing",
                summary: "Writing",
                category: "Writing",
                sourceLabel: "Official",
                isOfficial: true
            ),
            SkillRow(
                id: "openclaw/openclaw:skills/dev/git/skill.md",
                name: "Git Workflow",
                summary: "Developer",
                category: "Developer",
                sourceLabel: "openclaw/openclaw",
                isOfficial: false
            ),
        ],
        sampleDetailsById: [String: SkillDetailRow] = [
            "openai/skills:skills/writing/email/skill.md": SkillDetailRow(
                id: "openai/skills:skills/writing/email/skill.md",
                name: "Email Writing",
                summary: "Draft concise and professional emails.",
                sourceLabel: "Official",
                isOfficial: true,
                repositoryFullName: "openai/skills",
                skillFilePath: "skills/writing/email/skill.md",
                markdownBody: "Use this skill when writing professional outbound emails.",
                references: [
                    SkillReferenceRow(title: "OpenAI Skills", url: "https://github.com/openai/skills"),
                ],
                headings: ["Instructions", "Examples"]
            ),
        ]
    ) {
        self.sampleSkills = sampleSkills
        self.sampleDetailsById = sampleDetailsById
    }

    func loadSkills() async throws -> [SkillRow] {
        loadSkillsCallCount += 1

        if let loadSkillsHandler {
            return try await loadSkillsHandler()
        }

        return sampleSkills
    }

    func loadSkillDetail(skillId: String) async throws -> SkillDetailRow {
        loadSkillDetailCalls.append(skillId)

        if let loadSkillDetailHandler {
            return try await loadSkillDetailHandler(skillId)
        }

        if let detail = sampleDetailsById[skillId] {
            return detail
        }

        return SkillDetailRow(
            id: skillId,
            name: "Unknown Skill",
            summary: "Unknown",
            sourceLabel: "Unknown",
            isOfficial: false,
            repositoryFullName: "unknown/unknown",
            skillFilePath: "skills/unknown/skill.md",
            markdownBody: "",
            references: [],
            headings: []
        )
    }
}
