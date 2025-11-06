package app.suhasdissa.clipframes.backend.models

import java.io.Serializable

data class VideoFilters(
    val brightness: Float = 0f, // -1.0 to 1.0
    val contrast: Float = 1f, // 0 to 3
    val saturation: Float = 1f, // 0 to 3
    val blur: Float = 0f, // 0 to 20
    val sharpen: Float = 0f, // 0 to 10
    val hue: Float = 0f // -180 to 180 degrees
) : Serializable {
    fun hasFilters(): Boolean {
        return brightness != 0f ||
                contrast != 1f ||
                saturation != 1f ||
                blur != 0f ||
                sharpen != 0f ||
                hue != 0f
    }

    fun toFFmpegFilter(): String {
        val filters = mutableListOf<String>()

        // Brightness and contrast (eq filter)
        if (brightness != 0f || contrast != 1f || saturation != 1f) {
            val brightnessValue = brightness // -1 to 1
            val contrastValue = contrast // 0 to 3
            val saturationValue = saturation // 0 to 3
            filters.add("eq=brightness=$brightnessValue:contrast=$contrastValue:saturation=$saturationValue")
        }

        // Hue adjustment
        if (hue != 0f) {
            filters.add("hue=h=$hue")
        }

        // Blur
        if (blur > 0f) {
            filters.add("boxblur=$blur:1")
        }

        // Sharpen
        if (sharpen > 0f) {
            val sharpenValue = sharpen / 10f * 5f // Scale to 0-5
            filters.add("unsharp=5:5:$sharpenValue:5:5:0")
        }

        return filters.joinToString(",")
    }
}
