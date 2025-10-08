package com.flam.edgedetection;

import android.content.Context;
import android.graphics.SurfaceTexture;
import android.util.Log;
import android.view.TextureView;

public class CameraController implements TextureView.SurfaceTextureListener {
    private static final String TAG = "CameraController";
    
    private Context context;
    private OpenGLRenderer openGLRenderer;
    private EdgeDetectionProcessor edgeDetectionProcessor;
    
    public CameraController(Context context, OpenGLRenderer renderer) {
        this.context = context;
        this.openGLRenderer = renderer;
        this.edgeDetectionProcessor = new EdgeDetectionProcessor();
    }
    
    @Override
    public void onSurfaceTextureAvailable(SurfaceTexture surface, int width, int height) {
        Log.d(TAG, "Surface texture available: " + width + "x" + height);
        
        // Initialize OpenGL renderer with surface dimensions
        if (openGLRenderer != null) {
            openGLRenderer.setSurfaceSize(width, height);
        }
    }
    
    @Override
    public void onSurfaceTextureSizeChanged(SurfaceTexture surface, int width, int height) {
        Log.d(TAG, "Surface texture size changed: " + width + "x" + height);
        
        if (openGLRenderer != null) {
            openGLRenderer.setSurfaceSize(width, height);
        }
    }
    
    @Override
    public boolean onSurfaceTextureDestroyed(SurfaceTexture surface) {
        Log.d(TAG, "Surface texture destroyed");
        return true;
    }
    
    @Override
    public void onSurfaceTextureUpdated(SurfaceTexture surface) {
        // This is called when a new camera frame is available
        // We can process the frame here if needed
        
        // For now, we'll let the OpenGL renderer handle the frame processing
        if (openGLRenderer != null) {
            openGLRenderer.onFrameAvailable();
        }
    }
    
    public void processFrame(byte[] frameData, int width, int height) {
        if (edgeDetectionProcessor != null) {
            // Process frame through OpenCV (JNI call)
            byte[] processedData = edgeDetectionProcessor.processFrame(frameData, width, height);
            
            if (processedData != null && openGLRenderer != null) {
                // Send processed frame to OpenGL renderer
                openGLRenderer.updateTexture(processedData, width, height);
            }
        }
    }
    
    public void cleanup() {
        if (edgeDetectionProcessor != null) {
            edgeDetectionProcessor.cleanup();
        }
    }
}
