import Foundation

enum HFPipelineTag: String, CaseIterable, Identifiable {
    case anyToAny = "any-to-any"
    case audioTextToText = "audio-text-to-text"
    case documentQuestionAnswering = "document-question-answering"
    case visualDocumentRetrieval = "visual-document-retrieval"
    case imageTextToText = "image-text-to-text"
    case imageTextToImage = "image-text-to-image"
    case imageTextToVideo = "image-text-to-video"
    case videoTextToText = "video-text-to-text"
    case visualQuestionAnswering = "visual-question-answering"

    case featureExtraction = "feature-extraction"
    case fillMask = "fill-mask"
    case questionAnswering = "question-answering"
    case sentenceSimilarity = "sentence-similarity"
    case summarization = "summarization"
    case tableQuestionAnswering = "table-question-answering"
    case textClassification = "text-classification"
    case textGeneration = "text-generation"
    case textRanking = "text-ranking"
    case tokenClassification = "token-classification"
    case translation = "translation"
    case zeroShotClassification = "zero-shot-classification"

    case depthEstimation = "depth-estimation"
    case textToImage = "text-to-image"
    case textToVideo = "text-to-video"
    case unconditionalImageGeneration = "unconditional-image-generation"
    case imageFeatureExtraction = "image-feature-extraction"
    case imageSegmentation = "image-segmentation"
    case imageToImage = "image-to-image"
    case imageClassification = "image-classification"
    case objectDetection = "object-detection"
    case videoClassification = "video-classification"
    case zeroShotImageClassification = "zero-shot-image-classification"

    case audioClassification = "audio-classification"
    case audioToAudio = "audio-to-audio"
    case automaticSpeechRecognition = "automatic-speech-recognition"
    case textToSpeech = "text-to-speech"
    case textToSpeechLanguages = "text-to-speech-languages"
    case voiceActivityDetection = "voice-activity-detection"

    case tabularClassification = "tabular-classification"
    case tabularRegression = "tabular-regression"

    case reinforcementLearning = "reinforcement-learning"

    case unknown

    var id: String { rawValue }

    init(_ rawTag: String?) {
        guard let rawTag, let tag = HFPipelineTag(rawValue: rawTag.lowercased()) else {
            self = .unknown
            return
        }
        self = tag
    }

    var displayName: String {
        switch self {
        case .unknown:
            return "Unknown Task"
        default:
            return rawValue
                .split(separator: "-")
                .map { $0.capitalized }
                .joined(separator: " ")
        }
    }

    static var filterableCases: [HFPipelineTag] {
        allCases.filter { $0 != .unknown }
    }

    var iconName: String {
        switch self {
        case .anyToAny: return "arrow.triangle.branch"
        case .audioTextToText: return "waveform.and.magnifyingglass"
        case .documentQuestionAnswering: return "doc.text.magnifyingglass"
        case .visualDocumentRetrieval: return "doc.viewfinder"
        case .imageTextToText: return "photo.on.rectangle.angled"
        case .imageTextToImage: return "photo.badge.plus"
        case .imageTextToVideo: return "video.badge.plus"
        case .videoTextToText: return "video.and.waveform"
        case .visualQuestionAnswering: return "eye"
        case .featureExtraction: return "square.stack.3d.up"
        case .fillMask: return "text.cursor"
        case .questionAnswering: return "questionmark.bubble"
        case .sentenceSimilarity: return "text.quote"
        case .textGeneration: return "text.badge.plus"
        case .textClassification: return "textformat.abc"
        case .summarization: return "text.redaction"
        case .tableQuestionAnswering: return "tablecells.badge.ellipsis"
        case .textRanking: return "list.number"
        case .tokenClassification: return "tag"
        case .translation: return "globe"
        case .zeroShotClassification: return "scope"
        case .depthEstimation: return "ruler"
        case .textToImage: return "text.below.photo"
        case .textToVideo: return "text.below.photo.fill"
        case .unconditionalImageGeneration: return "wand.and.stars"
        case .imageFeatureExtraction: return "photo.stack"
        case .imageSegmentation: return "crop"
        case .imageToImage: return "rectangle.2.swap"
        case .imageClassification: return "photo"
        case .objectDetection: return "viewfinder"
        case .videoClassification: return "film"
        case .zeroShotImageClassification: return "scope"
        case .audioClassification: return "waveform"
        case .audioToAudio: return "waveform.path"
        case .automaticSpeechRecognition: return "mic"
        case .textToSpeech: return "character.bubble"
        case .textToSpeechLanguages: return "captions.bubble"
        case .voiceActivityDetection: return "waveform.badge.magnifyingglass"
        case .tabularClassification: return "tablecells"
        case .tabularRegression: return "chart.line.uptrend.xyaxis"
        case .reinforcementLearning: return "gamecontroller"
        case .unknown: return "questionmark.circle"
        }
    }
}
