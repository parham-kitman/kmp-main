import Foundation

enum AIModelCatalogSource: String, CaseIterable, Identifiable {
    case huggingFace
    case replicate

    var id: String { rawValue }

    var title: String {
        switch self {
        case .huggingFace:
            return "Hugging Face"
        case .replicate:
            return "Replicate"
        }
    }

    var filterablePipelineTags: [HFPipelineTag] {
        switch self {
        case .huggingFace:
            return HFPipelineTag.filterableCases
        case .replicate:
            return [
                .textGeneration,
                .textToImage,
                .imageToImage,
                .textToVideo,
                .automaticSpeechRecognition,
                .textToSpeech,
                .imageSegmentation,
                .objectDetection,
                .videoClassification,
            ]
        }
    }
}
