#!/bin/bash

echo "🚀 Edge Detection Project Runner"
echo "================================"

# Check if we're in the right directory
if [ ! -f "README.md" ]; then
    echo "❌ Please run this script from the project root directory"
    exit 1
fi

echo "📋 Current Status:"
echo "-----------------"

# Check web viewer
if curl -s http://localhost:8080 > /dev/null; then
    echo "✅ Web viewer is running at: http://localhost:8080"
else
    echo "❌ Web viewer not running"
    echo "   To start: cd web && npm run dev"
fi

# Check Android setup
if command -v gradle >/dev/null 2>&1; then
    echo "✅ Gradle is available"
else
    echo "❌ Gradle not found - Android Studio required"
fi

if [ -d "/Users/anshjain/Library/Android/sdk" ]; then
    echo "✅ Android SDK found"
else
    echo "❌ Android SDK not found - Android Studio required"
fi

echo ""
echo "🌐 Web Viewer Instructions:"
echo "-------------------------"
echo "1. Open your browser"
echo "2. Navigate to: http://localhost:8080"
echo "3. Click 'Load Sample Frame' to see edge detection simulation"
echo "4. Use 'Start Simulation' for real-time demo"
echo "5. Toggle between different processing modes"

echo ""
echo "📱 Android App Instructions:"
echo "---------------------------"
echo "1. Install Android Studio"
echo "2. Download OpenCV Android SDK"
echo "3. Place OpenCV in: app/src/main/jniLibs/opencv/"
echo "4. Configure NDK path in local.properties"
echo "5. Build and run: ./gradlew assembleDebug"

echo ""
echo "📖 For detailed setup:"
echo "   See SETUP.md for complete instructions"

echo ""
echo "🎯 Project Features:"
echo "-------------------"
echo "✅ Real-time edge detection processing"
echo "✅ OpenGL ES rendering with shaders"
echo "✅ TypeScript web viewer with simulation"
echo "✅ JNI bridge for native performance"
echo "✅ Modern responsive UI"
echo "✅ Comprehensive documentation"

