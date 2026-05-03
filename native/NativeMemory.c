#include <stdio.h>
#include "jni.h"
#include "com_javainternals_diagnostic_core_ReflectionEngine.h"

#if defined(_WIN32) || defined(_WIN64)
    #include <windows.h>
#else
    #include <sys/sysinfo.h>
#endif

static void formatBytes(unsigned long long bytes, char* buffer, size_t bufSize) {
    const char* units[] = {"B", "KB", "MB", "GB", "TB"};
    int i = 0;
    double size = (double)bytes;
    while (size >= 1024.0 && i < 4) {
        size /= 1024.0;
        i++;
    }
    snprintf(buffer, bufSize, "%.2f %s", size, units[i]);
}

JNIEXPORT jstring JNICALL Java_com_javainternals_diagnostic_core_ReflectionEngine_getNativeMemoryStats0(JNIEnv *env, jobject obj) {
    char buffer[1024];

#if defined(_WIN32) || defined(_WIN64)
    MEMORYSTATUSEX memStatus;
    memStatus.dwLength = sizeof(memStatus);
    GlobalMemoryStatusEx(&memStatus);

    char totalStr[64], availStr[64], virtTotalStr[64], virtAvailStr[64];
    formatBytes(memStatus.ullTotalPhys, totalStr, sizeof(totalStr));
    formatBytes(memStatus.ullAvailPhys, availStr, sizeof(availStr));
    formatBytes(memStatus.ullTotalVirtual, virtTotalStr, sizeof(virtTotalStr));
    formatBytes(memStatus.ullAvailVirtual, virtAvailStr, sizeof(virtAvailStr));

    snprintf(buffer, sizeof(buffer),
        "=== Native Memory Stats (Windows) ===\n"
        "Total Physical: %s\n"
        "Available: %s\n"
        "Total Virtual: %s\n"
        "Available Virtual: %s",
        totalStr, availStr, virtTotalStr, virtAvailStr);
#else
    struct sysinfo info;
    if (sysinfo(&info) != 0) {
        return (*env)->NewStringUTF(env, "Failed to get native memory stats.");
    }

    char totalStr[64], freeStr[64];
    formatBytes(info.totalram * info.mem_unit, totalStr, sizeof(totalStr));
    formatBytes(info.freeram * info.mem_unit, freeStr, sizeof(freeStr));

    snprintf(buffer, sizeof(buffer),
        "=== Native Memory Stats (Linux/macOS) ===\n"
        "Total RAM: %s\n"
        "Free RAM: %s",
        totalStr, freeStr);
#endif

    return (*env)->NewStringUTF(env, buffer);
}
