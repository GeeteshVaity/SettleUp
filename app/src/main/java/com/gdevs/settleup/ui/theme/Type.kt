package com.gdevs.settleup.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.googlefonts.Font
import androidx.compose.ui.text.googlefonts.GoogleFont
import androidx.compose.ui.unit.sp
import com.gdevs.settleup.R

val provider = GoogleFont.Provider(
    providerAuthority = "com.google.android.gms.fonts",
    providerPackage = "com.google.android.gms",
    certificates = R.array.com_google_android_gms_fonts_certs
)

private val spaceGrotesk = GoogleFont("Space Grotesk")

private fun font(weight: FontWeight) = Font(
    googleFont = spaceGrotesk,
    fontProvider = provider,
    weight = weight
)

val settleUpFontFamily = FontFamily(
    font(FontWeight.Normal),
    font(FontWeight.Medium),
    font(FontWeight.SemiBold),
    font(FontWeight.Bold)
)

val bodyFontFamily = settleUpFontFamily
val displayFontFamily = settleUpFontFamily

private val base = Typography()

val AppTypography = Typography(
    displayLarge = base.displayLarge.copy(
        fontFamily = displayFontFamily,
        fontWeight = FontWeight.Bold,
        letterSpacing = (-1).sp
    ),
    displayMedium = base.displayMedium.copy(
        fontFamily = displayFontFamily,
        fontWeight = FontWeight.Bold,
        letterSpacing = (-0.5).sp
    ),
    displaySmall = base.displaySmall.copy(
        fontFamily = displayFontFamily,
        fontWeight = FontWeight.Bold
    ),
    headlineLarge = base.headlineLarge.copy(
        fontFamily = displayFontFamily,
        fontWeight = FontWeight.Bold,
        letterSpacing = (-0.5).sp
    ),
    headlineMedium = base.headlineMedium.copy(
        fontFamily = displayFontFamily,
        fontWeight = FontWeight.Bold
    ),
    headlineSmall = base.headlineSmall.copy(
        fontFamily = displayFontFamily,
        fontWeight = FontWeight.Bold
    ),
    titleLarge = base.titleLarge.copy(
        fontFamily = displayFontFamily,
        fontWeight = FontWeight.Bold
    ),
    titleMedium = base.titleMedium.copy(
        fontFamily = displayFontFamily,
        fontWeight = FontWeight.Bold
    ),
    titleSmall = base.titleSmall.copy(
        fontFamily = displayFontFamily,
        fontWeight = FontWeight.SemiBold
    ),
    bodyLarge = base.bodyLarge.copy(
        fontFamily = bodyFontFamily,
        fontWeight = FontWeight.Medium
    ),
    bodyMedium = base.bodyMedium.copy(
        fontFamily = bodyFontFamily,
        fontWeight = FontWeight.Medium
    ),
    bodySmall = base.bodySmall.copy(
        fontFamily = bodyFontFamily,
        fontWeight = FontWeight.Medium
    ),
    labelLarge = base.labelLarge.copy(
        fontFamily = bodyFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 15.sp
    ),
    labelMedium = base.labelMedium.copy(
        fontFamily = bodyFontFamily,
        fontWeight = FontWeight.Bold
    ),
    labelSmall = base.labelSmall.copy(
        fontFamily = bodyFontFamily,
        fontWeight = FontWeight.Bold
    )
)

val NeoStatNumberStyle: TextStyle = TextStyle(
    fontFamily = displayFontFamily,
    fontWeight = FontWeight.Bold,
    fontSize = 24.sp,
    letterSpacing = (-0.5).sp
)
