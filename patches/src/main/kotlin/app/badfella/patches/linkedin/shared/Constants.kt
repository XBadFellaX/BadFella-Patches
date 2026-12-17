package app.badfella.patches.linkedin.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    const val LINKEDIN_PACKAGE = "com.linkedin.android"
    /** Original signing certificate used for Firebase registration and microG identity. */
    const val LINKEDIN_SIGNATURE = "443cb997718d0ac5162888bae5e4724582862676"

    const val EXTENSION_PACKAGE = "Lapp/badfella/extension/linkedin"

    val COMPATIBILITY_LINKEDIN = Compatibility(
        name = "LinkedIn",
        packageName = "com.linkedin.android",
        // The "Android 10+" APKMirror variant is a plain APK (newer 12L+ builds are bundles only).
        apkFileType = ApkFileType.APK,
        appIconColor = 0x0A66C2,
        targets = listOf(
            AppTarget(
                version = "4.1.1284",
                versionCode = 219200,
                description = "Version 4.1.1284 beta, build 219200.",
            ),
        ),
    )
}
