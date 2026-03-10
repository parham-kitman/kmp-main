import Foundation
import Testing
@testable import TestKMP

@Suite("NewsViewModel")
@MainActor
struct NewsViewModelTests {

    @Test("loadArticles success populates list and clears error")
    func loadArticlesSuccess() async {
        let service = MockNewsService()
        let sut = NewsViewModel(service: service)

        await sut.loadArticles()

        #expect(sut.articles.isEmpty == false)
        #expect(sut.errorMessage == nil)
        #expect(sut.isLoading == false)
        #expect(service.loadArticlesCallCount == 1)
    }

    @Test("loadArticles failure clears list and sets error")
    func loadArticlesFailure() async {
        let service = MockNewsService()
        service.loadArticlesHandler = {
            throw MockNewsServiceError.forced("forced-news-load-error")
        }
        let sut = NewsViewModel(service: service)

        await sut.loadArticles()

        #expect(sut.articles.isEmpty)
        #expect(sut.errorMessage == "forced-news-load-error")
        #expect(sut.isLoading == false)
    }

    @Test("loadArticles cancellation does not set user-facing error")
    func loadArticlesCancellation() async {
        let service = MockNewsService()
        service.loadArticlesHandler = {
            throw CancellationError()
        }
        let sut = NewsViewModel(service: service)

        await sut.loadArticles()

        #expect(sut.articles.isEmpty)
        #expect(sut.errorMessage == nil)
        #expect(sut.isLoading == false)
    }

    @Test("onAppear loads only when list is empty")
    func onAppearLoadsOnlyOnceWhenDataExists() async {
        let service = MockNewsService()
        let sut = NewsViewModel(service: service)

        await sut.onAppear()
        await sut.onAppear()

        #expect(service.loadArticlesCallCount == 1)
    }
}
