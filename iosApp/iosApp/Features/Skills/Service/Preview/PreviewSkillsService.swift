import Foundation

#if DEBUG
struct PreviewSkillsService: SkillsServiceProtocol {
    func loadSkills() async throws -> [SkillRow] {
        [
            SkillRow(
                id: "openai/skills:skills/writing/email/skill.md",
                name: "Email Writing",
                summary: "Writing",
                category: "Writing",
                sourceLabel: "Official",
                isOfficial: true
            )
        ]
    }

    func loadSkillDetail(skillId: String) async throws -> SkillDetailRow {
        SkillDetailRow(
            id: skillId,
            name: "Email Writing",
            summary: "Draft concise and professional emails.",
            sourceLabel: "Official",
            isOfficial: true,
            repositoryFullName: "openai/skills",
            skillFilePath: "skills/writing/email/skill.md",
            markdownBody: "Use this skill when writing professional outbound emails.",
            references: [
                SkillReferenceRow(title: "OpenAI Skills", url: "https://github.com/openai/skills")
            ],
            headings: ["Instructions", "Examples"]
        )
    }
}
#endif
