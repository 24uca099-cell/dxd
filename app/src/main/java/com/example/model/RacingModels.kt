package com.example.model

import androidx.annotation.DrawableRes
import androidx.compose.ui.graphics.Color

enum class RacingSection(val label: String) {
    HOME("Home"),
    SUPERCARS("Supercars"),
    RACING("Racing"),
    TRACKS("Tracks"),
    CUSTOMIZATION("Customization"),
    LEADERBOARD("Leaderboard"),
    GALLERY("Gallery"),
    ABOUT("About"),
    CONTACT("Contact"),
}

enum class SupercarCategory(val label: String) {
    ALL("All"),
    HYPERCAR("Hypercar"),
    TRACK("Track"),
    STREET("Street"),
}

data class Supercar(
    val id: String,
    val brand: String,
    val model: String,
    val category: SupercarCategory,
    val topSpeedKmh: Int,
    val zeroToHundredSec: String,
    val horsepower: Int,
    val engine: String,
    val weightKg: Int,
    val drivetrain: String,
    val accentColor: Color,
    @DrawableRes val imageRes: Int,
    val tagline: String,
    val description: String,
)

data class TrackPoint(val x: Float, val y: Float)

data class RacingTrack(
    val id: String,
    val name: String,
    val country: String,
    val lengthKm: String,
    val turns: Int,
    val lapRecord: String,
    val surface: String,
    val difficulty: String,
    val accentColor: Color,
    @DrawableRes val imageRes: Int,
    val description: String,
    val layoutPoints: List<TrackPoint>,
)

enum class WheelStyle(val label: String, val gripBonus: Int) {
    TURBINE_FORGED("Turbine Forged", 4),
    CARBON_AERO("Carbon Aero", 6),
    SPLIT_TEN_SPOKE("10-Spoke Alloy", 3),
    DEEP_DISH_TRACK("Deep Dish Slick", 7),
}

enum class NeonOption(val label: String, val color: Color) {
    NONE("Stealth Off", Color.Transparent),
    NEON_RED("Crimson Pulse", Color(0xFFFF1E3C)),
    ELECTRIC_BLUE("Electric Cyan", Color(0xFF00E5FF)),
    RACING_ORANGE("Solar Flare", Color(0xFFFF6B00)),
    HYPER_VIOLET("Apex Violet", Color(0xFFB517FF)),
}

enum class SpoilerStyle(val label: String, val downforceBonus: Int) {
    STOCK_LIP("Active Lip", 2),
    GT_CARBON_WING("GT Carbon Wing", 6),
    SWAN_NECK_DRS("Swan-Neck DRS", 9),
    DUCKTAIL_AERO("Street Ducktail", 4),
}

data class PaintFinish(
    val name: String,
    val primary: Color,
    val secondary: Color,
)

data class CarCustomization(
    val paint: PaintFinish,
    val wheelStyle: WheelStyle,
    val neon: NeonOption,
    val spoiler: SpoilerStyle,
)

data class LeaderboardEntry(
    val rank: Int,
    val driverName: String,
    val teamTag: String,
    val carName: String,
    val trackName: String,
    val points: Int,
    val bestLap: String,
    val isUser: Boolean = false,
)

enum class GalleryCategory(val label: String) {
    ALL("All Shots"),
    WALLPAPERS("Supercar Wallpapers"),
    RACING_ACTION("Racing Action"),
    DRIFT("Drift Cars"),
}

data class GalleryItem(
    val id: String,
    val title: String,
    val subtitle: String,
    val category: GalleryCategory,
    @DrawableRes val imageRes: Int,
    val accentColor: Color,
)

data class ContactFormState(
    val name: String = "",
    val email: String = "",
    val message: String = "",
    val errorMessage: String? = null,
    val submitted: Boolean = false,
)
