package app.suhasdissa.clipframes.backend.models

import java.io.Serializable

data class AudioFilters(
    val normalize: Boolean = false,
    val volume: Float = 1f, // 0 to 3 (1 = 100%)
    val fadeIn: Float = 0f, // seconds
    val fadeOut: Float = 0f // seconds
) : Serializable {
    fun hasFilters(): Boolean {
        return normalize || volume != 1f || fadeIn > 0f || fadeOut > 0f
    }

    fun toFFmpegFilter(): String {
        val filters = mutableListOf<String>()

        // Normalization
        if (normalize) {
            filters.add("loudnorm")
        }

        // Volume adjustment
        if (volume != 1f) {
            filters.add("volume=$volume")
        }

        // Fade in
        if (fadeIn > 0f) {
            filters.add("afade=t=in:st=0:d=$fadeIn")
        }

        // Fade out (needs duration, will be set during processing)
        if (fadeOut > 0f) {
            filters.add("afade=t=out:d=$fadeOut")
        }

        return filters.joinToString(",")
    }
}
