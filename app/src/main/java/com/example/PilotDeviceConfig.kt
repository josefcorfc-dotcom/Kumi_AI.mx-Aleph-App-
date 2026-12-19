package com.example

import android.content.Context
import android.os.Build
import android.util.Log
import org.json.JSONObject

data class PilotDeviceConfig(
    val brand: String = BuildConfig.PILOT_BRAND,
    val model: String = BuildConfig.PILOT_MODEL,
    val deviceCode: String = BuildConfig.PILOT_DEVICE_CODE,
    val os: String = BuildConfig.PILOT_OS,
    val androidVersion: Int = BuildConfig.PILOT_ANDROID_VERSION,
    val androidApi: Int = BuildConfig.PILOT_ANDROID_API,
    val softwareVersion: String = BuildConfig.PILOT_SOFTWARE_VERSION,
    val abiExpected: String = BuildConfig.PILOT_ABI_EXPECTED,
    val apkVariant: String = BuildConfig.PILOT_APK_VARIANT,
    val nativeEnabled: Boolean = BuildConfig.PILOT_NATIVE_ENABLED,
    val ndkVersion: String = BuildConfig.PILOT_NDK_VERSION
) {
    fun toJsonObject(): JSONObject {
        val inner = JSONObject().apply {
            put("brand", brand)
            put("model", model)
            put("deviceCode", deviceCode)
            put("os", os)
            put("androidVersion", androidVersion)
            put("androidApi", androidApi)
            put("softwareVersion", softwareVersion)
            put("abiExpected", abiExpected)
            put("apkVariant", apkVariant)
            put("nativeEnabled", nativeEnabled)
            put("ndkVersion", ndkVersion)
        }
        return JSONObject().put("pilotDevice", inner)
    }

    fun toPrettyJson(): String = toJsonObject().toString(2)

    fun toPdfLines(): List<String> = listOf(
        "Pilot Device: $brand $model ($deviceCode)",
        "OS / Android: $os | Android $androidVersion (API $androidApi)",
        "Software Version: $softwareVersion",
        "ABI Expected: $abiExpected | Native Enabled: $nativeEnabled | NDK: $ndkVersion",
        "APK Variant: $apkVariant"
    )

    companion object {
        private const val TAG = "PilotDeviceConfig"
        private const val ASSET_FILE = "pilot_device.json"

        val DEFAULT = PilotDeviceConfig()

        fun loadFromAssets(context: Context): PilotDeviceConfig {
            return try {
                val raw = context.assets.open(ASSET_FILE).bufferedReader().use { it.readText() }
                val root = JSONObject(raw)
                val obj = root.getJSONObject("pilotDevice")
                PilotDeviceConfig(
                    brand = obj.optString("brand", DEFAULT.brand),
                    model = obj.optString("model", DEFAULT.model),
                    deviceCode = obj.optString("deviceCode", DEFAULT.deviceCode),
                    os = obj.optString("os", DEFAULT.os),
                    androidVersion = obj.optInt("androidVersion", DEFAULT.androidVersion),
                    androidApi = obj.optInt("androidApi", DEFAULT.androidApi),
                    softwareVersion = obj.optString("softwareVersion", DEFAULT.softwareVersion),
                    abiExpected = obj.optString("abiExpected", DEFAULT.abiExpected),
                    apkVariant = obj.optString("apkVariant", DEFAULT.apkVariant),
                    nativeEnabled = obj.optBoolean("nativeEnabled", DEFAULT.nativeEnabled),
                    ndkVersion = obj.optString("ndkVersion", DEFAULT.ndkVersion)
                )
            } catch (e: Exception) {
                Log.w(TAG, "Falling back to BuildConfig pilotDevice defaults", e)
                DEFAULT
            }
        }
    }
}

data class RuntimeDeviceProfile(
    val brand: String,
    val model: String,
    val device: String,
    val androidRelease: String,
    val apiLevel: Int,
    val displayVersion: String,
    val supportedAbis: List<String>
) {
    val primaryAbi: String
        get() = supportedAbis.firstOrNull() ?: "unknown"

    fun matchesBrand(target: PilotDeviceConfig): Boolean =
        brand.equals(target.brand, ignoreCase = true)

    fun matchesDeviceCode(target: PilotDeviceConfig): Boolean =
        model.contains(target.deviceCode, ignoreCase = true) ||
            device.contains(target.deviceCode, ignoreCase = true)

    fun matchesApi(target: PilotDeviceConfig): Boolean =
        apiLevel == target.androidApi

    fun matchesAbi(target: PilotDeviceConfig): Boolean =
        supportedAbis.any { it.equals(target.abiExpected, ignoreCase = true) }

    fun isExactPilotMatch(target: PilotDeviceConfig): Boolean =
        matchesBrand(target) && matchesDeviceCode(target) && matchesApi(target) && matchesAbi(target)

    companion object {
        fun capture(): RuntimeDeviceProfile = RuntimeDeviceProfile(
            brand = Build.BRAND.orEmpty(),
            model = Build.MODEL.orEmpty(),
            device = Build.DEVICE.orEmpty(),
            androidRelease = Build.VERSION.RELEASE.orEmpty(),
            apiLevel = Build.VERSION.SDK_INT,
            displayVersion = Build.DISPLAY.orEmpty(),
            supportedAbis = Build.SUPPORTED_ABIS?.toList().orEmpty()
        )
    }
}
