cmake_minimum_required(VERSION 3.22.1)
project(livekey_native LANGUAGES CXX)

set(CMAKE_CXX_STANDARD 17)
set(CMAKE_CXX_STANDARD_REQUIRED ON)

# Essentia static libraries are pinned to an immutable upstream commit and
# verified before extraction. They are fetched into the Gradle build cache,
# so no third-party binaries are checked into this repository.
set(ESSENTIA_REVISION "476d5cfa763ad8950bf91f876788e7d6739fdecc")
set(ESSENTIA_SHA256 "17543283F01AE7101C1E2267A4C168078EEE0C5E18567AE62CC2F9D7DD9343B1")
set(ESSENTIA_CACHE "${CMAKE_CURRENT_LIST_DIR}/.essentia-cache")
set(ESSENTIA_ARCHIVE "${ESSENTIA_CACHE}/essentia-static.zip")
set(ESSENTIA_ROOT "${ESSENTIA_CACHE}/rn-essentia-static-${ESSENTIA_REVISION}")

if(NOT EXISTS "${ESSENTIA_ROOT}/cpp/include/essentia/essentia.h")
    file(MAKE_DIRECTORY "${ESSENTIA_CACHE}")
    file(DOWNLOAD
        "https://codeload.github.com/deeeed/rn-essentia-static/zip/${ESSENTIA_REVISION}"
        "${ESSENTIA_ARCHIVE}"
        EXPECTED_HASH "SHA256=${ESSENTIA_SHA256}"
        TLS_VERIFY ON
        STATUS DOWNLOAD_STATUS
        SHOW_PROGRESS
    )
    list(GET DOWNLOAD_STATUS 0 DOWNLOAD_STATUS_CODE)
    if(NOT DOWNLOAD_STATUS_CODE EQUAL 0)
        list(GET DOWNLOAD_STATUS 1 DOWNLOAD_ERROR)
        message(FATAL_ERROR "Could not download pinned Essentia binaries: ${DOWNLOAD_ERROR}")
    endif()
    file(ARCHIVE_EXTRACT INPUT "${ESSENTIA_ARCHIVE}" DESTINATION "${ESSENTIA_CACHE}")
endif()

set(ESSENTIA_LIBRARY "${ESSENTIA_ROOT}/android/jniLibs/${ANDROID_ABI}/libessentia.a")
if(NOT EXISTS "${ESSENTIA_LIBRARY}")
    message(FATAL_ERROR "Pinned Essentia package does not include ABI ${ANDROID_ABI}")
endif()

add_library(essentia STATIC IMPORTED GLOBAL)
set_target_properties(essentia PROPERTIES IMPORTED_LOCATION "${ESSENTIA_LIBRARY}")

add_library(livekey_native SHARED livekey_jni.cpp)
target_include_directories(livekey_native PRIVATE "${ESSENTIA_ROOT}/cpp/include")
target_link_libraries(livekey_native PRIVATE essentia android log)
# Pull in KeyExtractor's archive object so its factory registrar runs at load.
target_link_options(livekey_native PRIVATE "-Wl,-u,_ZN8essentia8standard12KeyExtractorC1Ev")
