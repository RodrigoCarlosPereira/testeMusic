#include <jni.h>

#include <exception>
#include <mutex>
#include <memory>
#include <string>
#include <vector>

#include "essentia/algorithmfactory.h"
#include "essentia/essentia.h"

namespace {
std::mutex essentiaMutex;
}

extern "C" JNIEXPORT jstring JNICALL
Java_com_teste_music_keydetection_infrastructure_audio_EssentiaEngine_nativeVersion(
    JNIEnv* env,
    jobject /* instance */) {
  try {
    std::lock_guard<std::mutex> lock(essentiaMutex);
    if (!essentia::isInitialized()) essentia::init();
    const std::string version = essentia::version ? essentia::version : "unknown";
    return env->NewStringUTF(version.c_str());
  } catch (const std::exception& error) {
    return env->NewStringUTF((std::string("Essentia init failed: ") + error.what()).c_str());
  }
}

extern "C" JNIEXPORT jstring JNICALL
Java_com_teste_music_keydetection_infrastructure_audio_EssentiaEngine_nativeEstimateKey(
    JNIEnv* env,
    jobject /* instance */,
    jfloatArray pcm,
    jfloat sampleRate) {
  try {
    const jsize length = env->GetArrayLength(pcm);
    if (length < 4096) return env->NewStringUTF("insufficient");

    std::vector<essentia::Real> audio(static_cast<size_t>(length));
    jfloat* samples = env->GetFloatArrayElements(pcm, nullptr);
    for (jsize i = 0; i < length; ++i) audio[static_cast<size_t>(i)] = samples[i];
    env->ReleaseFloatArrayElements(pcm, samples, JNI_ABORT);

    std::lock_guard<std::mutex> lock(essentiaMutex);
    if (!essentia::isInitialized()) essentia::init();
    std::unique_ptr<essentia::standard::Algorithm> extractor(
        essentia::standard::AlgorithmFactory::create("KeyExtractor"));
    extractor->configure("sampleRate", static_cast<essentia::Real>(sampleRate),
                         "frameSize", 4096, "hopSize", 2048,
                         "profileType", "bgate");
    std::string key;
    std::string scale;
    essentia::Real strength = 0;
    extractor->input("audio").set(audio);
    extractor->output("key").set(key);
    extractor->output("scale").set(scale);
    extractor->output("strength").set(strength);
    extractor->compute();
    const std::string result = key + "|" + scale + "|" + std::to_string(strength);
    return env->NewStringUTF(result.c_str());
  } catch (const std::exception& error) {
    return env->NewStringUTF((std::string("error|") + error.what()).c_str());
  }
}
