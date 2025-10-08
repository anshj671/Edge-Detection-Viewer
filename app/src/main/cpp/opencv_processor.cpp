#include "opencv_processor.h"
#include <android/log.h>

#define LOG_TAG "OpenCVProcessor"
#define LOGI(...) __android_log_print(ANDROID_LOG_INFO, LOG_TAG, __VA_ARGS__)
#define LOGE(...) __android_log_print(ANDROID_LOG_ERROR, LOG_TAG, __VA_ARGS__)

OpenCVProcessor::OpenCVProcessor() 
    : isInitialized(false)
    , cannyLowThreshold(50.0)
    , cannyHighThreshold(150.0)
    , cannyApertureSize(3)
    , cannyL2gradient(false) {
}

OpenCVProcessor::~OpenCVProcessor() {
    cleanup();
}

bool OpenCVProcessor::initialize() {
    try {
        LOGI("Initializing OpenCV processor");
        
        // Initialize OpenCV (if needed)
        // OpenCV should be initialized when the library is loaded
        
        isInitialized = true;
        LOGI("OpenCV processor initialized successfully");
        return true;
        
    } catch (const cv::Exception& e) {
        LOGE("OpenCV exception during initialization: %s", e.what());
        return false;
    } catch (const std::exception& e) {
        LOGE("Standard exception during initialization: %s", e.what());
        return false;
    }
}

void OpenCVProcessor::cleanup() {
    if (isInitialized) {
        LOGI("Cleaning up OpenCV processor");
        isInitialized = false;
    }
}

std::vector<uchar> OpenCVProcessor::processFrame(uchar* inputData, int dataLength, int width, int height) {
    if (!isInitialized || inputData == nullptr) {
        LOGE("Processor not initialized or invalid input data");
        return std::vector<uchar>();
    }
    
    try {
        // Convert byte array to OpenCV Mat
        cv::Mat inputMat = bytesToMat(inputData, dataLength, width, height);
        if (inputMat.empty()) {
            LOGE("Failed to create Mat from input data");
            return std::vector<uchar>();
        }
        
        // Apply edge detection
        cv::Mat processedMat = applyCannyEdgeDetection(inputMat);
        
        // Convert back to byte array
        std::vector<uchar> result = matToBytes(processedMat);
        
        LOGI("Frame processed: %dx%d -> %dx%d, %zu bytes", 
             width, height, processedMat.cols, processedMat.rows, result.size());
        
        return result;
        
    } catch (const cv::Exception& e) {
        LOGE("OpenCV exception during processing: %s", e.what());
        return std::vector<uchar>();
    } catch (const std::exception& e) {
        LOGE("Standard exception during processing: %s", e.what());
        return std::vector<uchar>();
    }
}

cv::Mat OpenCVProcessor::bytesToMat(uchar* data, int length, int width, int height) {
    try {
        // Assume input is in RGBA format (4 bytes per pixel)
        int expectedLength = width * height * 4;
        if (length != expectedLength) {
            LOGE("Invalid data length: expected %d, got %d", expectedLength, length);
            return cv::Mat();
        }
        
        // Create Mat from byte array (RGBA format)
        cv::Mat mat(height, width, CV_8UC4, data);
        
        // Convert RGBA to BGR for OpenCV processing
        cv::Mat bgrMat;
        cv::cvtColor(mat, bgrMat, cv::COLOR_RGBA2BGR);
        
        return bgrMat;
        
    } catch (const cv::Exception& e) {
        LOGE("OpenCV exception in bytesToMat: %s", e.what());
        return cv::Mat();
    }
}

std::vector<uchar> OpenCVProcessor::matToBytes(const cv::Mat& mat) {
    try {
        if (mat.empty()) {
            LOGE("Empty Mat provided to matToBytes");
            return std::vector<uchar>();
        }
        
        // Convert BGR back to RGBA
        cv::Mat rgbaMat;
        if (mat.channels() == 1) {
            // Grayscale to RGBA
            cv::cvtColor(mat, rgbaMat, cv::COLOR_GRAY2RGBA);
        } else {
            // BGR to RGBA
            cv::cvtColor(mat, rgbaMat, cv::COLOR_BGR2RGBA);
        }
        
        // Convert Mat to vector of bytes
        std::vector<uchar> result;
        if (rgbaMat.isContinuous()) {
            result.assign(rgbaMat.data, rgbaMat.data + rgbaMat.total() * rgbaMat.elemSize());
        } else {
            LOGE("Mat is not continuous");
            return std::vector<uchar>();
        }
        
        return result;
        
    } catch (const cv::Exception& e) {
        LOGE("OpenCV exception in matToBytes: %s", e.what());
        return std::vector<uchar>();
    }
}

cv::Mat OpenCVProcessor::applyCannyEdgeDetection(const cv::Mat& input) {
    try {
        cv::Mat gray, edges;
        
        // Convert to grayscale if needed
        if (input.channels() > 1) {
            cv::cvtColor(input, gray, cv::COLOR_BGR2GRAY);
        } else {
            gray = input.clone();
        }
        
        // Apply Gaussian blur to reduce noise
        cv::Mat blurred;
        cv::GaussianBlur(gray, blurred, cv::Size(5, 5), 0);
        
        // Apply Canny edge detection
        cv::Canny(blurred, edges, cannyLowThreshold, cannyHighThreshold, 
                 cannyApertureSize, cannyL2gradient);
        
        // Convert back to 3-channel for display
        cv::Mat result;
        cv::cvtColor(edges, result, cv::COLOR_GRAY2BGR);
        
        return result;
        
    } catch (const cv::Exception& e) {
        LOGE("OpenCV exception in applyCannyEdgeDetection: %s", e.what());
        return input.clone();
    }
}

cv::Mat OpenCVProcessor::applyGrayscaleFilter(const cv::Mat& input) {
    try {
        cv::Mat gray;
        if (input.channels() > 1) {
            cv::cvtColor(input, gray, cv::COLOR_BGR2GRAY);
            cv::cvtColor(gray, gray, cv::COLOR_GRAY2BGR);
            return gray;
        }
        return input.clone();
        
    } catch (const cv::Exception& e) {
        LOGE("OpenCV exception in applyGrayscaleFilter: %s", e.what());
        return input.clone();
    }
}
