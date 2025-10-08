package com.flam.edgedetection;

import android.opengl.GLES20;
import android.opengl.GLSurfaceView;
import android.opengl.Matrix;
import android.util.Log;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.FloatBuffer;

import javax.microedition.khronos.egl.EGLConfig;
import javax.microedition.khronos.opengles.GL10;

public class OpenGLRenderer implements GLSurfaceView.Renderer {
    private static final String TAG = "OpenGLRenderer";
    
    // Vertex shader source
    private static final String VERTEX_SHADER_SOURCE =
        "uniform mat4 uMVPMatrix;\n" +
        "attribute vec4 aPosition;\n" +
        "attribute vec2 aTexCoord;\n" +
        "varying vec2 vTexCoord;\n" +
        "void main() {\n" +
        "  gl_Position = uMVPMatrix * aPosition;\n" +
        "  vTexCoord = aTexCoord;\n" +
        "}\n";
    
    // Fragment shader source
    private static final String FRAGMENT_SHADER_SOURCE =
        "precision mediump float;\n" +
        "uniform sampler2D uTexture;\n" +
        "uniform bool uProcessingEnabled;\n" +
        "varying vec2 vTexCoord;\n" +
        "void main() {\n" +
        "  vec4 color = texture2D(uTexture, vTexCoord);\n" +
        "  if (uProcessingEnabled) {\n" +
        "    // Apply edge detection effect\n" +
        "    float gray = dot(color.rgb, vec3(0.299, 0.587, 0.114));\n" +
        "    gl_FragColor = vec4(gray, gray, gray, color.a);\n" +
        "  } else {\n" +
        "    gl_FragColor = color;\n" +
        "  }\n" +
        "}\n";
    
    // Quad vertices (full screen)
    private static final float[] QUAD_VERTICES = {
        -1.0f, -1.0f, 0.0f,
         1.0f, -1.0f, 0.0f,
        -1.0f,  1.0f, 0.0f,
         1.0f,  1.0f, 0.0f
    };
    
    // Texture coordinates
    private static final float[] QUAD_TEXTURE_COORDS = {
        0.0f, 1.0f,
        1.0f, 1.0f,
        0.0f, 0.0f,
        1.0f, 0.0f
    };
    
    private FloatBuffer vertexBuffer;
    private FloatBuffer textureBuffer;
    
    private int program;
    private int positionHandle;
    private int textureHandle;
    private int textureCoordHandle;
    private int mvpMatrixHandle;
    private int processingEnabledHandle;
    
    private int textureId;
    private float[] mvpMatrix = new float[16];
    
    private int surfaceWidth = 1;
    private int surfaceHeight = 1;
    private boolean processingEnabled = true;
    
    @Override
    public void onSurfaceCreated(GL10 unused, EGLConfig config) {
        Log.d(TAG, "Surface created");
        
        // Set background color
        GLES20.glClearColor(0.0f, 0.0f, 0.0f, 1.0f);
        
        // Initialize vertex buffers
        initializeBuffers();
        
        // Create shader program
        createShaderProgram();
        
        // Generate texture
        generateTexture();
        
        // Initialize MVP matrix
        Matrix.setIdentityM(mvpMatrix, 0);
    }
    
    @Override
    public void onSurfaceChanged(GL10 unused, int width, int height) {
        Log.d(TAG, "Surface changed: " + width + "x" + height);
        
        GLES20.glViewport(0, 0, width, height);
        surfaceWidth = width;
        surfaceHeight = height;
        
        // Update MVP matrix for proper aspect ratio
        updateMVPMatrix();
    }
    
    @Override
    public void onDrawFrame(GL10 unused) {
        // Clear the screen
        GLES20.glClear(GLES20.GL_COLOR_BUFFER_BIT);
        
        // Use the shader program
        GLES20.glUseProgram(program);
        
        // Set MVP matrix
        GLES20.glUniformMatrix4fv(mvpMatrixHandle, 1, false, mvpMatrix, 0);
        
        // Set processing enabled flag
        GLES20.glUniform1i(processingEnabledHandle, processingEnabled ? 1 : 0);
        
        // Bind texture
        GLES20.glActiveTexture(GLES20.GL_TEXTURE0);
        GLES20.glBindTexture(GLES20.GL_TEXTURE_2D, textureId);
        GLES20.glUniform1i(textureHandle, 0);
        
        // Set vertex attributes
        GLES20.glEnableVertexAttribArray(positionHandle);
        GLES20.glVertexAttribPointer(positionHandle, 3, GLES20.GL_FLOAT, false, 0, vertexBuffer);
        
        GLES20.glEnableVertexAttribArray(textureCoordHandle);
        GLES20.glVertexAttribPointer(textureCoordHandle, 2, GLES20.GL_FLOAT, false, 0, textureBuffer);
        
        // Draw the quad
        GLES20.glDrawArrays(GLES20.GL_TRIANGLE_STRIP, 0, 4);
        
        // Disable vertex attributes
        GLES20.glDisableVertexAttribArray(positionHandle);
        GLES20.glDisableVertexAttribArray(textureCoordHandle);
    }
    
    private void initializeBuffers() {
        // Initialize vertex buffer
        ByteBuffer bb = ByteBuffer.allocateDirect(QUAD_VERTICES.length * 4);
        bb.order(ByteOrder.nativeOrder());
        vertexBuffer = bb.asFloatBuffer();
        vertexBuffer.put(QUAD_VERTICES);
        vertexBuffer.position(0);
        
        // Initialize texture coordinate buffer
        ByteBuffer tb = ByteBuffer.allocateDirect(QUAD_TEXTURE_COORDS.length * 4);
        tb.order(ByteOrder.nativeOrder());
        textureBuffer = tb.asFloatBuffer();
        textureBuffer.put(QUAD_TEXTURE_COORDS);
        textureBuffer.position(0);
    }
    
    private void createShaderProgram() {
        // Compile vertex shader
        int vertexShader = loadShader(GLES20.GL_VERTEX_SHADER, VERTEX_SHADER_SOURCE);
        
        // Compile fragment shader
        int fragmentShader = loadShader(GLES20.GL_FRAGMENT_SHADER, FRAGMENT_SHADER_SOURCE);
        
        // Create program
        program = GLES20.glCreateProgram();
        GLES20.glAttachShader(program, vertexShader);
        GLES20.glAttachShader(program, fragmentShader);
        GLES20.glLinkProgram(program);
        
        // Check linking status
        int[] linkStatus = new int[1];
        GLES20.glGetProgramiv(program, GLES20.GL_LINK_STATUS, linkStatus, 0);
        if (linkStatus[0] != GLES20.GL_TRUE) {
            Log.e(TAG, "Could not link program: " + GLES20.glGetProgramInfoLog(program));
            GLES20.glDeleteProgram(program);
            return;
        }
        
        // Get attribute and uniform locations
        positionHandle = GLES20.glGetAttribLocation(program, "aPosition");
        textureCoordHandle = GLES20.glGetAttribLocation(program, "aTexCoord");
        textureHandle = GLES20.glGetUniformLocation(program, "uTexture");
        mvpMatrixHandle = GLES20.glGetUniformLocation(program, "uMVPMatrix");
        processingEnabledHandle = GLES20.glGetUniformLocation(program, "uProcessingEnabled");
        
        Log.d(TAG, "Shader program created successfully");
    }
    
    private int loadShader(int type, String source) {
        int shader = GLES20.glCreateShader(type);
        GLES20.glShaderSource(shader, source);
        GLES20.glCompileShader(shader);
        
        // Check compilation status
        int[] compiled = new int[1];
        GLES20.glGetShaderiv(shader, GLES20.GL_COMPILE_STATUS, compiled, 0);
        if (compiled[0] == 0) {
            Log.e(TAG, "Could not compile shader: " + GLES20.glGetShaderInfoLog(shader));
            GLES20.glDeleteShader(shader);
            return 0;
        }
        
        return shader;
    }
    
    private void generateTexture() {
        int[] textures = new int[1];
        GLES20.glGenTextures(1, textures, 0);
        textureId = textures[0];
        
        GLES20.glBindTexture(GLES20.GL_TEXTURE_2D, textureId);
        GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_MIN_FILTER, GLES20.GL_LINEAR);
        GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_MAG_FILTER, GLES20.GL_LINEAR);
        GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_WRAP_S, GLES20.GL_CLAMP_TO_EDGE);
        GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_WRAP_T, GLES20.GL_CLAMP_TO_EDGE);
        
        Log.d(TAG, "Texture generated: " + textureId);
    }
    
    private void updateMVPMatrix() {
        // Create orthographic projection matrix
        float ratio = (float) surfaceWidth / surfaceHeight;
        Matrix.orthoM(mvpMatrix, 0, -ratio, ratio, -1.0f, 1.0f, -1.0f, 1.0f);
    }
    
    public void setSurfaceSize(int width, int height) {
        surfaceWidth = width;
        surfaceHeight = height;
        updateMVPMatrix();
    }
    
    public void setProcessingEnabled(boolean enabled) {
        processingEnabled = enabled;
    }
    
    public void updateTexture(byte[] data, int width, int height) {
        if (textureId != 0) {
            GLES20.glBindTexture(GLES20.GL_TEXTURE_2D, textureId);
            GLES20.glTexImage2D(GLES20.GL_TEXTURE_2D, 0, GLES20.GL_RGBA, 
                               width, height, 0, GLES20.GL_RGBA, GLES20.GL_UNSIGNED_BYTE, 
                               ByteBuffer.wrap(data));
        }
    }
    
    public void onFrameAvailable() {
        // This method can be called when a new frame is available
        // For now, we'll just trigger a redraw
        // In a real implementation, this would update the texture with new frame data
    }
}
