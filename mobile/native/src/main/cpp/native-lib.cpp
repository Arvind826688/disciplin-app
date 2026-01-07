#include <jni.h>
#include <string>
#include <android/log.h>

#define LOG_TAG "DisciplinNative"
#define LOGI(...) __android_log_print(ANDROID_LOG_INFO, LOG_TAG, __VA_ARGS__)

extern "C" JNIEXPORT jstring JNICALL
Java_com_disciplin_nativelib_NativeLib_nativeGreeting(
        JNIEnv* env,
        jobject /* this */) {

    std::string greeting = "Disciplin Native OK (C++17)";
    LOGI("Native greeting called: %s", greeting.c_str());

    return env->NewStringUTF(greeting.c_str());
}
