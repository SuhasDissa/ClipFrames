package app.suhasdissa.clipframes.ui.screens.audiotools

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import app.suhasdissa.clipframes.backend.models.*
import app.suhasdissa.clipframes.backend.viewmodels.FfmpegToolViewModel
import app.suhasdissa.clipframes.ui.components.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AudioEditorScreen(audioViewModel: FfmpegToolViewModel = viewModel()) {
    val context = LocalContext.current
    var showPresets by remember { mutableStateOf(false) }
    var fileExtensionDialog by remember { mutableStateOf(false) }

    // Launcher for file selection
    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { result ->
        result?.let { uri ->
            audioViewModel.inputFile = uri
        }
    }

    LaunchedEffect(Unit) {
        if (audioViewModel.inputFile == null) {
            launcher.launch(arrayOf("audio/*"))
        }
    }

    // File extension dialog
    if (fileExtensionDialog) {
        FileExtensionDialog(
            onSubmitButtonClick = {
                audioViewModel.fileExtension = it
                fileExtensionDialog = false
            },
            onDismissRequest = { fileExtensionDialog = false },
            defaultExtension = audioViewModel.fileExtension,
            allExtensions = AudioExtensions.all
        )
    }

    // Presets dialog
    if (showPresets) {
        AudioPresetSelectionDialog(
            presets = QuickPresets.audioPresets,
            onPresetSelected = { preset ->
                preset.configure(audioViewModel)
                showPresets = false
            },
            onDismissRequest = { showPresets = false }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Audio Editor") },
                actions = {
                    IconButton(onClick = { audioViewModel.resetToDefaults() }) {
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
            // Audio Player
            audioViewModel.inputFile?.let { uri ->
                item {
                    AudioPlayer(uri = uri)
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
                        items(items = AudioExtensions.all) { ext ->
                            FilterChip(
                                selected = audioViewModel.fileExtension == ext,
                                onClick = { audioViewModel.fileExtension = ext },
                                label = { Text(ext.name) }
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
                                selected = audioViewModel.audioCodec == codec,
                                onClick = { audioViewModel.audioCodec = codec },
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

            // Audio Filters Section
            item {
                AudioFiltersForAudioSection(audioViewModel)
            }

            // Speed Section
            item {
                AudioSpeedSection(audioViewModel)
            }

            // Reverse Section
            item {
                AudioReverseSection(audioViewModel)
            }

            // Start Button
            item {
                Button(
                    onClick = { audioViewModel.startConverter(context) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 16.dp)
                ) {
                    Text("Convert Audio")
                }
            }
        }
    }

    // Status Dialog
    audioViewModel.ffmpegStatus?.let { status ->
        AlertDialog(
            onDismissRequest = {
                if (status !is FFMPEGStatus.Running) {
                    audioViewModel.ffmpegStatus = null
                }
            },
            confirmButton = {
                Button(
                    onClick = { audioViewModel.ffmpegStatus = null },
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
fun AudioFiltersForAudioSection(viewModel: FfmpegToolViewModel) {
    var normalize by remember { mutableStateOf(false) }
    var volume by remember { mutableStateOf(1f) }
    var fadeIn by remember { mutableStateOf(0f) }
    var fadeOut by remember { mutableStateOf(0f) }
    var audioBitrate by remember { mutableStateOf<String?>(null) }

    CollapsibleSection(
        title = "Audio Processing",
        description = "Normalize, adjust volume, add fades, and set bitrate"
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

        Spacer(modifier = Modifier.height(8.dp))

        FilterSlider(
            label = "Fade In (seconds)",
            value = fadeIn,
            onValueChange = { fadeIn = it },
            valueRange = 0f..10f,
            valueFormatter = { "%.1fs".format(it) }
        )

        FilterSlider(
            label = "Fade Out (seconds)",
            value = fadeOut,
            onValueChange = { fadeOut = it },
            valueRange = 0f..10f,
            valueFormatter = { "%.1fs".format(it) }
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
        LaunchedEffect(normalize, volume, fadeIn, fadeOut) {
            val filters = AudioFilters(normalize, volume, fadeIn, fadeOut)
            viewModel.audioFilters = if (filters.hasFilters()) filters else null
        }

        LaunchedEffect(audioBitrate) {
            viewModel.audioBitrate = audioBitrate
        }
    }
}

@Composable
fun AudioSpeedSection(viewModel: FfmpegToolViewModel) {
    var speed by remember { mutableStateOf(1f) }

    CollapsibleSection(
        title = "Speed Adjustment",
        description = "Speed up or slow down audio"
    ) {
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
        LaunchedEffect(speed) {
            viewModel.speedData = if (speed != 1f) {
                SpeedData(speed, audio = true, video = false)
            } else null
        }
    }
}

@Composable
fun AudioReverseSection(viewModel: FfmpegToolViewModel) {
    var reverseAudio by remember { mutableStateOf(false) }

    CollapsibleSection(
        title = "Reverse Audio",
        description = "Play audio in reverse"
    ) {
        LabeledSwitch(
            label = "Reverse Audio",
            checked = reverseAudio,
            onCheckedChange = { reverseAudio = it }
        )

        AnimatedVisibility(visible = reverseAudio) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.errorContainer
                )
            ) {
                Text(
                    "Warning: Reverse uses significant memory for large audio files.",
                    modifier = Modifier.padding(12.dp),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onErrorContainer
                )
            }
        }

        // Apply reverse
        LaunchedEffect(reverseAudio) {
            viewModel.reverseData = if (reverseAudio) {
                ReverseData(audio = true, video = false)
            } else null
        }
    }
}

@Composable
fun AudioPresetSelectionDialog(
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
