#define VK_USE_PLATFORM_ANDROID_KHR 1

#include <jni.h>
#include <android/api-level.h>
#include <android/log.h>
#include <android/native_window_jni.h>
#include <vulkan/vulkan.h>

#include <array>
#include <sstream>
#include <string>
#include <vector>

namespace {
constexpr const char* kTag = "NativeGraphicsEngine";

std::string versionString(uint32_t version) {
    std::ostringstream out;
    out << VK_VERSION_MAJOR(version) << "." << VK_VERSION_MINOR(version)
        << "." << VK_VERSION_PATCH(version);
    return out.str();
}

bool hasInstanceExtension(const std::vector<VkExtensionProperties>& extensions, const char* name) {
    for (const auto& extension : extensions) {
        if (std::string(extension.extensionName) == name) return true;
    }
    return false;
}

bool hasDeviceExtension(VkPhysicalDevice device, const char* name) {
    uint32_t count = 0;
    if (vkEnumerateDeviceExtensionProperties(device, nullptr, &count, nullptr) != VK_SUCCESS) return false;
    std::vector<VkExtensionProperties> extensions(count);
    if (vkEnumerateDeviceExtensionProperties(device, nullptr, &count, extensions.data()) != VK_SUCCESS) return false;
    return hasInstanceExtension(extensions, name);
}

std::string inspectWindow(ANativeWindow* window) {
    std::ostringstream report;
    report << "NATIVE ANDROID GRAPHICS ENGINE\n"
           << "Android API: " << android_get_device_api_level() << "\n"
           << "Native window: " << ANativeWindow_getWidth(window) << " x "
           << ANativeWindow_getHeight(window) << "\n";

    uint32_t extensionCount = 0;
    VkResult result = vkEnumerateInstanceExtensionProperties(nullptr, &extensionCount, nullptr);
    if (result != VK_SUCCESS) {
        report << "Vulkan extension enumeration failed: " << result;
        return report.str();
    }
    std::vector<VkExtensionProperties> instanceExtensions(extensionCount);
    result = vkEnumerateInstanceExtensionProperties(nullptr, &extensionCount, instanceExtensions.data());
    if (result != VK_SUCCESS) {
        report << "Vulkan extension enumeration failed: " << result;
        return report.str();
    }

    const bool hasSurface = hasInstanceExtension(instanceExtensions, VK_KHR_SURFACE_EXTENSION_NAME);
    const bool hasAndroidSurface = hasInstanceExtension(instanceExtensions, VK_KHR_ANDROID_SURFACE_EXTENSION_NAME);
    report << "VK_KHR_surface: " << (hasSurface ? "yes" : "no") << "\n"
           << "VK_KHR_android_surface: " << (hasAndroidSurface ? "yes" : "no") << "\n";
    if (!hasSurface || !hasAndroidSurface) {
        report << "Result: required Android Vulkan surface extensions are unavailable.";
        return report.str();
    }

    const std::array<const char*, 2> enabledExtensions = {
        VK_KHR_SURFACE_EXTENSION_NAME, VK_KHR_ANDROID_SURFACE_EXTENSION_NAME
    };
    VkApplicationInfo appInfo{VK_STRUCTURE_TYPE_APPLICATION_INFO};
    appInfo.pApplicationName = "Native Android Graphics Engine";
    appInfo.applicationVersion = VK_MAKE_VERSION(0, 1, 0);
    appInfo.pEngineName = "NAGE";
    appInfo.engineVersion = VK_MAKE_VERSION(0, 1, 0);
    appInfo.apiVersion = VK_API_VERSION_1_0;

    VkInstanceCreateInfo instanceInfo{VK_STRUCTURE_TYPE_INSTANCE_CREATE_INFO};
    instanceInfo.pApplicationInfo = &appInfo;
    instanceInfo.enabledExtensionCount = static_cast<uint32_t>(enabledExtensions.size());
    instanceInfo.ppEnabledExtensionNames = enabledExtensions.data();

    VkInstance instance = VK_NULL_HANDLE;
    result = vkCreateInstance(&instanceInfo, nullptr, &instance);
    if (result != VK_SUCCESS) {
        report << "vkCreateInstance failed: " << result;
        return report.str();
    }

    auto createAndroidSurface = reinterpret_cast<PFN_vkCreateAndroidSurfaceKHR>(
        vkGetInstanceProcAddr(instance, "vkCreateAndroidSurfaceKHR"));
    auto destroySurface = reinterpret_cast<PFN_vkDestroySurfaceKHR>(
        vkGetInstanceProcAddr(instance, "vkDestroySurfaceKHR"));
    auto getSurfaceSupport = reinterpret_cast<PFN_vkGetPhysicalDeviceSurfaceSupportKHR>(
        vkGetInstanceProcAddr(instance, "vkGetPhysicalDeviceSurfaceSupportKHR"));
    auto getSurfaceFormats = reinterpret_cast<PFN_vkGetPhysicalDeviceSurfaceFormatsKHR>(
        vkGetInstanceProcAddr(instance, "vkGetPhysicalDeviceSurfaceFormatsKHR"));
    auto getPresentModes = reinterpret_cast<PFN_vkGetPhysicalDeviceSurfacePresentModesKHR>(
        vkGetInstanceProcAddr(instance, "vkGetPhysicalDeviceSurfacePresentModesKHR"));
    auto getSurfaceCapabilities = reinterpret_cast<PFN_vkGetPhysicalDeviceSurfaceCapabilitiesKHR>(
        vkGetInstanceProcAddr(instance, "vkGetPhysicalDeviceSurfaceCapabilitiesKHR"));

    if (!createAndroidSurface || !destroySurface || !getSurfaceSupport ||
        !getSurfaceFormats || !getPresentModes || !getSurfaceCapabilities) {
        report << "Required Vulkan surface entry points are unavailable.";
        vkDestroyInstance(instance, nullptr);
        return report.str();
    }

    VkAndroidSurfaceCreateInfoKHR surfaceInfo{VK_STRUCTURE_TYPE_ANDROID_SURFACE_CREATE_INFO_KHR};
    surfaceInfo.window = window;
    VkSurfaceKHR surface = VK_NULL_HANDLE;
    result = createAndroidSurface(instance, &surfaceInfo, nullptr, &surface);
    if (result != VK_SUCCESS) {
        report << "vkCreateAndroidSurfaceKHR failed: " << result;
        vkDestroyInstance(instance, nullptr);
        return report.str();
    }

    uint32_t physicalCount = 0;
    result = vkEnumeratePhysicalDevices(instance, &physicalCount, nullptr);
    if (result != VK_SUCCESS || physicalCount == 0) {
        report << "No Vulkan physical devices found. Result: " << result;
        destroySurface(instance, surface, nullptr);
        vkDestroyInstance(instance, nullptr);
        return report.str();
    }

    std::vector<VkPhysicalDevice> physicalDevices(physicalCount);
    result = vkEnumeratePhysicalDevices(instance, &physicalCount, physicalDevices.data());
    if (result != VK_SUCCESS) {
        report << "Physical-device enumeration failed: " << result;
        destroySurface(instance, surface, nullptr);
        vkDestroyInstance(instance, nullptr);
        return report.str();
    }

    report << "Physical devices: " << physicalCount << "\n";
    bool selected = false;
    for (const VkPhysicalDevice physicalDevice : physicalDevices) {
        VkPhysicalDeviceProperties properties{};
        vkGetPhysicalDeviceProperties(physicalDevice, &properties);
        report << "\nGPU candidate: " << properties.deviceName
               << "\n  Device API: " << versionString(properties.apiVersion)
               << "\n  Driver version: " << properties.driverVersion << "\n";

        if (!hasDeviceExtension(physicalDevice, VK_KHR_SWAPCHAIN_EXTENSION_NAME)) {
            report << "  Rejected: VK_KHR_swapchain unavailable.\n";
            continue;
        }

        uint32_t queueCount = 0;
        vkGetPhysicalDeviceQueueFamilyProperties(physicalDevice, &queueCount, nullptr);
        std::vector<VkQueueFamilyProperties> queueProperties(queueCount);
        vkGetPhysicalDeviceQueueFamilyProperties(physicalDevice, &queueCount, queueProperties.data());

        uint32_t graphicsFamily = UINT32_MAX;
        uint32_t presentFamily = UINT32_MAX;
        for (uint32_t i = 0; i < queueCount; ++i) {
            if (queueProperties[i].queueCount == 0) continue;
            if ((queueProperties[i].queueFlags & VK_QUEUE_GRAPHICS_BIT) && graphicsFamily == UINT32_MAX) {
                graphicsFamily = i;
            }
            VkBool32 canPresent = VK_FALSE;
            result = getSurfaceSupport(physicalDevice, i, surface, &canPresent);
            if (result == VK_SUCCESS && canPresent && presentFamily == UINT32_MAX) presentFamily = i;
        }
        if (graphicsFamily == UINT32_MAX || presentFamily == UINT32_MAX) {
            report << "  Rejected: no compatible graphics/presentation queue pair.\n";
            continue;
        }

        uint32_t formatCount = 0;
        uint32_t presentModeCount = 0;
        result = getSurfaceFormats(physicalDevice, surface, &formatCount, nullptr);
        if (result != VK_SUCCESS || formatCount == 0) continue;
        result = getPresentModes(physicalDevice, surface, &presentModeCount, nullptr);
        if (result != VK_SUCCESS || presentModeCount == 0) continue;

        VkSurfaceCapabilitiesKHR capabilities{};
        result = getSurfaceCapabilities(physicalDevice, surface, &capabilities);
        if (result != VK_SUCCESS) continue;

        const float priority = 1.0F;
        std::array<VkDeviceQueueCreateInfo, 2> queueInfos{};
        queueInfos[0] = {VK_STRUCTURE_TYPE_DEVICE_QUEUE_CREATE_INFO};
        queueInfos[0].queueFamilyIndex = graphicsFamily;
        queueInfos[0].queueCount = 1;
        queueInfos[0].pQueuePriorities = &priority;
        uint32_t queueInfoCount = 1;
        if (presentFamily != graphicsFamily) {
            queueInfos[1] = {VK_STRUCTURE_TYPE_DEVICE_QUEUE_CREATE_INFO};
            queueInfos[1].queueFamilyIndex = presentFamily;
            queueInfos[1].queueCount = 1;
            queueInfos[1].pQueuePriorities = &priority;
            queueInfoCount = 2;
        }

        const char* deviceExtensions[] = {VK_KHR_SWAPCHAIN_EXTENSION_NAME};
        VkDeviceCreateInfo deviceInfo{VK_STRUCTURE_TYPE_DEVICE_CREATE_INFO};
        deviceInfo.queueCreateInfoCount = queueInfoCount;
        deviceInfo.pQueueCreateInfos = queueInfos.data();
        deviceInfo.enabledExtensionCount = 1;
        deviceInfo.ppEnabledExtensionNames = deviceExtensions;

        VkDevice device = VK_NULL_HANDLE;
        result = vkCreateDevice(physicalDevice, &deviceInfo, nullptr, &device);
        if (result != VK_SUCCESS) {
            report << "  Logical-device creation failed: " << result << "\n";
            continue;
        }

        VkQueue graphicsQueue = VK_NULL_HANDLE;
        VkQueue presentQueue = VK_NULL_HANDLE;
        vkGetDeviceQueue(device, graphicsFamily, 0, &graphicsQueue);
        vkGetDeviceQueue(device, presentFamily, 0, &presentQueue);
        if (graphicsQueue == VK_NULL_HANDLE || presentQueue == VK_NULL_HANDLE) {
            report << "  Rejected: device queues unavailable.\n";
            vkDestroyDevice(device, nullptr);
            continue;
        }

        report << "\nSELECTED GPU: " << properties.deviceName
               << "\nLogical device: created successfully"
               << "\nGraphics queue family: " << graphicsFamily
               << "\nPresent queue family: " << presentFamily
               << "\nSurface formats: " << formatCount
               << "\nPresent modes: " << presentModeCount
               << "\nSurface image count: " << capabilities.minImageCount
               << " to " << capabilities.maxImageCount
               << "\nSurface current extent: " << capabilities.currentExtent.width
               << " x " << capabilities.currentExtent.height
               << "\nPhase 2 result: Vulkan device and Android surface are compatible.";
        vkDestroyDevice(device, nullptr);
        selected = true;
        break;
    }

    if (!selected) report << "\nPhase 2 result: no compatible Vulkan graphics/presentation device found.";
    destroySurface(instance, surface, nullptr);
    vkDestroyInstance(instance, nullptr);
    return report.str();
}
}  // namespace

extern "C" JNIEXPORT jstring JNICALL
Java_com_samarth_nativegraphics_MainActivity_nativeInspectSurface(
    JNIEnv* env, jobject, jobject javaSurface) {
    ANativeWindow* window = ANativeWindow_fromSurface(env, javaSurface);
    if (window == nullptr) {
        return env->NewStringUTF("Unable to acquire Android native window.");
    }
    const std::string result = inspectWindow(window);
    ANativeWindow_release(window);
    __android_log_print(ANDROID_LOG_INFO, kTag, "%s", result.c_str());
    return env->NewStringUTF(result.c_str());
}
