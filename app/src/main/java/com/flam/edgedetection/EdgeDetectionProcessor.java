package com.flam.edgedetection;

import android.util.Log;

public class EdgeDetectionProcessor {
    private static final String TAG = "EdgeDetectionProcessor";
    
    // Load native library
    static {
        try {
            System.loadLibrary("edge_detection");
            Log.d(TAG, "Native library loaded successfully");
        } catch (UnsatisfiedLinkError e) {
            Log.e(TAG, "Failed to load native library", e);
        }
    }
    
    private boolean isInitialized = false;
    
    public EdgeDetectionProcessor() {
        initialize();
    }
    
    public byte[] processFrame(byte[] inputData, int width, int height) {
        if (!isInitialized) {
            Log.w(TAG, "Processor not initialized");
            return inputData;
        }
        
        try {
            // Call native method for edge detection
            return nativeProcessFrame(inputData, width, height);
        } catch (Exception e) {
            Log.e(TAG, "Error processing frame", e);
            return inputData;
        }
    }
    
    private void initialize() {
        try {
            isInitialized = nativeInitialize();
            Log.d(TAG, "Processor initialized: " + isInitialized);
        } catch (Exception e) {
            Log.e(TAG, "Failed to initialize processor", e);
            isInitialized = false;
        }
    }
    
    public void cleanup() {
        if (isInitialized) {
            nativeCleanup();
            isInitialized = false;
        }
    }
    
    // Native method declarations
    private native boolean nativeInitialize();
    private native byte[] nativeProcessFrame(byte[] inputData, int width, int height);
    private native void nativeCleanup();
}
