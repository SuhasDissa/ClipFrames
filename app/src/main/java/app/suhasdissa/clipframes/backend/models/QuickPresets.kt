package app.suhasdissa.clipframes.backend.models

import app.suhasdissa.clipframes.backend.viewmodels.FfmpegToolViewModel

data class QuickPreset(
    val id: String,
    val name: String,
    val description: String,
    val category: PresetCategory,
    val configure: (FfmpegToolViewModel) -> Unit
)

enum class PresetCategory(val displayName: String) {
    QUICK_CONVERT("Quick Convert"),
    COMPRESS("Compress"),
    EXTRACT("Extract"),
    SOCIAL_MEDIA("Social Media"),
    EFFECTS("Effects"),
    ADVANCED("Advanced")
}

object QuickPresets {
    val videoPresets = listOf(
        QuickPreset(
            id = "convert_mp4",
            name = "Convert to MP4",
            description = "Convert any video to MP4 (H.264)",
            category = PresetCategory.QUICK_CONVERT
        ) { vm ->
            vm.videoCodec = VideoCodecs.all.first { it.codec == "libx264" }
            vm.fileExtension = VideoExtensions.all.first { it.extension == "mp4" }
        },
        QuickPreset(
            id = "compress_video",
            name = "Compress Video",
            description = "Reduce file size with balanced quality",
            category = PresetCategory.COMPRESS
        ) { vm ->
            vm.videoCodec = VideoCodecs.all.first { it.codec == "libx265" }
            vm.videoQuality = VideoQuality(
                resolution = ResolutionPresets.all.first { it.height == 720 },
                crf = 28
            )
            vm.fileExtension = VideoExtensions.all.first { it.extension == "mp4" }
        },
        QuickPreset(
            id = "extract_audio",
            name = "Extract Audio",
            description = "Extract audio track from video",
            category = PresetCategory.EXTRACT
        ) { vm ->
            vm.audioCodec = AudioCodecs.all.first { it.codec == "aac" }
            vm.fileExtension = AudioExtensions.all.first { it.extension == "mp3" }
            vm.videoCodec = null // Audio only
        },
        QuickPreset(
            id = "instagram_story",
            name = "Instagram Story",
            description = "9:16 format, optimized for Stories",
            category = PresetCategory.SOCIAL_MEDIA
        ) { vm ->
            vm.videoCodec = VideoCodecs.all.first { it.codec == "libx264" }
            vm.videoQuality = VideoQuality(
                resolution = Resolution(1080, 1920, "9:16"),
                framerate = 30,
                bitrate = "5M"
            )
            vm.fileExtension = VideoExtensions.all.first { it.extension == "mp4" }
        },
        QuickPreset(
            id = "youtube_1080p",
            name = "YouTube 1080p",
            description = "Optimized for YouTube uploads",
            category = PresetCategory.SOCIAL_MEDIA
        ) { vm ->
            vm.videoCodec = VideoCodecs.all.first { it.codec == "libx264" }
            vm.videoQuality = VideoQuality(
                resolution = ResolutionPresets.all.first { it.height == 1080 },
                framerate = 30,
                bitrate = "8M"
            )
            vm.audioCodec = AudioCodecs.all.first { it.codec == "aac" }
            vm.fileExtension = VideoExtensions.all.first { it.extension == "mp4" }
        },
        QuickPreset(
            id = "create_gif",
            name = "Create GIF",
            description = "Convert to animated GIF",
            category = PresetCategory.EFFECTS
        ) { vm ->
            vm.videoCodec = VideoCodecs.all.first { it.codec == "gif" }
            vm.videoQuality = VideoQuality(
                resolution = ResolutionPresets.all.first { it.height == 480 },
                framerate = 15
            )
            vm.fileExtension = VideoExtensions.all.first { it.extension == "gif" }
        },
        QuickPreset(
            id = "slow_motion",
            name = "Slow Motion",
            description = "Create 0.5x slow motion video",
            category = PresetCategory.EFFECTS
        ) { vm ->
            vm.speedData = SpeedData(speed = 0.5f, audio = true, video = true)
            vm.videoCodec = VideoCodecs.all.first { it.codec == "libx264" }
            vm.fileExtension = VideoExtensions.all.first { it.extension == "mp4" }
        },
        QuickPreset(
            id = "time_lapse",
            name = "Time Lapse",
            description = "Create 2x time lapse video",
            category = PresetCategory.EFFECTS
        ) { vm ->
            vm.speedData = SpeedData(speed = 2f, audio = false, video = true)
            vm.videoCodec = VideoCodecs.all.first { it.codec == "libx264" }
            vm.fileExtension = VideoExtensions.all.first { it.extension == "mp4" }
        },
        QuickPreset(
            id = "high_quality",
            name = "High Quality",
            description = "Maximum quality, larger file size",
            category = PresetCategory.ADVANCED
        ) { vm ->
            vm.videoCodec = VideoCodecs.all.first { it.codec == "libx265" }
            vm.videoQuality = VideoQuality(crf = 18)
            vm.fileExtension = VideoExtensions.all.first { it.extension == "mp4" }
        }
    )

    val audioPresets = listOf(
        QuickPreset(
            id = "convert_mp3",
            name = "Convert to MP3",
            description = "Convert any audio to MP3",
            category = PresetCategory.QUICK_CONVERT
        ) { vm ->
            vm.audioCodec = AudioCodecs.all.first { it.codec == "aac" }
            vm.fileExtension = AudioExtensions.all.first { it.extension == "mp3" }
        },
        QuickPreset(
            id = "high_quality_audio",
            name = "High Quality Audio",
            description = "320 kbps audio quality",
            category = PresetCategory.ADVANCED
        ) { vm ->
            vm.audioCodec = AudioCodecs.all.first { it.codec == "aac" }
            vm.audioBitrate = "320k"
            vm.fileExtension = AudioExtensions.all.first { it.extension == "mp3" }
        },
        QuickPreset(
            id = "compress_audio",
            name = "Compress Audio",
            description = "Reduce file size, good quality",
            category = PresetCategory.COMPRESS
        ) { vm ->
            vm.audioCodec = AudioCodecs.all.first { it.codec == "libopus" }
            vm.audioBitrate = "96k"
            vm.fileExtension = AudioExtensions.all.first { it.extension == "opus" }
        },
        QuickPreset(
            id = "normalize_audio",
            name = "Normalize Audio",
            description = "Balance audio levels",
            category = PresetCategory.EFFECTS
        ) { vm ->
            vm.audioFilters = AudioFilters(normalize = true)
            vm.audioCodec = AudioCodecs.all.first { it.codec == "aac" }
            vm.fileExtension = AudioExtensions.all.first { it.extension == "mp3" }
        }
    )
}
