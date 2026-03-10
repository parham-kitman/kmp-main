import Foundation

@MainActor
final class SkillDetailViewModel: ObservableObject {
    @Published private(set) var detail: SkillDetailRow?
    @Published private(set) var isLoading = false
    @Published private(set) var errorMessage: String?

    private let skillId: String
    private let service: SkillsServiceProtocol

    init(skillId: String, service: SkillsServiceProtocol) {
        self.skillId = skillId
        self.service = service
    }

    func onAppear() async {
        guard detail == nil else { return }
        await loadDetail()
    }

    func loadDetail() async {
        isLoading = true
        errorMessage = nil
        defer { isLoading = false }

        do {
            detail = try await service.loadSkillDetail(skillId: skillId)
        } catch {
            if isCancellation(error) { return }
            detail = nil
            errorMessage = error.localizedDescription
        }
    }

    private func isCancellation(_ error: Error) -> Bool {
        if error is CancellationError { return true }
        return error.localizedDescription.lowercased().contains("cancel")
    }
}
