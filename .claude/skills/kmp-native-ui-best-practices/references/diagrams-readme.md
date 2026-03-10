# KMP Architecture Diagrams README

## Runtime Flow

```mermaid
flowchart LR
  UI["Native UI (SwiftUI / Compose)"] --> VM["Platform ViewModel"]
  VM --> W["Optional Native Wrapper (adapter-only)"]
  VM --> U["Shared UseCase (commonMain)"]
  W --> U

  U --> RI["Repository Interface (domain)"]
  RI --> R["Repository Impl (data)"]
  R --> DS["Data Sources (remote/local)"]
  DS --> NET["Networking + Parsing"]
  DS --> DB["Persistence"]

  IOSA["iosMain actuals"] --> DS
  ANDA["androidMain actuals"] --> DS

  C["Coordinator (iOS MVVM-C)"] --> UI
  VM --> C
```

## Source Set and App Ownership

```mermaid
flowchart TB
  subgraph Shared["KMP shared/commonMain"]
    K1["core (infra)"]
    K2["feature domain (models + usecases + repo interfaces)"]
    K3["feature data (repo impl + datasource + mapper)"]
  end

  subgraph IOSShared["shared iosMain"]
    I1["Darwin engine / iOS driver / Keychain actuals"]
  end

  subgraph AndroidShared["shared androidMain"]
    A1["OkHttp engine / Android driver / secure storage actuals"]
  end

  subgraph IOSApp["iOS app (native)"]
    IV["SwiftUI Views"]
    IVM["ViewModels"]
    IW["Wrapper service (optional, thin)"]
    IC["Coordinator"]
  end

  subgraph AndroidApp["Android app (native)"]
    AV["Compose Views"]
    AVM["AAC ViewModels"]
  end

  IV --> IVM
  IVM --> IW
  IVM --> K2
  IW --> K2
  IVM --> IC

  AV --> AVM
  AVM --> K2

  K2 --> K3
  K3 --> K1
  I1 --> K3
  A1 --> K3
```
