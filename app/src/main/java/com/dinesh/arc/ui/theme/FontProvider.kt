package com.dinesh.arc.ui.theme

import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.googlefonts.Font as GoogleFontCompose
import androidx.compose.ui.text.googlefonts.GoogleFont
import com.dinesh.arc.R
import com.dinesh.arc.data.model.GoogleFontItem

object FontProvider {
    private val provider by lazy {
        GoogleFont.Provider(
            providerAuthority = "com.google.android.gms.fonts",
            providerPackage = "com.google.android.gms",
            certificates = R.array.com_google_android_gms_fonts_certs
        )
    }

    // Bundled offline authentic fonts
    val spaceGroteskFamily = try { FontFamily(Font(R.font.space_grotesk)) } catch (_: Throwable) { FontFamily.SansSerif }
    val interFamily = try { FontFamily(Font(R.font.inter)) } catch (_: Throwable) { FontFamily.SansSerif }
    val jetbrainsMonoFamily = try { FontFamily(Font(R.font.jetbrains_mono)) } catch (_: Throwable) { FontFamily.Monospace }
    val plusJakartaSansFamily = try { FontFamily(Font(R.font.plus_jakarta_sans)) } catch (_: Throwable) { FontFamily.SansSerif }
    val outfitFamily = try { FontFamily(Font(R.font.outfit)) } catch (_: Throwable) { FontFamily.SansSerif }
    val dmSansFamily = try { FontFamily(Font(R.font.dm_sans)) } catch (_: Throwable) { FontFamily.SansSerif }
    val montserratFamily = try { FontFamily(Font(R.font.montserrat)) } catch (_: Throwable) { FontFamily.SansSerif }
    val poppinsFamily = try { FontFamily(Font(R.font.poppins)) } catch (_: Throwable) { FontFamily.SansSerif }
    val nunitoFamily = try { FontFamily(Font(R.font.nunito)) } catch (_: Throwable) { FontFamily.SansSerif }
    val loraFamily = try { FontFamily(Font(R.font.lora)) } catch (_: Throwable) { FontFamily.Serif }
    val playfairDisplayFamily = try { FontFamily(Font(R.font.playfair_display)) } catch (_: Throwable) { FontFamily.Serif }
    val merriweatherFamily = try { FontFamily(Font(R.font.merriweather)) } catch (_: Throwable) { FontFamily.Serif }
    val spaceMonoFamily = try { FontFamily(Font(R.font.space_mono)) } catch (_: Throwable) { FontFamily.Monospace }
    val sourceSerif4Family = try { FontFamily(Font(R.font.source_serif_4)) } catch (_: Throwable) { FontFamily.Serif }
    val robotoSerifFamily = try { FontFamily(Font(R.font.roboto_serif)) } catch (_: Throwable) { FontFamily.Serif }
    val libreBaskervilleFamily = try { FontFamily(Font(R.font.libre_baskerville)) } catch (_: Throwable) { FontFamily.Serif }
    val cinzelFamily = try { FontFamily(Font(R.font.cinzel)) } catch (_: Throwable) { FontFamily.Serif }

    // Curated list of Google Fonts - Only the requested fonts
    val curatedGoogleFonts = listOf(
        GoogleFontItem("Space Grotesk", "Space Grotesk (Editorial Geometric)", isSerif = false, sampleText = "The architecture of digital reading and thought."),
        GoogleFontItem("Poppins", "Poppins (Friendly Geometric)", isSerif = false, sampleText = "Clean geometric proportions with rounded clarity."),
        GoogleFontItem("JetBrains Mono", "JetBrains Mono (Technical Monospace)", isSerif = false, sampleText = "Even horizontal tempo crafted for clarity and code."),
        GoogleFontItem("Inter", "Inter (Ultra-Clean Screen Sans)", isSerif = false, sampleText = "Precision typography crafted for high-density displays."),
        GoogleFontItem("DM Sans", "DM Sans (Minimalist Swiss Sans)", isSerif = false, sampleText = "Low-contrast geometric sans designed for small text sizes."),
        GoogleFontItem("Space Mono", "Space Mono (Retro-Futuristic Monospace)", isSerif = false, sampleText = "Mathematical character geometry with editorial charm."),
        GoogleFontItem("Lora", "Lora (Contemporary Book Serif)", isSerif = true, sampleText = "Memorable curves with moderate contrast and literary grace."),
        GoogleFontItem("Merriweather", "Merriweather (Sturdy Reading Serif)", isSerif = true, sampleText = "Pleasant reading on screens with open counters.")
    )

    val featuredFonts = curatedGoogleFonts

    val availableAppFonts = curatedGoogleFonts
    val availableHeadingFonts = curatedGoogleFonts
    val availableReadingFonts = curatedGoogleFonts

    private val fontCache = mutableMapOf<String, FontFamily>()

    fun getFontFamily(fontName: String, fallbackToSerif: Boolean = false): FontFamily {
        val trimmed = fontName.trim()
        if (trimmed.isBlank()) {
            return if (fallbackToSerif) loraFamily else spaceGroteskFamily
        }

        val normalized = trimmed.lowercase().replace(" ", "").replace("-", "").replace("_", "")

        // Map directly to bundled offline fonts for instant and reliable rendering
        return when {
            normalized.contains("spacegrotesk") -> spaceGroteskFamily
            normalized.contains("spacemono") -> spaceMonoFamily
            normalized.contains("plusjakarta") -> plusJakartaSansFamily
            normalized.contains("jetbrainsmono") -> jetbrainsMonoFamily
            normalized.contains("inter") -> interFamily
            normalized.contains("outfit") -> outfitFamily
            normalized.contains("dmsans") -> dmSansFamily
            normalized.contains("montserrat") -> montserratFamily
            normalized.contains("poppins") -> poppinsFamily
            normalized.contains("nunito") -> nunitoFamily
            normalized.contains("lora") -> loraFamily
            normalized.contains("playfair") -> playfairDisplayFamily
            normalized.contains("merriweather") -> merriweatherFamily
            normalized.contains("sourceserif") -> sourceSerif4Family
            normalized.contains("robotoserif") -> robotoSerifFamily
            normalized.contains("librebaskerville") || normalized.contains("baskerville") -> libreBaskervilleFamily
            normalized.contains("cinzel") -> cinzelFamily
            normalized == "serif" -> loraFamily
            normalized == "sansserif" || normalized == "sans" -> interFamily
            normalized == "monospace" || normalized == "mono" -> jetbrainsMonoFamily
            else -> {
                val defaultFallback = if (fallbackToSerif) loraFamily else spaceGroteskFamily
                fontCache.getOrPut(trimmed) {
                    try {
                        val googleFont = GoogleFont(trimmed)
                        FontFamily(
                            GoogleFontCompose(googleFont = googleFont, fontProvider = provider, weight = FontWeight.Normal),
                            GoogleFontCompose(googleFont = googleFont, fontProvider = provider, weight = FontWeight.Medium),
                            GoogleFontCompose(googleFont = googleFont, fontProvider = provider, weight = FontWeight.SemiBold),
                            GoogleFontCompose(googleFont = googleFont, fontProvider = provider, weight = FontWeight.Bold)
                        )
                    } catch (_: Throwable) {
                        defaultFallback
                    }
                }
            }
        }
    }
}

