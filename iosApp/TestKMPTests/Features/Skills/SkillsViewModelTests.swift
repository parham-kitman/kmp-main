import Foundation
import Testing
@testable import TestKMP

@Suite("SkillsViewModel")
@MainActor
struct SkillsViewModelTests {

    @Test("loadSkills success populates list and clears error")
    func loadSkillsSuccess() async {
        let service = MockSkillsService()
        let sut = SkillsViewModel(service: service)

        await sut.loadSkills()

        #expect(sut.skills.isEmpty == false)
        #expect(sut.errorMessage == nil)
        #expect(sut.isLoading == false)
        #expect(service.loadSkillsCallCount == 1)
    }

    @Test("loadSkills failure clears list and sets error")
    func loadSkillsFailure() async {
        let service = MockSkillsService()
        service.loadSkillsHandler = {
            throw MockSkillsServiceError.forced("forced-skills-load-error")
        }
        let sut = SkillsViewModel(service: service)

        await sut.loadSkills()

        #expect(sut.skills.isEmpty)
        #expect(sut.errorMessage == "forced-skills-load-error")
        #expect(sut.isLoading == false)
    }

    @Test("loadSkills cancellation does not set user-facing error")
    func loadSkillsCancellation() async {
        let service = MockSkillsService()
        service.loadSkillsHandler = {
            throw CancellationError()
        }
        let sut = SkillsViewModel(service: service)

        await sut.loadSkills()

        #expect(sut.skills.isEmpty)
        #expect(sut.errorMessage == nil)
        #expect(sut.isLoading == false)
    }

    @Test("onAppear loads only when list is empty")
    func onAppearLoadsOnlyOnceWhenDataExists() async {
        let service = MockSkillsService()
        let sut = SkillsViewModel(service: service)

        await sut.onAppear()
        await sut.onAppear()

        #expect(service.loadSkillsCallCount == 1)
    }
}
