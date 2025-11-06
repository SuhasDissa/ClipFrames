package app.suhasdissa.clipframes.backend.models

import java.io.Serializable

data class VideoQuality(
    val resolution: Resolution? = null,
    val bitrate: String? = null, // e.g., "2M", "5M", "10M"
    val framerate: Int? = null, // e.g., 24, 30, 60
    val crf: Int? = null // Constant Rate Factor (0-51, lower is better quality)
) : Serializable

data class Resolution(
    val width: Int,
    val height: Int,
    val name: String
) : Serializable {
    override fun toString(): String = "$name ($width×$height)"
}

object ResolutionPresets {
    val all = listOf(
        Resolution(7680, 4320, "8K"),
        Resolution(3840, 2160, "4K"),
        Resolution(2560, 1440, "2K"),
        Resolution(1920, 1080, "1080p"),
        Resolution(1280, 720, "720p"),
        Resolution(854, 480, "480p"),
        Resolution(640, 360, "360p"),
        Resolution(426, 240, "240p")
    )
}

data class BitratePreset(
    val value: String,
    val name: String,
    val description: String
) {
    override fun toString(): String = name
}

object BitratePresets {
    val video = listOf(
        BitratePreset("20M", "Ultra High", "20 Mbps"),
        BitratePreset("10M", "High", "10 Mbps"),
        BitratePreset("5M", "Medium", "5 Mbps"),
        BitratePreset("2M", "Low", "2 Mbps"),
        BitratePreset("1M", "Very Low", "1 Mbps")
    )

    val audio = listOf(
        BitratePreset("320k", "Ultra High", "320 kbps"),
        BitratePreset("192k", "High", "192 kbps"),
        BitratePreset("128k", "Medium", "128 kbps"),
        BitratePreset("96k", "Low", "96 kbps"),
        BitratePreset("64k", "Very Low", "64 kbps")
    )
}

object FrameratePresets {
    val all = listOf(15, 24, 25, 30, 48, 50, 60, 120)
}

data class CRFPreset(
    val value: Int,
    val name: String,
    val description: String
) {
    override fun toString(): String = name
}

object CRFPresets {
    val all = listOf(
        CRFPreset(18, "Excellent", "Visually lossless"),
        CRFPreset(23, "High", "Default quality"),
        CRFPreset(28, "Medium", "Balanced"),
        CRFPreset(32, "Low", "Small file size"),
        CRFPreset(36, "Very Low", "Maximum compression")
    )
}
