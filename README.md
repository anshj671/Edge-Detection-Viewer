# Real-Time Edge Detection Viewer

Android + Native C++ (OpenCV) + OpenGL ES pipeline with a TypeScript web viewer. The Android app captures camera frames, processes them in C++ via JNI, and renders the result with OpenGL. The web viewer simulates/visualizes processed frames and shows stats.

## 🏗️ Architecture

```
flam/
├── app/                    # Android Java/Kotlin code
│   ├── src/main/java/     # Main application code
│   ├── src/main/jni/      # JNI bridge and OpenCV processing
│   └── src/main/res/      # Android resources
├── web/                   # TypeScript web viewer
│   ├── src/              # TypeScript source
│   ├── public/           # Static assets
│   └── dist/             # Built files
└── README.md             # This file
```

## 🔧 Tech Stack

- **Android SDK** (Java/Kotlin)
- **NDK** (Native Development Kit)
- **OpenGL ES 2.0+**
- **OpenCV** (C++)
- **JNI** (Java ↔ C++ communication)
- **TypeScript** (Web viewer)

## 🚀 Features (Android + Web)

### Android App
- 📸 CameraX preview with runtime camera permission flow
- 🔁 Real-time edge detection in C++ using OpenCV via JNI
- 🎨 OpenGL ES renderer for processed frames
- 📊 FPS counter and processing toggle (Raw vs Processed)

### Web Viewer
- 🌐 TypeScript-based single page app
- 🖼️ Canvas preview (raw/processed simulation)
- 📊 Stats panel: FPS, resolution, processing time, frame count
- 🔄 Simulation mode and sample frame loader

## 📦 Setup Instructions

### Prerequisites
- Android Studio with NDK support
- OpenCV for Android SDK
- Node.js and TypeScript compiler

### Android Setup
1. Clone the repository and open `flam/` in Android Studio.
2. Install SDK, NDK, and CMake via SDK Manager.
3. Create `local.properties` at repo root:
   ```
   sdk.dir=/Users/<you>/Library/Android/sdk
   ndk.dir=/Users/<you>/Library/Android/sdk/ndk/<version>
   ```
4. Download OpenCV for Android and place native libs under:
   `app/src/main/jniLibs/opencv/`
5. Build: `./gradlew assembleDebug` and run on device.

### Web Setup
1. `cd web && npm install`
2. Dev server: `npm run dev` then open `http://localhost:8080`
3. Or production build: `npm run build` and open `dist/index.html`

## 🧠 Architecture at a Glance

### Frame Processing Flow
1. CameraX provides frames to Java/Kotlin.
2. Frames cross JNI boundary into C++.
3. OpenCV performs edge detection (e.g., Canny).
4. Processed buffer returns to Java.
5. OpenGL ES renderer draws the frame to screen.
6. Web app can simulate or display frames and stats.

### JNI Communication
- Thin native bridge for frame processing
- Pinned/managed buffers for minimal copies
- Real-time friendly execution

## 📷 Screenshots

Below images are included under `docs/screenshots/`.

![Edge Mode](docs/screenshots/01_edge_mode.png)
![Raw Mode](docs/screenshots/02_raw_mode.png)
![Simulation Running](docs/screenshots/03_simulation_running.png)

## 📤 Assignment Submission Checklist

- Features implemented (Android + Web)
- Screenshots/GIFs in README (`docs/screenshots/...`)
- Setup instructions (SDK/NDK, OpenCV, npm)
- Architecture overview (JNI, frame flow, web)
- Valid, incremental commit history (no single "final commit")

