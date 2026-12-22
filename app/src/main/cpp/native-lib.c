
#include <jni.h>

JNIEXPORT jint JNICALL
Java_com_uiherr_contenttracker_NativeBridge_calculateCompletion(
        JNIEnv *env,
        jobject thiz,
        jint watched,
        jint total) {

    if (total <= 0) {
        return 0;
    }

    int percentage = (watched * 100 + total / 2) / total;

    if (percentage > 100) {
        percentage = 100;
    }

    if (percentage < 0) {
        percentage = 0;
    }

    return percentage;
}
