package app.badfella.patches.tvbrowser

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.SupportedAbi
import app.morphe.patcher.patch.resourcePatch
import java.security.MessageDigest

private const val stockSnapshotSha256 = "d66970d15d5dd6aefdbdc19be33c3bb3d301955287f610a87889cfacc52451c1"

private data class MobileBrowserEdit(val offset: Int, val before: String, val after: String)

private val mobileBrowserEdits = listOf(
    // The home ad widget returns the same empty widget as its stock no-ad path.
    MobileBrowserEdit(0xb6bed8, "fd79bfa9fd030faaef6100d1", "60fb4191004c45f9c0035fd6"),
    // HomeNativeAdState.initState and AppTrackingClient.trackEvent return Dart null.
    MobileBrowserEdit(0xc30100, "fd79bfa9fd030faa", "e00316aac0035fd6"),
    MobileBrowserEdit(0x803d38, "fd79bfa9fd030faa", "e00316aac0035fd6"),
    // _sendEventsBatch completes through its normal async return after initializing the Future.
    MobileBrowserEdit(0x803e70, "a00356f8", "f5000014"),
)

private fun String.hexBytes() = chunked(2).map { it.toInt(16).toByte() }.toByteArray()

@Suppress("unused")
val mobileBrowserPrivacyPatch = resourcePatch(
    name = "Browser mobile ad and tracking limits",
    description = "Removes home-screen ads, stops usage-event batches, and turns off automatic Firebase collection. For the ARM64 mobile app.",
) {
    compatibleWith(Compatibility(
        name = "Browser",
        packageName = "com.internet.tvbrowser",
        apkFileType = ApkFileType.XAPK,
        targets = listOf(AppTarget(
            version = browserMobileVersion,
            versionCodes = mapOf(SupportedAbi.ARM64_V8A to browserMobileBuild),
            minSdk = 24,
            description = "Mobile build 520 for ARM64.",
        )),
    ))

    execute {
        val build = packageMetadata.versionCode
        val version = packageMetadata.versionName
        if (browserTvBuilds[build.toIntOrNull()] == version) {
            browserLogger.warning("Skipping Browser mobile ad and tracking limits on TV build $build")
            return@execute
        }
        check(version == browserMobileVersion && build == browserMobileBuild.toString()) {
            "Browser mobile needs the reviewed s1.0.165 build 520"
        }
        val path = "lib/arm64-v8a/libapp.so"
        check(listApkEntries("lib/").filter { it.endsWith("/libapp.so") } == listOf(path)) {
            "Browser mobile needs the reviewed ARM64 snapshot"
        }
        val file = get(path)
        val bytes = file.readBytes()
        val digest = MessageDigest.getInstance("SHA-256").digest(bytes).joinToString("") { "%02x".format(it) }
        check(digest == stockSnapshotSha256) { "Browser mobile Dart snapshot needs review" }
        for ((offset, expected, replacement) in mobileBrowserEdits) {
            val before = expected.hexBytes()
            val after = replacement.hexBytes()
            check(before.size == after.size && bytes.copyOfRange(offset, offset + before.size).contentEquals(before)) {
                "Browser mobile instructions changed at 0x${offset.toString(16)}"
            }
            after.copyInto(bytes, offset)
        }
        disableBrowserFirebaseCollection()
        file.writeBytes(bytes)
    }
}
