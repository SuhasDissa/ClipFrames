package app.suhasdissa.clipframes.backend.models

import java.io.Serializable

data class VideoTransform(
    val rotation: Rotation = Rotation.NONE,
    val flipHorizontal: Boolean = false,
    val flipVertical: Boolean = false
) : Serializable {
    fun hasTransform(): Boolean {
        return rotation != Rotation.NONE || flipHorizontal || flipVertical
    }

    fun toFFmpegFilter(): String {
        val filters = mutableListOf<String>()

        // Rotation
        when (rotation) {
            Rotation.ROTATE_90 -> filters.add("transpose=1")
            Rotation.ROTATE_180 -> filters.add("transpose=1,transpose=1")
            Rotation.ROTATE_270 -> filters.add("transpose=2")
            Rotation.NONE -> {}
        }

        // Flip
        if (flipHorizontal) {
            filters.add("hflip")
        }
        if (flipVertical) {
            filters.add("vflip")
        }

        return filters.joinToString(",")
    }
}

enum class Rotation(val displayName: String) {
    NONE("None"),
    ROTATE_90("90° Clockwise"),
    ROTATE_180("180°"),
    ROTATE_270("270° Clockwise")
}
