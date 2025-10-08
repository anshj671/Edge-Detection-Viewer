# Setup Instructions

This document provides detailed setup instructions for the Real-Time Edge Detection Viewer project.

## Prerequisites

### Android Development
- **Android Studio** (latest stable version)
- **Android SDK** (API level 24 or higher)
- **NDK** (Native Development Kit) version 25 or higher
- **OpenCV for Android** SDK
- **Gradle** (included with Android Studio)

### Web Development
- **Node.js** (version 16 or higher)
- **npm** (included with Node.js)
- **TypeScript** (installed via npm)

### Hardware Requirements
- Android device with camera support (API level 24+)
- USB debugging enabled
- Minimum 2GB RAM for development

## Android Setup

### 1. Clone and Open Project
```bash
git clone <repository-url>
cd flam
```

Open the project in Android Studio:
- File → Open → Select the `flam` directory

### 2. Configure NDK Path
Add to `local.properties` (create if doesn't exist):
```properties
sdk.dir=/path/to/android/sdk
ndk.dir=/path/to/android/sdk/ndk/25.2.9519653
```

### 3. Install OpenCV for Android
1. Download OpenCV Android SDK from [OpenCV.org](https://opencv.org/releases/)
2. Extract to `app/src/main/jniLibs/opencv/`
3. Structure should be:
   ```
   app/src/main/jniLibs/opencv/
   ├── lib/
   │   ├── arm64-v8a/
   │   └── armeabi-v7a/
   └── include/
       └── opencv2/
   ```

### 4. Build Configuration
The project uses CMake for native builds. Ensure:
- NDK is properly configured
- CMake is available (included with NDK)
- Build tools version 34.0.0 or higher

### 5. Device Setup
1. Enable Developer Options on Android device
2. Enable USB Debugging
3. Connect device via USB
4. Verify device is recognized: `adb devices`

### 6. Build and Run
```bash
./gradlew assembleDebug
./gradlew installDebug
```

Or use Android Studio:
- Build → Make Project
- Run → Run 'app'

## Web Setup

### 1. Navigate to Web Directory
```bash
cd web
```

### 2. Install Dependencies
```bash
npm install
```

### 3. Build TypeScript
```bash
npm run build
```

### 4. Run Development Server
```bash
npm run dev
```

The web viewer will be available at `http://localhost:8080`

### 5. Production Build
```bash
npm run build
```

Static files will be generated in the `dist/` directory.

## Troubleshooting

### Common Android Issues

#### NDK Not Found
- Verify NDK path in `local.properties`
- Check NDK version compatibility
- Ensure CMake is installed

#### OpenCV Library Not Found
- Verify OpenCV SDK is properly extracted
- Check library paths in `CMakeLists.txt`
- Ensure ABI compatibility (arm64-v8a, armeabi-v7a)

#### Camera Permission Denied
- Grant camera permission in device settings
- Check `AndroidManifest.xml` permissions
- Verify permission request code

#### Build Failures
- Clean project: `./gradlew clean`
- Invalidate caches in Android Studio
- Check Gradle and plugin versions

### Common Web Issues

#### TypeScript Compilation Errors
- Check TypeScript version: `tsc --version`
- Verify `tsconfig.json` configuration
- Ensure all dependencies are installed

#### Browser Compatibility
- Use modern browsers (Chrome, Firefox, Safari, Edge)
- Enable JavaScript
- Check console for errors

#### Canvas Not Displaying
- Verify canvas element exists
- Check browser canvas support
- Inspect console for rendering errors

## Development Workflow

### Android Development
1. Make changes to Java/Kotlin code
2. Modify native C++ code if needed
3. Rebuild and test on device
4. Use Android Studio debugger for troubleshooting

### Web Development
1. Modify TypeScript source in `src/`
2. Run `npm run watch` for automatic compilation
3. Test in browser with live reload
4. Use browser dev tools for debugging

### Integration Testing
1. Run Android app and capture frames
2. Process frames through OpenCV
3. Verify OpenGL rendering
4. Test web viewer with sample data

## Performance Optimization

### Android
- Use hardware acceleration for OpenGL
- Optimize OpenCV processing parameters
- Implement frame skipping for better performance
- Use appropriate image formats and sizes

### Web
- Optimize canvas rendering
- Implement frame rate limiting
- Use efficient data structures
- Minimize DOM updates

## Security Considerations

- Camera permissions are properly requested
- No sensitive data stored locally
- Web viewer runs in sandboxed environment
- Native code follows Android security best practices

## Support

For issues and questions:
1. Check this setup guide
2. Review error logs in Android Studio
3. Check browser console for web issues
4. Verify all prerequisites are met
5. Test on different devices/browsers
