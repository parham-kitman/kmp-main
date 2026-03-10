# GenAI Hub v3 — Phase 1 Foundation Mapping (iOS → KMP)

This document maps the current iOS implementation to shared KMP contracts for Phase 1.

## Scope

Phase 1 establishes contracts only (no feature behavior migration yet):
- Network
- Secrets/config
- AI Models domain contracts
- Local inference contracts

UI remains native on both platforms.

## iOS Source of Truth (Read + Mapped)

- DI graph and composition: `GenAI Hub v3/GenAI Hub v3/Core/DependencyInjection/FactoryContainer.swift`
- Network transport: `GenAI Hub v3/GenAI Hub v3/Core/Network/URLSessionNetworkClient.swift`
- Network endpoint and error shape:
  - `GenAI Hub v3/GenAI Hub v3/Core/Network/APIEndpoint.swift`
  - `GenAI Hub v3/GenAI Hub v3/Core/Network/APIError.swift`
  - `GenAI Hub v3/GenAI Hub v3/Core/Network/NetworkClientProtocol.swift`
- Persistence bootstrap: `GenAI Hub v3/GenAI Hub v3/Core/Persistence/PersistenceController.swift`
- AI Models repository behavior: `GenAI Hub v3/GenAI Hub v3/Features/AIModels/Repositories/AIModelsRepository.swift`
- AI Models domain shape:
  - `GenAI Hub v3/GenAI Hub v3/Features/AIModels/Models/AIModel.swift`
  - `GenAI Hub v3/GenAI Hub v3/Features/AIModels/Models/AIModelDetail.swift`
  - `GenAI Hub v3/GenAI Hub v3/Features/AIModels/Models/AIModelCatalogSource.swift`
- Local inference contracts and implementation:
  - `GenAI Hub v3/GenAI Hub v3/Features/Playground/Services/LocalInferenceChatServiceProtocol.swift`
  - `GenAI Hub v3/GenAI Hub v3/Features/Playground/Services/FoundationModelsLocalInferenceChatService.swift`
  - `GenAI Hub v3/GenAI Hub v3/Features/Playground/Models/PlaygroundChatMessage.swift`
- Secrets source + diagnostics: `GenAI Hub v3/GenAI Hub v3/Shared/Utilities/AppSecrets.swift`

## KMP Contracts Added in Phase 1

- Network contracts:
  - `shared/src/commonMain/kotlin/com/example/testkmp/core/network/NetworkContracts.kt`
- Secrets/config contracts:
  - `shared/src/commonMain/kotlin/com/example/testkmp/core/config/AppSecretsContracts.kt`
- AI Models contracts:
  - `shared/src/commonMain/kotlin/com/example/testkmp/domain/aimodels/model/AIModelCatalogSource.kt`
  - `shared/src/commonMain/kotlin/com/example/testkmp/domain/aimodels/model/AIModel.kt`
  - `shared/src/commonMain/kotlin/com/example/testkmp/domain/aimodels/model/AIModelDetail.kt`
  - `shared/src/commonMain/kotlin/com/example/testkmp/domain/aimodels/model/AIModelQueryAndState.kt`
  - `shared/src/commonMain/kotlin/com/example/testkmp/domain/aimodels/usecase/AIModelsUseCase.kt`
  - `shared/src/commonMain/kotlin/com/example/testkmp/data/aimodels/repository/AIModelsRepository.kt`
  - `shared/src/commonMain/kotlin/com/example/testkmp/data/aimodels/datasource/AIModelsDataSources.kt`
- Local inference contracts:
  - `shared/src/commonMain/kotlin/com/example/testkmp/domain/playground/model/ModelAvailability.kt`
  - `shared/src/commonMain/kotlin/com/example/testkmp/domain/playground/model/LocalInferenceError.kt`
  - `shared/src/commonMain/kotlin/com/example/testkmp/domain/playground/usecase/PlaygroundChatUseCase.kt`
  - `shared/src/commonMain/kotlin/com/example/testkmp/data/playground/service/LocalInferenceService.kt`

## Phase 1 Adapter Hooks Implemented

- Network adapter entry points:
  - `shared/src/commonMain/kotlin/com/example/testkmp/core/network/PlatformNetworkClient.kt`
  - `shared/src/iosMain/kotlin/com/example/testkmp/core/network/PlatformNetworkClient.ios.kt`
  - `shared/src/androidMain/kotlin/com/example/testkmp/core/network/PlatformNetworkClient.android.kt`
- Secrets provider entry points:
  - `shared/src/commonMain/kotlin/com/example/testkmp/core/config/PlatformAppSecretsProvider.kt`
  - `shared/src/iosMain/kotlin/com/example/testkmp/core/config/PlatformAppSecretsProvider.ios.kt`
  - `shared/src/androidMain/kotlin/com/example/testkmp/core/config/PlatformAppSecretsProvider.android.kt`

Notes:
- Network adapters are explicit platform stubs in Phase 1 and intentionally fail fast until Phase 2 wiring.
- Secrets providers are implemented for iOS/Android via environment/config lookups.

## Boundary Decisions (Skill-aligned)

- Shared Kotlin owns contracts, domain models, and use-case APIs.
- Platform code owns implementations of:
  - `NetworkClient`
  - `AppSecretsProvider`
  - `LocalInferenceService`
  - persistence adapters/stores
- Native UI/ViewModel should consume shared use-cases (not repositories directly) as migration proceeds.

## Migration Follow-up (Phase 2 Entry)

1. Implement iOS adapters for new shared contracts, mapping from existing Swift services.
2. Introduce Kotlin AI Models use-case implementation backed by `AIModelsRepository`.
3. Bind iOS ViewModel to shared use-case via SKIE and verify behavior parity.
4. Add Android adapter stubs first, then full implementations in the next slice.

### Current status

- Shared AI Models use-case now uses a concrete shared repository pipeline for:
  - query normalization,
  - source routing (Hugging Face / Replicate),
  - replicate pagination/filter/dedupe,
  - detail resolution including replicate `owner/name` parsing.
- Platform data sources are still adapter hooks and will be wired in the next step.
