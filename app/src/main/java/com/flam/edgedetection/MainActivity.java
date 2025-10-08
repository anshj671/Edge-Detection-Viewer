package com.flam.edgedetection;

import android.Manifest;
import android.content.pm.PackageManager;
import android.opengl.GLSurfaceView;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.camera.core.CameraSelector;
import androidx.camera.core.Preview;
import androidx.camera.lifecycle.ProcessCameraProvider;
import androidx.camera.view.PreviewView;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import com.google.common.util.concurrent.ListenableFuture;

import java.util.concurrent.ExecutionException;

public class MainActivity extends AppCompatActivity {
    private static final String TAG = "MainActivity";
    private static final int PERMISSION_REQUEST_CODE = 1001;
    
    private PreviewView previewView;
    private GLSurfaceView glSurfaceView;
    private TextView fpsTextView;
    private Button toggleButton;
    
    private CameraController cameraController;
    private OpenGLRenderer openGLRenderer;
    private EdgeDetectionProcessor edgeDetectionProcessor;
    
    private boolean isProcessingEnabled = true;
    private long lastFrameTime = 0;
    private int frameCount = 0;
    private float currentFPS = 0.0f;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        
        initializeViews();
        setupOpenGL();
        checkPermissions();
    }
    
    private void initializeViews() {
        previewView = findViewById(R.id.preview_view);
        glSurfaceView = findViewById(R.id.gl_surface_view);
        fpsTextView = findViewById(R.id.fps_text);
        toggleButton = findViewById(R.id.toggle_button);
        
        toggleButton.setOnClickListener(v -> toggleProcessingMode());
    }
    
    private void setupOpenGL() {
        // Initialize OpenGL renderer
        openGLRenderer = new OpenGLRenderer();
        glSurfaceView.setEGLContextClientVersion(2);
        glSurfaceView.setRenderer(openGLRenderer);
        glSurfaceView.setRenderMode(GLSurfaceView.RENDERMODE_CONTINUOUSLY);
    }
    
    private void checkPermissions() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) 
                != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, 
                new String[]{Manifest.permission.CAMERA}, 
                PERMISSION_REQUEST_CODE);
        } else {
            initializeCamera();
        }
    }
    
    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, 
                                         @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == PERMISSION_REQUEST_CODE) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                initializeCamera();
            } else {
                Toast.makeText(this, "Camera permission required", Toast.LENGTH_LONG).show();
                finish();
            }
        }
    }
    
    private void initializeCamera() {
        try {
            ListenableFuture<ProcessCameraProvider> cameraProviderFuture = 
                ProcessCameraProvider.getInstance(this);
            
            cameraProviderFuture.addListener(() -> {
                try {
                    ProcessCameraProvider cameraProvider = cameraProviderFuture.get();
                    
                    Preview preview = new Preview.Builder().build();
                    CameraSelector cameraSelector = CameraSelector.DEFAULT_BACK_CAMERA;
                    
                    cameraProvider.unbindAll();
                    cameraProvider.bindToLifecycle(this, cameraSelector, preview);
                    
                    preview.setSurfaceProvider(previewView.getSurfaceProvider());
                    
                    // Initialize camera controller and edge detection processor
                    cameraController = new CameraController(this, openGLRenderer);
                    edgeDetectionProcessor = new EdgeDetectionProcessor();
                    
                    // Start camera frame processing
                    startFrameProcessing();
                    
                } catch (ExecutionException | InterruptedException e) {
                    Log.e(TAG, "Error initializing camera", e);
                }
            }, ContextCompat.getMainExecutor(this));
            
        } catch (Exception e) {
            Log.e(TAG, "Error setting up camera", e);
        }
    }
    
    private void startFrameProcessing() {
        // Start the frame processing loop
        new Thread(() -> {
            while (!Thread.currentThread().isInterrupted()) {
                try {
                    // Process frames here
                    updateFPS();
                    Thread.sleep(16); // ~60 FPS
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    break;
                }
            }
        }).start();
    }
    
    private void updateFPS() {
        long currentTime = System.currentTimeMillis();
        frameCount++;
        
        if (currentTime - lastFrameTime >= 1000) {
            currentFPS = frameCount * 1000.0f / (currentTime - lastFrameTime);
            frameCount = 0;
            lastFrameTime = currentTime;
            
            runOnUiThread(() -> {
                fpsTextView.setText(String.format("FPS: %.1f", currentFPS));
            });
        }
    }
    
    private void toggleProcessingMode() {
        isProcessingEnabled = !isProcessingEnabled;
        toggleButton.setText(isProcessingEnabled ? "Show Raw" : "Show Processed");
        
        if (openGLRenderer != null) {
            openGLRenderer.setProcessingEnabled(isProcessingEnabled);
        }
    }
    
    @Override
    protected void onResume() {
        super.onResume();
        if (glSurfaceView != null) {
            glSurfaceView.onResume();
        }
    }
    
    @Override
    protected void onPause() {
        super.onPause();
        if (glSurfaceView != null) {
            glSurfaceView.onPause();
        }
    }
    
    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (edgeDetectionProcessor != null) {
            edgeDetectionProcessor.cleanup();
        }
    }
}
