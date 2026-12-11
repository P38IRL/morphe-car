/*
 * P38IRL Morphe Car Patches, GPLv3.
 *
 * Universal version of the YouTube games-category change: lists any app on the
 * Android Auto car screen as a parked app (Android 15+ phone, Unknown sources ticked
 * in Android Auto's developer settings). Android Auto only opens it while parked.
 */

package app.p38irl.patches.all

import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceXml
import app.morphe.patcher.xml.XmlElement

private const val CAR_LAUNCHER_CATEGORY = "android.intent.category.CAR_LAUNCHER"

@Suppress("unused")
val androidAutoParkedGamePatch = patch(
    name = "Android Auto parked app (any app)",
    description = "Lists this app on the Android Auto car screen as a parked app in the games category, " +
        "for apps such as Plex or TiviMate. Needs an Android 15+ phone and Unknown sources ticked in " +
        "Android Auto's developer settings. The patched app is re-signed, so uninstall the Play Store " +
        "version first and update it by patching again.",
    default = false,
) {
    // No compatibleWith: works on any app.

    finalize {
        resourceXml("AndroidManifest.xml").use { manifest ->
            manifest.elements("application").first().setAttribute("android:appCategory", "game")

            val filters = manifest.elements("intent-filter").toList()

            fun XmlElement.declares(tag: String, name: String) =
                children(tag).any { it.attribute("android:name") == name }

            fun XmlElement.isEntry(category: String) =
                declares("action", "android.intent.action.MAIN") && declares("category", category)

            // Use the phone launcher entry. TV-first apps such as TiviMate may only declare
            // the Android TV launcher, so fall back to that.
            val launcherCategory =
                if (filters.any { it.isEntry("android.intent.category.LAUNCHER") }) {
                    "android.intent.category.LAUNCHER"
                } else {
                    "android.intent.category.LEANBACK_LAUNCHER"
                }

            filters.forEach { filter ->
                if (filter.isEntry(launcherCategory) && !filter.declares("category", CAR_LAUNCHER_CATEGORY)) {
                    filter.appendChild("category") {
                        setAttribute("android:name", CAR_LAUNCHER_CATEGORY)
                    }
                }
            }
        }
    }
}
