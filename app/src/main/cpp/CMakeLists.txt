cmake_minimum_required(VERSION 3.22.1)

project("edge_detection")

# Set C++ standard
set(CMAKE_CXX_STANDARD 17)
set(CMAKE_CXX_STANDARD_REQUIRED ON)

# Add OpenCV
find_path(OPENCV_INCLUDE_DIR opencv2/opencv.hpp
    PATHS ${CMAKE_SOURCE_DIR}/../jniLibs/opencv
    PATH_SUFFIXES include
    NO_DEFAULT_PATH
)

find_library(OPENCV_LIB opencv_java4
    PATHS ${CMAKE_SOURCE_DIR}/../jniLibs/opencv
    PATH_SUFFIXES lib
    NO_DEFAULT_PATH
)

# Include directories
include_directories(${OPENCV_INCLUDE_DIR})

# Source files
set(SOURCES
    edge_detection.cpp
    opencv_processor.cpp
)

# Create shared library
add_library(edge_detection SHARED ${SOURCES})

# Link libraries
target_link_libraries(edge_detection
    ${OPENCV_LIB}
    android
    log
    GLESv2
)

# Compiler flags
target_compile_definitions(edge_detection PRIVATE
    ANDROID_STL=c++_shared
)
