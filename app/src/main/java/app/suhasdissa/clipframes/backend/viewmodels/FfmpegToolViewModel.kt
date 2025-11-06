package app.suhasdissa.clipframes.backend.viewmodels

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.ServiceConnection
import android.net.Uri
import android.os.IBinder
import android.util.Log
import android.widget.Toast
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.core.content.ContextCompat
import androidx.lifecycle.ViewModel
import app.suhasdissa.clipframes.backend.models.AudioCodec
import app.suhasdissa.clipframes.backend.models.AudioFilters
import app.suhasdissa.clipframes.backend.models.FFMPEGCommand
import app.suhasdissa.clipframes.backend.models.FFMPEGStatus
import app.suhasdissa.clipframes.backend.models.ReverseData
import app.suhasdissa.clipframes.backend.models.SpeedData
import app.suhasdissa.clipframes.backend.models.TrimTimestamps
import app.suhasdissa.clipframes.backend.models.VideoCodec
import app.suhasdissa.clipframes.backend.models.VideoExtensions
import app.suhasdissa.clipframes.backend.models.VideoFilters
import app.suhasdissa.clipframes.backend.models.VideoQuality
import app.suhasdissa.clipframes.backend.models.VideoTransform
import app.suhasdissa.clipframes.backend.services.FFMPEGService
import app.suhasdissa.clipframes.backend.services.FFMPEGServiceImpl

class FfmpegToolViewModel : ViewModel() {
    var inputFile by mutableStateOf<Uri?>(null)

    var ffmpegStatus by mutableStateOf<FFMPEGStatus?>(null)

    var audioCodec by mutableStateOf<AudioCodec?>(null)

    var videoCodec by mutableStateOf<VideoCodec?>(null)

    var reverseData by mutableStateOf<ReverseData?>(null)

    var speedData by mutableStateOf<SpeedData?>(null)

    var trimTimestamps by mutableStateOf<TrimTimestamps?>(null)

    var fileExtension by mutableStateOf(VideoExtensions.all.first())

    // New advanced features
    var videoFilters by mutableStateOf<VideoFilters?>(null)

    var videoQuality by mutableStateOf<VideoQuality?>(null)

    var videoTransform by mutableStateOf<VideoTransform?>(null)

    var audioFilters by mutableStateOf<AudioFilters?>(null)

    var audioBitrate by mutableStateOf<String?>(null)

    var videoBitrate by mutableStateOf<String?>(null)

    // var trimThumbnails by mutableStateOf(listOf<ImageBitmap>())

    private val connection = object : ServiceConnection {
        override fun onServiceConnected(className: ComponentName, service: IBinder) {
            val ffmpegService = (service as FFMPEGService.LocalBinder).getService()
            (ffmpegService as FFMPEGServiceImpl).onFFMPEGStatus = {
                ffmpegStatus = it
            }
        }

        override fun onServiceDisconnected(name: ComponentName?) {
        }
    }

    fun startConverter(context: Context) {
        inputFile?.let { inputFile ->
            val ffmpegParameters = FFMPEGCommand(
                inputFile.toString(),
                videoCodec = videoCodec?.codec,
                audioCodec = audioCodec?.codec,
                extension = fileExtension.extension,
                reverse = reverseData,
                speed = speedData,
                trimTimestamps = trimTimestamps,
                videoFilters = videoFilters,
                videoQuality = videoQuality,
                videoTransform = videoTransform,
                audioFilters = audioFilters,
                audioBitrate = audioBitrate,
                videoBitrate = videoBitrate
            )
            val serviceIntent = Intent(context, FFMPEGServiceImpl::class.java)
            serviceIntent.putExtra("command", ffmpegParameters)
            Log.d("ViewModel", "Service Intent Sending...")
            startconverterService(context, serviceIntent)
        } ?: {
            Toast.makeText(context, "Failed Opening File", Toast.LENGTH_SHORT)
        }
    }

    fun resetToDefaults() {
        audioCodec = null
        videoCodec = null
        reverseData = null
        speedData = null
        trimTimestamps = null
        videoFilters = null
        videoQuality = null
        videoTransform = null
        audioFilters = null
        audioBitrate = null
        videoBitrate = null
        fileExtension = VideoExtensions.all.first()
    }

    /*
    fun loadThumbnailList(context: Context) {
        viewModelScope.launch {
            inputFile?.let {
                val thumbnailLoader = ThumbnailLoader()
                trimThumbnails = thumbnailLoader.loadThumbnails(context, it).map { bitmap ->
                    bitmap.asImageBitmap()
                }
            }
        }
    }
     */

    private fun startconverterService(context: Context, intent: Intent) {
        runCatching {
            context.unbindService(connection)
        }
        runCatching {
            context.stopService(Intent(context, FFMPEGServiceImpl::class.java))
        }

        ContextCompat.startForegroundService(context, intent)
        context.bindService(intent, connection, Context.BIND_AUTO_CREATE)
    }
}
