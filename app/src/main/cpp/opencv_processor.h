#ifndef OPENCV_PROCESSOR_H
#define OPENCV_PROCESSOR_H

#include <opencv2/opencv.hpp>
#include <vector>
#include <memory>

class OpenCVProcessor {
public:
    OpenCVProcessor();
    ~OpenCVProcessor();
    
    bool initialize();
    void cleanup();
    
    std::vector<uchar> processFrame(uchar* inputData, int dataLength, int width, int height);
    
private:
    bool isInitialized;
    
    // OpenCV processing parameters
    double cannyLowThreshold;
    double cannyHighThreshold;
    int cannyApertureSize;
    bool cannyL2gradient;
    
    // Helper methods
    cv::Mat bytesToMat(uchar* data, int length, int width, int height);
    std::vector<uchar> matToBytes(const cv::Mat& mat);
    cv::Mat applyCannyEdgeDetection(const cv::Mat& input);
    cv::Mat applyGrayscaleFilter(const cv::Mat& input);
};

#endif // OPENCV_PROCESSOR_H
