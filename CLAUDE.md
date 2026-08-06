# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Build & Test Commands

```bash
# Full build (all flavors)
./gradlew assemble

# Build FOSS flavor only
./gradlew assembleFoss

# Build Play flavor only
./gradlew assemblePlay

# Install debug FOSS flavor on device
./gradlew installFossDebug

# Run all instrumented tests
./gradlew connectedAndroidTest

# Run a single instrumented test class
./gradlew connectedAndroidTest -Pandroid.testInstrumentationRunnerArguments.class=com.mantz_it.rfanalyzer.RationalResamplerTest

# Generate MkDocs documentation
mkdocs build --clean --no-directory-urls --site-dir build_site

# Run lint
./gradlew lint
```

## Project Architecture

**RF Analyzer** is an Android real-time spectrum analyzer for SDR hardware (HackRF, RTL-SDR, Airspy, Airspy HF+, HydraSDR, and IQ file playback).

### Tech Stack
- **Language**: Kotlin (primary) + Java (legacy sources)
- **UI**: Jetpack Compose + a custom `SurfaceView` (`AnalyzerSurface`) for the FFT/waterfall rendering, embedded via `AndroidView` interop
- **DI**: Dagger Hilt
- **Database**: Room (recordings, stations/bookmarks/bands) + Jetpack DataStore Preferences (app settings)
- **Navigation**: Navigation Compose
- **Build**: Gradle Kotlin DSL with version catalogs (`libs`)

### Product Flavors
Two flavors in the `distribution` dimension:
- **play**: Google Play release with in-app billing
- **foss**: FOSS release with donation dialog

BuildConfig flags: `IS_FOUNDATION`, `DONATION_DIALOG_ENABLED`

### Signal Processing Pipeline (Service-based, thread-oriented)
```
IQSourceInterface → Scheduler (Thread) → FftProcessor (Thread) + Demodulator (Thread) → AudioSink
```

All DSP processing runs on dedicated threads with `ArrayBlockingQueue` for sample passing — not coroutines. The `AnalyzerService` (foreground service) orchestrates the pipeline lifecycle.

- **IQSourceInterface**: Abstraction for all SDR hardware sources (HackrfSource, RtlsdrSource, AirspySource, AirspyHfSource, HydraSdrSource, FileIQSource)
- **Scheduler**: Thread that reads from source, forwards to FFT processing and demodulator. Handles channel frequency shifting (baseband conversion) and squelch.
- **FftProcessor**: Thread performing FFT via native DSP (`NativeDsp` JNI bridge). Writes waterfall buffer and FFT data to `FftProcessorData`.
- **Demodulator**: Thread implementing CW, AM, nFM, wFM, LSB, USB demodulation. Uses `ComplexFirFilter` and `RationalResampler`.
- **AudioSink**: `AudioTrack`-based output for demodulated audio.

### State Management Pattern
Central `AppStateRepository` (singleton) holds all app state as `State<T>` objects:
- **Setting<T>**: Persisted via DataStore Preferences (e.g., frequency, gain settings, UI prefs)
- **MutableState<T>**: Non-persisted runtime state (e.g., analyzer running flag, FFT processor data)
- **DerivedState<T>**: Read-only state computed from other states

Collect state changes in coroutines with `collectAppState()` extension function.

### UI Architecture

- `MainActivity` → NavHost → various screens
- **MainScreen**: Splits between `AnalyzerSurface` (custom SurfaceView) and a side drawer with tabs
- **Control Drawer tabs**: Source, Demodulation, Recording, Display, Settings, About
- Each tab has a corresponding *Actions data class (e.g., `SourceTabActions`) holding lambdas that the ViewModel wires up
- UI actions flow through `MainViewModel` via sealed class `UiAction` emitted on `SharedFlow`
- `AnalyzerSurfaceActions` connects touch gestures on the FFT view to ViewModel logic

### Key Packages

| Package | Contents |
|---|---|
| `analyzer` | AnalyzerService, Scheduler, FftProcessor, Demodulator, Resampler |
| `source` | IQSourceInterface + all SDR hardware implementations |
| `ui` | AnalyzerSurface (custom SurfaceView), MainActivity, MainViewModel, theme |
| `ui/composable` | All Compose UI components (tabs, sheets, dialogs) |
| `ui/screens` | Screen-level composables (MainScreen, RecordingsScreen, BookmarkManagerScreen, etc.) |
| `database` | AppStateRepository, Room DAOs, entities, StationRepository |
| `dsp` | ComplexFirFilter, RationalResampler, WindowFunctions |
| `network` | EiBi, POTA, SOTA station data fetchers |

### Bookmark/Station System
Stations and bands are organized into `BookmarkList`s. Stations have frequency, mode, bandwidth, and optional demodulation parameters. Online station providers (EiBi shortwave, POTA, SOTA) can be downloaded with auto-update support.

### Cross-module dependency note
Native DSP (`:nativedsp`), USB (`:libusb`), and hardware driver modules (`:libhackrf`, `:libairspy`, etc.) are included as Gradle subprojects with prebuilt/checked-in native libraries.