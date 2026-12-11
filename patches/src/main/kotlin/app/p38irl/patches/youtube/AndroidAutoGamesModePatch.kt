/*
 * P38IRL Morphe Car Patches.
 *
 * Builds on the idea of Morphe's "Android Auto parked app mode" patch
 * (https://github.com/MorpheApp/morphe-patches/pull/4930), GPLv3.
 *
 * Why this exists: Android Auto only lists parked apps in the "video" category for accounts in
 * Google's early access. Parked apps in the "game" category are listed for everyone on an
 * Android 15+ phone once Unknown sources is ticked in Android Auto's developer settings.
 * Android Auto itself still only opens parked apps while the car is parked.
 */

package app.p38irl.patches.youtube

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceXml

private const val CAR_LAUNCHER_CATEGORY = "android.intent.category.CAR_LAUNCHER"

private val COMPATIBILITY_YOUTUBE = Compatibility(
    name = "YouTube",
    packageName = "com.google.android.youtube",
    apkFileType = ApkFileType.APK_REQUIRED,
    appIconColor = 0xFF0033,
    targets = listOf(
        // Version Garrett patches today.
        AppTarget(version = "21.35.448", minSdk = 29),
        // Manifest-only change, so later versions are expected to work.
        AppTarget(version = null, minSdk = 29, isExperimental = true),
    ),
)

@Suppress("unused")
val androidAutoGamesModePatch = patch(
    name = "Android Auto games mode",
    description = "Lists YouTube on the Android Auto car screen as a parked app in the games category, " +
        "which works without Google's early access (Android 15+ phone). " +
        "Turn OFF Morphe's \"Android Auto parked app mode\" patch when using this one, " +
        "and tick Unknown sources in Android Auto's developer settings.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_YOUTUBE)

    // In finalize, so launcher entries other patches add (such as Custom branding) get the category too.
    finalize {
        resourceXml("AndroidManifest.xml").use { manifest ->
            manifest.elements("application").first().setAttribute("android:appCategory", "game")

            manifest.elements("intent-filter").forEach { filter ->
                fun declares(tag: String, name: String) =
                    filter.children(tag).any { it.attribute("android:name") == name }

                if (declares("action", "android.intent.action.MAIN") &&
                    declares("category", "android.intent.category.LAUNCHER") &&
                    !declares("category", CAR_LAUNCHER_CATEGORY)
                ) {
                    filter.appendChild("category") {
                        setAttribute("android:name", CAR_LAUNCHER_CATEGORY)
                    }
                }
            }
        }
    }
}
