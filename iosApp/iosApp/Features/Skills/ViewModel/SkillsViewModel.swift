import Foundation

@MainActor
final class SkillsViewModel: ObservableObject {
    @Published private(set) var skills: [SkillRow] = []
    @Published private(set) var isLoading = false
    @Published private(set) var errorMessage: String?

    private let service: SkillsServiceProtocol

    init(service: SkillsServiceProtocol) {
        self.service = service
    }

    func onAppear() async {
        guard skills.isEmpty else { return }
        await loadSkills()
    }

    func loadSkills() async {
        isLoading = true
        errorMessage = nil
        defer { isLoading = false }

        do {
            skills = try await service.loadSkills()
        } catch {
            if isCancellation(error) { return }
            skills = []
            errorMessage = error.localizedDescription
        }
    }

    func makeDetailViewModel(skillId: String) -> SkillDetailViewModel {
        SkillDetailViewModel(skillId: skillId, service: service)
    }

    private func isCancellation(_ error: Error) -> Bool {
        if error is CancellationError { return true }
        return error.localizedDescription.lowercased().contains("cancel")
    }
}
