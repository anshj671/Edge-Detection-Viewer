#include <jni.h>
#include <string>
#include <android/log.h>
#include "opencv_processor.h"

#define LOG_TAG "EdgeDetection"
#define LOGI(...) __android_log_print(ANDROID_LOG_INFO, LOG_TAG, __VA_ARGS__)
#define LOGE(...) __android_log_print(ANDROID_LOG_ERROR, LOG_TAG, __VA_ARGS__)

static OpenCVProcessor* processor = nullptr;

extern "C" JNIEXPORT jboolean JNICALL
Java_com_flam_edgedetection_EdgeDetectionProcessor_nativeInitialize(JNIEnv *env, jobject thiz) {
    LOGI("Initializing edge detection processor");
    
    try {
        if (processor == nullptr) {
            processor = new OpenCVProcessor();
            if (processor->initialize()) {
                LOGI("Processor initialized successfully");
                return JNI_TRUE;
            } else {
                LOGE("Failed to initialize processor");
                delete processor;
                processor = nullptr;
                return JNI_FALSE;
            }
        }
        return JNI_TRUE;
    } catch (const std::exception& e) {
        LOGE("Exception during initialization: %s", e.what());
        return JNI_FALSE;
    }
}

extern "C" JNIEXPORT jbyteArray JNICALL
Java_com_flam_edgedetection_EdgeDetectionProcessor_nativeProcessFrame(
    JNIEnv *env, jobject thiz, jbyteArray input_data, jint width, jint height) {
    
    if (processor == nullptr) {
        LOGE("Processor not initialized");
        return input_data;
    }
    
    try {
        // Get input data
        jbyte* input_bytes = env->GetByteArrayElements(input_data, nullptr);
        jsize input_length = env->GetArrayLength(input_data);
        
        // Process frame
        std::vector<uchar> processed_data = processor->processFrame(
            reinterpret_cast<uchar*>(input_bytes), input_length, width, height);
        
        // Release input data
        env->ReleaseByteArrayElements(input_data, input_bytes, JNI_ABORT);
        
        if (processed_data.empty()) {
            LOGE("Processing failed, returning original data");
            return input_data;
        }
        
        // Create output byte array
        jbyteArray output_array = env->NewByteArray(processed_data.size());
        env->SetByteArrayRegion(output_array, 0, processed_data.size(), 
                               reinterpret_cast<jbyte*>(processed_data.data()));
        
        LOGI("Frame processed successfully: %dx%d, %zu bytes", width, height, processed_data.size());
        return output_array;
        
    } catch (const std::exception& e) {
        LOGE("Exception during frame processing: %s", e.what());
        return input_data;
    }
}

extern "C" JNIEXPORT void JNICALL
Java_com_flam_edgedetection_EdgeDetectionProcessor_nativeCleanup(JNIEnv *env, jobject thiz) {
    LOGI("Cleaning up edge detection processor");
    
    if (processor != nullptr) {
        processor->cleanup();
        delete processor;
        processor = nullptr;
    }
}
