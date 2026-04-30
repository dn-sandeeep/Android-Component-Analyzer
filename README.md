# Bugsmirror R&D Engineer Assessment - Solution

This repository contains the completed solution for the Android Advanced Component Analyzer & Visualization assessment.

## Project Architecture

The project is strictly organized into two Kotlin-based modules:

### 1. `:componentanalyzer` (AAR Library)
The core security engine and UI component library.
- **`ComponentAnalyzer` Interface**: Defines the public API for scanning and risk calculation.
- **`ComponentScanner`**: Implementation that uses `PackageManager` to identify exported components (Activities, Services, Receivers) lacking permission constraints.
- **System App Filtering**: Explicitly excludes system-installed applications to focus on user-installed potential vulnerabilities.
- **Reactive API**: Exposes results via `Flow<Result<List<VulnerableAppInfo>>>` for non-blocking, lifecycle-aware data streaming.
- **`RiskGaugeView`**: A custom UI component built from scratch using `Canvas` and `Paint`. It features:
    - Animated score updates using `ValueAnimator`.
    - Dynamic color coding (Low/Medium/High risk).
    - Proper `onMeasure` implementation for layout responsiveness.

### 2. `:samplehost` (Host Application)
A modern Android application demonstrating the integration of the `componentanalyzer` library.
- **MVVM Pattern**: Uses `MainViewModel` to manage UI state and survive configuration changes without memory leaks.
- **UI Interaction**:
    - **`RiskGaugeView`**: Integrated at the top to visualize the aggregate risk score.
    - **Expandable RecyclerView**: Lists vulnerable apps in expandable cards. Tapping a card reveals the specific exported components (Activities, Services, Receivers) that are vulnerable.
- **Permissions**: Correctly implements the `QUERY_ALL_PACKAGES` permission to handle Android 11+ Package Visibility constraints (Target SDK 36).

## Technical Requirements Met
- **Language**: 100% Kotlin.
- **Minimum SDK**: 26.
- **Target SDK**: 36.
- **Asynchronous Processing**: Heavy scanning operations run on `Dispatchers.IO` using Coroutines.
- **No 3rd-Party UI Libs**: The `RiskGaugeView` is implemented using pure Android `Canvas` and `Paint`.

## How to Run the Sample Host App
1. **Open** the project in Android Studio (Jellyfish or later recommended).
2. **Build** the project to ensure the `componentanalyzer` AAR is generated.
3. **Run** the `samplehost` module on a device or emulator (API 26+).
4. **Grant Permissions**: If prompted or required by the system, ensure the app can query packages (handled by the manifest).
5. **Start Scan**: Tap the "Start Scan" button to analyze the device.
6. **Interact**: Click on any app in the results list to expand its details and see specific vulnerable components.

---

## How to Use the AAR Library in Another Project

If an evaluator wants to extract the `componentanalyzer` library and test it inside a completely separate Android project, follow these steps:

### Step 1: Generate the AAR File
1. In this project's root directory, run the following command in the terminal to build the release AAR:
   ```bash
   ./gradlew :componentanalyzer:assembleRelease
   ```
2. The generated AAR file will be located at:
   `componentanalyzer/build/outputs/aar/componentanalyzer-release.aar`

### Step 2: Import into a New Project
1. Copy the `componentanalyzer-release.aar` file.
2. In your new Android Studio project, paste the file into the `app/libs/` directory (create the `libs` folder if it doesn't exist).

### Step 3: Configure Dependencies
Open your new project's `app/build.gradle.kts` (or `build.gradle`) file and add the following dependencies:
```kotlin
dependencies {
    // Import the local AAR file
    implementation(files("libs/componentanalyzer-release.aar"))
    
    // The library uses Kotlin Coroutines, so ensure they are included
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-core:1.8.0")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.8.0")
}
```
Sync the project with Gradle files.

### Step 4: Handle Android 11+ Package Visibility (Important!)
Because this library targets API 30+ and needs to query other installed apps, **the host application MUST declare the `QUERY_ALL_PACKAGES` permission**. 
Add this to your new project's `AndroidManifest.xml` inside the `<manifest>` tag, outside the `<application>` tag:
```xml
<uses-permission android:name="android.permission.QUERY_ALL_PACKAGES"
    tools:ignore="QueryAllPackagesPermission" />
```

### Step 5: Usage Example
You can now use the library's UI and Data components:

**In your Layout XML:**
```xml
<com.sandeep.componentanalyzer.ui.RiskGaugeView
    android:id="@+id/gaugeView"
    android:layout_width="200dp"
    android:layout_height="200dp" />
```

**In your Kotlin Code:**
```kotlin
val analyzer: ComponentAnalyzer = ComponentScanner(context)

// Start scan (Returns a Flow)
lifecycleScope.launch {
    analyzer.scanVulnerableComponents().collect { result ->
        result.onSuccess { apps ->
            // Use the list of VulnerableAppInfo
            val riskScore = analyzer.calculateRiskScore(apps)
            
            // Animate the custom view
            findViewById<RiskGaugeView>(R.id.gaugeView).setScore(riskScore)
        }
    }
}
```
