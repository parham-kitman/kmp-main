import Foundation

enum PlaygroundWorkflow: String, CaseIterable, Identifiable {
    case text
    case image
    case video

    var id: String { rawValue }

    var title: String {
        switch self {
        case .text: return "Text Workflow"
        case .image: return "Image Workflow"
        case .video: return "Video Workflow"
        }
    }

    var systemImageName: String {
        switch self {
        case .text: return "text.bubble"
        case .image: return "photo"
        case .video: return "video"
        }
    }

    var helperSummary: String {
        switch self {
        case .text:
            return "Use this workflow to test prompts and compare text responses."
        case .image:
            return "Use this workflow to test image generation and visual prompt results."
        case .video:
            return "Use this workflow to test video generation and motion prompt results."
        }
    }

    var isAvailable: Bool {
        self == .text
    }
}

enum PlaygroundModelOption: String, CaseIterable, Identifiable {
    case appleFoundation = "Apple Foundation"

    var id: String { rawValue }
}
