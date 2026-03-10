# Platform Adapter Inventory

Date: 2026-02-19

Purpose: track shared contracts and platform implementations used by Challenge #1 and future pilots.

## Rules

- Contract interfaces are defined in shared common code.
- Android/iOS implementations stay in platform source sets or platform apps.
- `expect/actual` is used only when interface + DI wiring is not sufficient.

## Initial Inventory

| Capability | Shared Contract | Android Impl | iOS Impl | Status |
|---|---|---|---|---|
| Time | `ClockProvider` | Implemented (`System.currentTimeMillis`) | Implemented (`NSDate`) | Baseline done |
| Device info | `DeviceInfoProvider` | Implemented (`Build.VERSION`) | Implemented (`UIDevice`) | Baseline done |
| Key-value storage | `KeyValueStorage` | Implemented (`SharedPreferences`) | Implemented (`NSUserDefaults`) | Production baseline done |
| Connectivity | `ConnectivityProvider` | Implemented (`ConnectivityManager`) | Implemented (`NWPathMonitor`) | Production baseline done |

## Next Actions

1. Wire adapters through DI composition roots per platform.
2. Add contract tests for business-critical adapters.
3. Add lifecycle tests around connectivity monitor updates.
