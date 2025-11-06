package app.suhasdissa.clipframes.ui.screens.videotools

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import app.suhasdissa.clipframes.backend.models.*
import app.suhasdissa.clipframes.backend.viewmodels.FfmpegToolViewModel
import app.suhasdissa.clipframes.ui.components.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VideoEditorScreen(videoViewModel: FfmpegToolViewModel = viewModel()) {
    val context = LocalContext.current
    var showTrimmer by remember { mutableStateOf(false) }
    var showPresets by remember { mutableStateOf(false) }
    var fileExtensionDialog by remember { mutableStateOf(false) }

    // Launcher for file selection
    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { result ->
        result?.let { uri ->
            videoViewModel.inputFile = uri
        }
    }

    LaunchedEffect(Unit) {
        if (videoViewModel.inputFile == null) {
            launcher.launch(arrayOf("video/*"))
        }
    }

    // File extension dialog
    if (fileExtensionDialog) {
        FileExtensionDialog(
            onSubmitButtonClick = {
                videoViewModel.fileExtension = it
                fileExtensionDialog = false
            },
            onDismissRequest = { fileExtensionDialog = false },
            defaultExtension = videoViewModel.fileExtension,
            allExtensions = AudioExtensions.all + VideoExtensions.all
        )
    }

    // Presets dialog
    if (showPresets) {
        PresetSelectionDialog(
            presets = QuickPresets.videoPresets,
            onPresetSelected = { preset ->
                preset.configure(videoViewModel)
                showPresets = false
            },
            onDismissRequest = { showPresets = false }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Video Editor") },
                actions = {
                    IconButton(onClick = { videoViewModel.resetToDefaults() }) {
                        Icon(Icons.Default.Refresh, "Reset")
                    }
                }
            )
        }
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Video Player
            videoViewModel.inputFile?.let { uri ->
                item {
                    VideoPlayer(uri = uri)
                }
            }

            // Quick Presets Button
            item {
                Button(
                    onClick = { showPresets = true },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Use Quick Preset")
                }
            }

            // Basic Options - Always Visible
            item {
                Text(
                    "Basic Options",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            // Output Format
            item {
                Column {
                    Text("Output Format:", style = MaterialTheme.typography.titleMedium)
                    Spacer(modifier = Modifier.height(8.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(items = VideoExtensions.all) { ext ->
                            FilterChip(
                                selected = videoViewModel.fileExtension == ext,
                                onClick = { videoViewModel.fileExtension = ext },
                                label = { Text(ext.name) }
                            )
                        }
                        item {
                            FilterChip(
                                selected = false,
                                onClick = { fileExtensionDialog = true },
                                label = { Text("More...") }
                            )
                        }
                    }
                }
            }

            // Video Codec
            item {
                CollapsibleSection(
                    title = "Video Codec",
                    description = "Choose video compression format"
                ) {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(items = VideoCodecs.all) { codec ->
                            FilterChip(
                                selected = videoViewModel.videoCodec == codec,
                                onClick = { videoViewModel.videoCodec = codec },
                                label = { Text(codec.name) }
                            )
                        }
                    }
                }
            }

            // Audio Codec
            item {
                CollapsibleSection(
                    title = "Audio Codec",
                    description = "Choose audio compression format"
                ) {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(items = AudioCodecs.all) { codec ->
                            FilterChip(
                                selected = videoViewModel.audioCodec == codec,
                                onClick = { videoViewModel.audioCodec = codec },
                                label = { Text(codec.name) }
                            )
                        }
                    }
                }
            }

            // Advanced Options Header
            item {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    "Advanced Options",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            // Video Quality Section
            item {
                VideoQualitySection(videoViewModel)
            }

            // Video Filters Section
            item {
                VideoFiltersSection(videoViewModel)
            }

            // Video Transform Section
            item {
                VideoTransformSection(videoViewModel)
            }

            // Audio Filters Section
            item {
                AudioFiltersSection(videoViewModel)
            }

            // Speed Section
            item {
                SpeedSection(videoViewModel)
            }

            // Trim Section
            item {
                TrimSection(
                    videoViewModel = videoViewModel,
                    onOpenTrimmer = { showTrimmer = true }
                )
            }

            // Reverse Section
            item {
                ReverseSection(videoViewModel)
            }

            // Start Button
            item {
                Button(
                    onClick = { videoViewModel.startConverter(context) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 16.dp)
                ) {
                    Text("Convert Video")
                }
            }
        }
    }

    // Trimmer Dialog
    if (showTrimmer) {
        VideoTrimmerScreen(onDismissRequest = { showTrimmer = false })
    }

    // Status Dialog
    videoViewModel.ffmpegStatus?.let { status ->
        AlertDialog(
            onDismissRequest = {
                if (status !is FFMPEGStatus.Running) {
                    videoViewModel.ffmpegStatus = null
                }
            },
            confirmButton = {
                Button(
                    onClick = { videoViewModel.ffmpegStatus = null },
                    enabled = status !is FFMPEGStatus.Running
                ) {
                    Text("Close")
                }
            },
            title = { Text("Conversion Status") },
            text = { ConverterStatusDisplay(status = status) }
        )
    }
}

@Composable
fun VideoQualitySection(viewModel: FfmpegToolViewModel) {
    var enabled by remember { mutableStateOf(false) }
    var resolution by remember { mutableStateOf<Resolution?>(null) }
    var framerate by remember { mutableStateOf<Int?>(null) }
    var bitrate by remember { mutableStateOf<String?>(null) }
    var crf by remember { mutableStateOf<Int?>(null) }

    CollapsibleSection(
        title = "Video Quality",
        description = "Resolution, bitrate, frame rate, and quality settings"
    ) {
        // Resolution
        Column {
            Text("Resolution", style = MaterialTheme.typography.titleSmall)
            Spacer(modifier = Modifier.height(4.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                item {
                    FilterChip(
                        selected = resolution == null,
                        onClick = { resolution = null },
                        label = { Text("Original") }
                    )
                }
                items(ResolutionPresets.all) { res ->
                    FilterChip(
                        selected = resolution == res,
                        onClick = { resolution = res },
                        label = { Text(res.name) }
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Frame Rate
        Column {
            Text("Frame Rate", style = MaterialTheme.typography.titleSmall)
            Spacer(modifier = Modifier.height(4.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                item {
                    FilterChip(
                        selected = framerate == null,
                        onClick = { framerate = null },
                        label = { Text("Original") }
                    )
                }
                items(FrameratePresets.all) { fps ->
                    FilterChip(
                        selected = framerate == fps,
                        onClick = { framerate = fps },
                        label = { Text("${fps}fps") }
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // CRF (Quality)
        Column {
            Text("Quality (CRF)", style = MaterialTheme.typography.titleSmall)
            Text(
                "Lower values = better quality, larger file size",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(4.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                item {
                    FilterChip(
                        selected = crf == null,
                        onClick = { crf = null },
                        label = { Text("Default") }
                    )
                }
                items(CRFPresets.all) { preset ->
                    FilterChip(
                        selected = crf == preset.value,
                        onClick = { crf = preset.value },
                        label = { Text(preset.name) }
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Bitrate
        Column {
            Text("Video Bitrate", style = MaterialTheme.typography.titleSmall)
            Spacer(modifier = Modifier.height(4.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                item {
                    FilterChip(
                        selected = bitrate == null,
                        onClick = { bitrate = null },
                        label = { Text("Auto") }
                    )
                }
                items(BitratePresets.video) { preset ->
                    FilterChip(
                        selected = bitrate == preset.value,
                        onClick = { bitrate = preset.value },
                        label = { Text(preset.name) }
                    )
                }
            }
        }

        // Apply settings
        LaunchedEffect(resolution, framerate, bitrate, crf) {
            viewModel.videoQuality = if (resolution != null || framerate != null || bitrate != null || crf != null) {
                VideoQuality(
                    resolution = resolution,
                    framerate = framerate,
                    bitrate = bitrate,
                    crf = crf
                )
            } else null
        }
    }
}

@Composable
fun VideoFiltersSection(viewModel: FfmpegToolViewModel) {
    var brightness by remember { mutableStateOf(0f) }
    var contrast by remember { mutableStateOf(1f) }
    var saturation by remember { mutableStateOf(1f) }
    var blur by remember { mutableStateOf(0f) }
    var sharpen by remember { mutableStateOf(0f) }
    var hue by remember { mutableStateOf(0f) }

    CollapsibleSection(
        title = "Video Filters",
        description = "Adjust brightness, contrast, saturation, and more"
    ) {
        FilterSlider(
            label = "Brightness",
            value = brightness,
            onValueChange = { brightness = it },
            valueRange = -1f..1f,
            valueFormatter = { "%.2f".format(it) }
        )

        FilterSlider(
            label = "Contrast",
            value = contrast,
            onValueChange = { contrast = it },
            valueRange = 0f..3f,
            valueFormatter = { "%.2f".format(it) }
        )

        FilterSlider(
            label = "Saturation",
            value = saturation,
            onValueChange = { saturation = it },
            valueRange = 0f..3f,
            valueFormatter = { "%.2f".format(it) }
        )

        FilterSlider(
            label = "Hue",
            value = hue,
            onValueChange = { hue = it },
            valueRange = -180f..180f,
            valueFormatter = { "${it.toInt()}°" }
        )

        FilterSlider(
            label = "Blur",
            value = blur,
            onValueChange = { blur = it },
            valueRange = 0f..20f,
            valueFormatter = { "%.1f".format(it) }
        )

        FilterSlider(
            label = "Sharpen",
            value = sharpen,
            onValueChange = { sharpen = it },
            valueRange = 0f..10f,
            valueFormatter = { "%.1f".format(it) }
        )

        // Apply filters
        LaunchedEffect(brightness, contrast, saturation, blur, sharpen, hue) {
            val filters = VideoFilters(brightness, contrast, saturation, blur, sharpen, hue)
            viewModel.videoFilters = if (filters.hasFilters()) filters else null
        }
    }
}

@Composable
fun VideoTransformSection(viewModel: FfmpegToolViewModel) {
    var rotation by remember { mutableStateOf(Rotation.NONE) }
    var flipHorizontal by remember { mutableStateOf(false) }
    var flipVertical by remember { mutableStateOf(false) }

    CollapsibleSection(
        title = "Video Transform",
        description = "Rotate and flip video"
    ) {
        // Rotation
        Column {
            Text("Rotation", style = MaterialTheme.typography.titleSmall)
            Spacer(modifier = Modifier.height(4.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(Rotation.values()) { rot ->
                    FilterChip(
                        selected = rotation == rot,
                        onClick = { rotation = rot },
                        label = { Text(rot.displayName) }
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Flip
        LabeledSwitch(
            label = "Flip Horizontal",
            checked = flipHorizontal,
            onCheckedChange = { flipHorizontal = it }
        )

        LabeledSwitch(
            label = "Flip Vertical",
            checked = flipVertical,
            onCheckedChange = { flipVertical = it }
        )

        // Apply transform
        LaunchedEffect(rotation, flipHorizontal, flipVertical) {
            val transform = VideoTransform(rotation, flipHorizontal, flipVertical)
            viewModel.videoTransform = if (transform.hasTransform()) transform else null
        }
    }
}

@Composable
fun AudioFiltersSection(viewModel: FfmpegToolViewModel) {
    var normalize by remember { mutableStateOf(false) }
    var volume by remember { mutableStateOf(1f) }
    var audioBitrate by remember { mutableStateOf<String?>(null) }

    CollapsibleSection(
        title = "Audio Filters",
        description = "Normalize, adjust volume, and set bitrate"
    ) {
        LabeledSwitch(
            label = "Normalize Audio",
            description = "Balance audio levels for consistent volume",
            checked = normalize,
            onCheckedChange = { normalize = it }
        )

        Spacer(modifier = Modifier.height(8.dp))

        FilterSlider(
            label = "Volume",
            value = volume,
            onValueChange = { volume = it },
            valueRange = 0f..3f,
            valueFormatter = { "${(it * 100).toInt()}%" }
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Audio Bitrate
        Column {
            Text("Audio Bitrate", style = MaterialTheme.typography.titleSmall)
            Spacer(modifier = Modifier.height(4.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                item {
                    FilterChip(
                        selected = audioBitrate == null,
                        onClick = { audioBitrate = null },
                        label = { Text("Auto") }
                    )
                }
                items(BitratePresets.audio) { preset ->
                    FilterChip(
                        selected = audioBitrate == preset.value,
                        onClick = { audioBitrate = preset.value },
                        label = { Text(preset.name) }
                    )
                }
            }
        }

        // Apply filters
        LaunchedEffect(normalize, volume) {
            val filters = AudioFilters(normalize, volume, 0f, 0f)
            viewModel.audioFilters = if (filters.hasFilters()) filters else null
        }

        LaunchedEffect(audioBitrate) {
            viewModel.audioBitrate = audioBitrate
        }
    }
}

@Composable
fun SpeedSection(viewModel: FfmpegToolViewModel) {
    var enabled by remember { mutableStateOf(false) }
    var speed by remember { mutableStateOf(1f) }
    var videoSpeed by remember { mutableStateOf(true) }
    var audioSpeed by remember { mutableStateOf(true) }

    CollapsibleSection(
        title = "Speed Adjustment",
        description = "Speed up or slow down video/audio"
    ) {
        LabeledSwitch(
            label = "Apply to Video",
            checked = videoSpeed,
            onCheckedChange = { videoSpeed = it }
        )

        LabeledSwitch(
            label = "Apply to Audio",
            checked = audioSpeed,
            onCheckedChange = { audioSpeed = it }
        )

        Spacer(modifier = Modifier.height(8.dp))

        FilterSlider(
            label = "Speed",
            value = speed,
            onValueChange = { speed = it },
            valueRange = 0.25f..4f,
            valueFormatter = { "${it}x" }
        )

        // Presets
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            TextButton(onClick = { speed = 0.5f }) { Text("0.5x") }
            TextButton(onClick = { speed = 0.75f }) { Text("0.75x") }
            TextButton(onClick = { speed = 1f }) { Text("1x") }
            TextButton(onClick = { speed = 1.5f }) { Text("1.5x") }
            TextButton(onClick = { speed = 2f }) { Text("2x") }
        }

        // Apply speed
        LaunchedEffect(speed, videoSpeed, audioSpeed) {
            viewModel.speedData = if (speed != 1f && (videoSpeed || audioSpeed)) {
                SpeedData(speed, audioSpeed, videoSpeed)
            } else null
        }
    }
}

@Composable
fun TrimSection(videoViewModel: FfmpegToolViewModel, onOpenTrimmer: () -> Unit) {
    var enabled by remember { mutableStateOf(false) }

    CollapsibleSection(
        title = "Trim Video",
        description = "Cut video to specific timestamps"
    ) {
        videoViewModel.trimTimestamps?.let { timestamps ->
            Text(
                "Start: ${timestamps.startTimeStamp}",
                style = MaterialTheme.typography.bodyMedium
            )
            Text(
                "End: ${timestamps.endTimeStamp}",
                style = MaterialTheme.typography.bodyMedium
            )
            Spacer(modifier = Modifier.height(8.dp))
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Button(
                onClick = onOpenTrimmer,
                modifier = Modifier.weight(1f)
            ) {
                Text(if (videoViewModel.trimTimestamps == null) "Set Trim Range" else "Edit Range")
            }

            if (videoViewModel.trimTimestamps != null) {
                OutlinedButton(
                    onClick = { videoViewModel.trimTimestamps = null },
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Clear")
                }
            }
        }

        AnimatedVisibility(videoViewModel.speedData != null && videoViewModel.trimTimestamps != null) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.errorContainer
                )
            ) {
                Text(
                    "Warning: Trimming with speed changes may produce unexpected results",
                    modifier = Modifier.padding(12.dp),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onErrorContainer
                )
            }
        }
    }
}

@Composable
fun ReverseSection(viewModel: FfmpegToolViewModel) {
    var reverseVideo by remember { mutableStateOf(false) }
    var reverseAudio by remember { mutableStateOf(false) }

    CollapsibleSection(
        title = "Reverse",
        description = "Play video/audio in reverse"
    ) {
        LabeledSwitch(
            label = "Reverse Video",
            checked = reverseVideo,
            onCheckedChange = { reverseVideo = it }
        )

        LabeledSwitch(
            label = "Reverse Audio",
            checked = reverseAudio,
            onCheckedChange = { reverseAudio = it }
        )

        AnimatedVisibility(reverseVideo || reverseAudio) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.errorContainer
                )
            ) {
                Text(
                    "Warning: Reverse uses significant memory. Recommended for videos under 30 seconds only.",
                    modifier = Modifier.padding(12.dp),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onErrorContainer
                )
            }
        }

        // Apply reverse
        LaunchedEffect(reverseVideo, reverseAudio) {
            viewModel.reverseData = if (reverseVideo || reverseAudio) {
                ReverseData(reverseAudio, reverseVideo)
            } else null
        }
    }
}

@Composable
fun PresetSelectionDialog(
    presets: List<QuickPreset>,
    onPresetSelected: (QuickPreset) -> Unit,
    onDismissRequest: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismissRequest,
        confirmButton = {},
        dismissButton = {
            TextButton(onClick = onDismissRequest) {
                Text("Cancel")
            }
        },
        title = { Text("Quick Presets") },
        text = {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                val groupedPresets = presets.groupBy { it.category }
                groupedPresets.forEach { (category, categoryPresets) ->
                    item {
                        Text(
                            text = category.displayName,
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(top = 8.dp, bottom = 4.dp)
                        )
                    }
                    items(categoryPresets.size) { index ->
                        QuickPresetCard(
                            preset = categoryPresets[index],
                            onClick = { onPresetSelected(categoryPresets[index]) }
                        )
                    }
                }
            }
        }
    )
}
