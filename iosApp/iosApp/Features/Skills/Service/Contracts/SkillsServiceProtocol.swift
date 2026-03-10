import Foundation

protocol SkillsServiceProtocol {
    func loadSkills() async throws -> [SkillRow]
    func loadSkillDetail(skillId: String) async throws -> SkillDetailRow
}
