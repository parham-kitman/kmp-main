import Foundation

struct SkillRow: Identifiable, Hashable {
    let id: String
    let name: String
    let summary: String
    let category: String
    let sourceLabel: String
    let isOfficial: Bool
}

struct SkillDetailRow: Hashable {
    let id: String
    let name: String
    let summary: String
    let sourceLabel: String
    let isOfficial: Bool
    let repositoryFullName: String
    let skillFilePath: String
    let markdownBody: String
    let references: [SkillReferenceRow]
    let headings: [String]
}

struct SkillReferenceRow: Hashable {
    let title: String
    let url: String
}
