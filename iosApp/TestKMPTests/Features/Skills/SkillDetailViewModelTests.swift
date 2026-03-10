import Foundation
import Testing
@testable import TestKMP

@Suite("SkillDetailViewModel")
@MainActor
struct SkillDetailViewModelTests {

    @Test("loadDetail success populates detail and clears error")
    func loadDetailSuccess() async {
        let service = MockSkillsService()
        let sut = SkillDetailViewModel(
            skillId: "openai/skills:skills/writing/email/skill.md",
            service: service
        )

        await sut.loadDetail()

        #expect(sut.detail?.id == "openai/skills:skills/writing/email/skill.md")
        #expect(sut.errorMessage == nil)
        #expect(sut.isLoading == false)
        #expect(service.loadSkillDetailCalls.count == 1)
    }

    @Test("loadDetail failure clears detail and sets error")
    func loadDetailFailure() async {
        let service = MockSkillsService()
        service.loadSkillDetailHandler = { _ in
            throw MockSkillsServiceError.forced("forced-skill-detail-error")
        }
        let sut = SkillDetailViewModel(
            skillId: "openai/skills:skills/writing/email/skill.md",
            service: service
        )

        await sut.loadDetail()

        #expect(sut.detail == nil)
        #expect(sut.errorMessage == "forced-skill-detail-error")
        #expect(sut.isLoading == false)
    }

    @Test("loadDetail cancellation does not set user-facing error")
    func loadDetailCancellation() async {
        let service = MockSkillsService()
        service.loadSkillDetailHandler = { _ in
            throw CancellationError()
        }
        let sut = SkillDetailViewModel(
            skillId: "openai/skills:skills/writing/email/skill.md",
            service: service
        )

        await sut.loadDetail()

        #expect(sut.detail == nil)
        #expect(sut.errorMessage == nil)
        #expect(sut.isLoading == false)
    }

    @Test("onAppear loads only when detail is missing")
    func onAppearLoadsOnlyOnceWhenDetailExists() async {
        let service = MockSkillsService()
        let sut = SkillDetailViewModel(
            skillId: "openai/skills:skills/writing/email/skill.md",
            service: service
        )

        await sut.onAppear()
        await sut.onAppear()

        #expect(service.loadSkillDetailCalls.count == 1)
    }
}
