package com.dinesh.arc.ui.theme

import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import com.dinesh.arc.R
import com.dinesh.arc.data.model.GoogleFontItem

/**
 * The four bundled fonts, all under the SIL Open Font License:
 * Google Sans Flex, IBM Plex Sans, IBM Plex Mono and Space Grotesk.
 */
object FontProvider {
    val googleSansFamily = FontFamily(
        Font(R.font.google_sans_flex_regular, FontWeight.Normal),
        Font(R.font.google_sans_flex_medium, FontWeight.Medium),
        Font(R.font.google_sans_flex_semibold, FontWeight.SemiBold),
        Font(R.font.google_sans_flex_bold, FontWeight.SemiBold)
    )
    val ibmPlexSansFamily = FontFamily(
        Font(R.font.ibm_plex_sans_regular, FontWeight.Normal),
        Font(R.font.ibm_plex_sans_medium, FontWeight.Medium),
        Font(R.font.ibm_plex_sans_semibold, FontWeight.SemiBold),
        Font(R.font.ibm_plex_sans_bold, FontWeight.SemiBold)
    )
    val ibmPlexMonoFamily = FontFamily(
        Font(R.font.ibm_plex_mono_regular, FontWeight.Normal),
        Font(R.font.ibm_plex_mono_medium, FontWeight.Medium),
        Font(R.font.ibm_plex_mono_semibold, FontWeight.SemiBold),
        Font(R.font.ibm_plex_mono_bold, FontWeight.SemiBold)
    )
    val spaceGroteskFamily = FontFamily(Font(R.font.space_grotesk))

    const val GOOGLE_SANS = "Google Sans"
    const val IBM_PLEX_SANS = "IBM Plex Sans"
    const val IBM_PLEX_MONO = "IBM Plex Mono"
    const val SPACE_GROTESK = "Space Grotesk"

    val curatedGoogleFonts = listOf(
        GoogleFontItem(GOOGLE_SANS, "Google Sans (Friendly Rounded Sans)", sampleText = "Open shapes that stay clear at every size."),
        GoogleFontItem(IBM_PLEX_SANS, "IBM Plex Sans (Calm Reading Sans)", sampleText = "Steady rhythm for long articles and small text."),
        GoogleFontItem(IBM_PLEX_MONO, "IBM Plex Mono (Technical Monospace)", sampleText = "Even spacing crafted for code and notes."),
        GoogleFontItem(SPACE_GROTESK, "Space Grotesk (Quirky Geometric)", sampleText = "Distinctive shapes with a playful edge.")
    )

    val featuredFonts = curatedGoogleFonts
    val availableAppFonts = curatedGoogleFonts
    val availableHeadingFonts = curatedGoogleFonts
    val availableReadingFonts = curatedGoogleFonts

    /** Maps a saved font name to a bundled family. Names saved by older versions fall back to Google Sans. */
    @Suppress("UNUSED_PARAMETER")
    fun getFontFamily(fontName: String, fallbackToSerif: Boolean = false): FontFamily {
        val normalized = fontName.trim().lowercase().replace(" ", "").replace("-", "").replace("_", "")
        return when {
            normalized.contains("plexmono") || normalized.contains("mono") -> ibmPlexMonoFamily
            normalized.contains("plex") -> ibmPlexSansFamily
            normalized.contains("grotesk") -> spaceGroteskFamily
            else -> googleSansFamily
        }
    }
}
