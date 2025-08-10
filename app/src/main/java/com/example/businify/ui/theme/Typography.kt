package com.example.businify.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.googlefonts.Font
import androidx.compose.ui.text.googlefonts.GoogleFont
import androidx.compose.ui.unit.sp
import com.example.businify.R

private val provider = GoogleFont.Provider(
    providerAuthority = "com.google.android.gms.fonts",
    providerPackage = "com.google.android.gms",
    certificates = R.array.com_google_android_gms_fonts_certs
)

private val ManropeFontName = GoogleFont("Manrope")

private val Manrope = FontFamily(
    Font(googleFont = ManropeFontName, fontProvider = provider, weight = FontWeight.W300),
    Font(googleFont = ManropeFontName, fontProvider = provider, weight = FontWeight.W400),
    Font(googleFont = ManropeFontName, fontProvider = provider, weight = FontWeight.W500),
    Font(googleFont = ManropeFontName, fontProvider = provider, weight = FontWeight.W600),
    Font(googleFont = ManropeFontName, fontProvider = provider, weight = FontWeight.W700),
    Font(googleFont = ManropeFontName, fontProvider = provider, weight = FontWeight.W800)
)

val AppTypography = Typography(
    displayLarge = TextStyle(fontFamily = Manrope, fontWeight = FontWeight.W400, fontSize = 57.sp),
    displayMedium = TextStyle(fontFamily = Manrope, fontWeight = FontWeight.W400, fontSize = 45.sp),
    displaySmall = TextStyle(fontFamily = Manrope, fontWeight = FontWeight.W400, fontSize = 36.sp),

    headlineLarge = TextStyle(fontFamily = Manrope, fontWeight = FontWeight.W600, fontSize = 32.sp),
    headlineMedium = TextStyle(fontFamily = Manrope, fontWeight = FontWeight.W600, fontSize = 28.sp),
    headlineSmall = TextStyle(fontFamily = Manrope, fontWeight = FontWeight.W600, fontSize = 24.sp),

    titleLarge = TextStyle(fontFamily = Manrope, fontWeight = FontWeight.W600, fontSize = 22.sp),
    titleMedium = TextStyle(fontFamily = Manrope, fontWeight = FontWeight.W600, fontSize = 16.sp),
    titleSmall = TextStyle(fontFamily = Manrope, fontWeight = FontWeight.W500, fontSize = 14.sp),

    bodyLarge = TextStyle(fontFamily = Manrope, fontWeight = FontWeight.W400, fontSize = 16.sp),
    bodyMedium = TextStyle(fontFamily = Manrope, fontWeight = FontWeight.W400, fontSize = 14.sp),
    bodySmall = TextStyle(fontFamily = Manrope, fontWeight = FontWeight.W400, fontSize = 12.sp),

    labelLarge = TextStyle(fontFamily = Manrope, fontWeight = FontWeight.W500, fontSize = 14.sp),
    labelMedium = TextStyle(fontFamily = Manrope, fontWeight = W500, fontSize = 12.sp),
    labelSmall = TextStyle(fontFamily = Manrope, fontWeight = FontWeight.W500, fontSize = 11.sp)
)
