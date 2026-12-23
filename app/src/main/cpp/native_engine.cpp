#include <jni.h>
#include <string>
#include <sstream>
#include <android/api-level.h>
#include <android/log.h>
#include <vulkan/vulkan.h>

namespace {
constexpr const char* kTag = "NativeGraphicsEngine";
std::string vkVersionString(uint32_t version) {
    std::ostringstream out;
    out << VK_VERSION_MAJOR(version) << "." << VK_VERSION_MINOR(version) << "." << VK_VERSION_PATCH(version);
    return out.str();
}
}

extern "C" JNIEXPORT jstring JNICALL
Java_com_samarth_nativegraphics_MainActivity_nativeGetRuntimeReport(JNIEnv* env, jobject) {
    std::ostringstream report;
    report << "Native runtime diagnostics\n"
           << "Android API: " << android_get_device_api_level() << "\n"
           << "C++ standard: C++20\n";
#if ENGINE_HAS_VULKAN
    uint32_t loaderVersion = VK_API_VERSION_1_0;
    auto enumerateVersion = reinterpret_cast<PFN_vkEnumerateInstanceVersion>(
        vkGetInstanceProcAddr(VK_NULL_HANDLE, "vkEnumerateInstanceVersion"));
    if (enumerateVersion != nullptr) {
        const VkResult versionResult = enumerateVersion(&loaderVersion);
        if (versionResult != VK_SUCCESS) {
            report << "Vulkan loader version query failed: " << versionResult << "\n";
            return env->NewStringUTF(report.str().c_str());
        }
    }
    report << "Vulkan loader: " << vkVersionString(loaderVersion) << "\n";
    uint32_t extensionCount = 0;
    const VkResult result = vkEnumerateInstanceExtensionProperties(nullptr, &extensionCount, nullptr);
    if (result != VK_SUCCESS) {
        report << "Vulkan extension query failed: " << result << "\n";
        return env->NewStringUTF(report.str().c_str());
    }
    report << "Instance extensions available: " << extensionCount << "\n"
           << "Vulkan runtime: available\n"
           << "GPU selection: pending renderer initialization\n";
#else
    report << "Vulkan runtime: unavailable in this NDK build\n";
#endif
    __android_log_print(ANDROID_LOG_INFO, kTag, "%s", report.str().c_str());
    return env->NewStringUTF(report.str().c_str());
}
