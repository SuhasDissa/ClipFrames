package app.suhasdissa.clipframes.backend.util

import android.content.Context
import android.util.Log
import androidx.core.net.toUri
import app.suhasdissa.clipframes.backend.models.FFMPEGCommand
import app.suhasdissa.clipframes.backend.models.FFMPEGStatus
import com.arthenica.ffmpegkit.FFmpegKit
import com.arthenica.ffmpegkit.FFmpegKitConfig
import com.arthenica.ffmpegkit.Statistics

object FFMPEGUtil {
    fun processCommand(
        context: Context,
        onFinished: (FFMPEGStatus) -> Unit,
        command: FFMPEGCommand,
        onStatistics: (Statistics) -> Unit
    ) {
        val inputFilePath =
            FFmpegKitConfig.getSafParameterForRead(context, command.inputFile.toUri())
        val outputFIleUri =
            StorageHelper.getOutputFile(context, command.extension, "ClipFrames").uri
        val outputFIlePath =
            FFmpegKitConfig.getSafParameterForWrite(context, outputFIleUri)

        var ffmpegCommand = ""

        // Trimming (before input)
        command.trimTimestamps?.let {
            ffmpegCommand += "-ss ${it.startTimeStamp} -to ${it.endTimeStamp} "
        }

        // Build video filter chain
        val videoFilters = mutableListOf<String>()

        // Speed adjustment for video
        command.speed?.let {
            if (it.video) {
                val videoSpeed = 1 / it.speed
                videoFilters.add("setpts=${String.format("%.2f", videoSpeed)}*PTS")
            }
        }

        // Video filters (brightness, contrast, saturation, etc.)
        command.videoFilters?.let {
            if (it.hasFilters()) {
                videoFilters.add(it.toFFmpegFilter())
            }
        }

        // Video transform (rotation, flip)
        command.videoTransform?.let {
            if (it.hasTransform()) {
                videoFilters.add(it.toFFmpegFilter())
            }
        }

        // Resolution scaling
        command.videoQuality?.resolution?.let {
            videoFilters.add("scale=${it.width}:${it.height}")
        }

        // Reverse video
        command.reverse?.let {
            if (it.video) {
                videoFilters.add("reverse")
            }
        }

        // Apply video filters if any
        if (videoFilters.isNotEmpty()) {
            ffmpegCommand += "-vf \"${videoFilters.joinToString(",")}\" "
        }

        // Build audio filter chain
        val audioFilters = mutableListOf<String>()

        // Speed adjustment for audio
        command.speed?.let {
            if (it.audio) {
                val audioSpeed = it.speed
                audioFilters.add("atempo=${String.format("%.2f", audioSpeed)}")
            }
        }

        // Audio filters (normalize, volume, fade)
        command.audioFilters?.let {
            if (it.hasFilters()) {
                audioFilters.add(it.toFFmpegFilter())
            }
        }

        // Reverse audio
        command.reverse?.let {
            if (it.audio) {
                audioFilters.add("areverse")
            }
        }

        // Apply audio filters if any
        if (audioFilters.isNotEmpty()) {
            ffmpegCommand += "-af \"${audioFilters.joinToString(",")}\" "
        }

        // Video codec
        command.videoCodec?.let {
            ffmpegCommand += "-c:v $it "

            // CRF (Constant Rate Factor) for x264/x265
            if ((it == "libx264" || it == "libx265") && command.videoQuality?.crf != null) {
                ffmpegCommand += "-crf ${command.videoQuality.crf} "
            }
        }

        // Audio codec
        command.audioCodec?.let {
            ffmpegCommand += "-c:a $it "
        }

        // Video bitrate
        command.videoBitrate?.let {
            ffmpegCommand += "-b:v $it "
        } ?: command.videoQuality?.bitrate?.let {
            ffmpegCommand += "-b:v $it "
        }

        // Audio bitrate
        command.audioBitrate?.let {
            ffmpegCommand += "-b:a $it "
        }

        // Frame rate
        command.videoQuality?.framerate?.let {
            ffmpegCommand += "-r $it "
        }

        val finalCommand = "-i $inputFilePath $ffmpegCommand $outputFIlePath"
        Log.e("FFMPEG COMMAND", finalCommand)
        ffmpegExecute(finalCommand, onFinished, onStatistics)
    }

    private fun ffmpegExecute(
        ffmpegCommand: String,
        onFinished: (FFMPEGStatus) -> Unit,
        onStatistics: (Statistics) -> Unit
    ) {
        Log.d(
            "FFMPEG Command",
            ffmpegCommand
        )
        FFmpegKit.executeAsync(
            ffmpegCommand,
            { session ->
                Log.d(
                    "FFMPEG Stopped",
                    "FFmpeg process exited with state ${session.state} and rc ${session.returnCode}"
                )
                val sessionResult =
                    if (session.returnCode.isValueCancel) {
                        FFMPEGStatus.Cancelled
                    } else if (session.returnCode.isValueSuccess) {
                        FFMPEGStatus.Success
                    } else {
                        FFMPEGStatus.Error
                    }
                onFinished(sessionResult)
            },
            {
                Log.d(
                    "FFMPEG Log",
                    it.message
                )
            },
            {
                onStatistics(it)
            }
        )
    }
}
