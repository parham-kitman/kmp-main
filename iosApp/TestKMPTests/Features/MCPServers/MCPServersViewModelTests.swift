import Foundation
import Testing
@testable import TestKMP

@Suite("MCPServersViewModel")
@MainActor
struct MCPServersViewModelTests {

    @Test("loadServers success populates list and clears error")
    func loadServersSuccess() async {
        let service = MockMCPServersService()
        let sut = MCPServersViewModel(service: service)

        await sut.loadServers()

        #expect(sut.servers.isEmpty == false)
        #expect(sut.errorMessage == nil)
        #expect(sut.isLoading == false)
        #expect(service.loadServersCallCount == 1)
    }

    @Test("loadServers failure clears list and sets error")
    func loadServersFailure() async {
        let service = MockMCPServersService()
        service.loadServersHandler = {
            throw MockMCPServersServiceError.forced("forced-mcp-load-error")
        }
        let sut = MCPServersViewModel(service: service)

        await sut.loadServers()

        #expect(sut.servers.isEmpty)
        #expect(sut.errorMessage == "forced-mcp-load-error")
        #expect(sut.isLoading == false)
    }

    @Test("loadServers cancellation does not set user-facing error")
    func loadServersCancellation() async {
        let service = MockMCPServersService()
        service.loadServersHandler = {
            throw CancellationError()
        }
        let sut = MCPServersViewModel(service: service)

        await sut.loadServers()

        #expect(sut.servers.isEmpty)
        #expect(sut.errorMessage == nil)
        #expect(sut.isLoading == false)
    }

    @Test("onAppear loads only when list is empty")
    func onAppearLoadsOnlyOnceWhenDataExists() async {
        let service = MockMCPServersService()
        let sut = MCPServersViewModel(service: service)

        await sut.onAppear()
        await sut.onAppear()

        #expect(service.loadServersCallCount == 1)
    }
}
