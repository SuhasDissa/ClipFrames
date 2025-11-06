package app.suhasdissa.clipframes.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import app.suhasdissa.clipframes.Destination
import app.suhasdissa.clipframes.R
import app.suhasdissa.clipframes.backend.models.PresetCategory
import app.suhasdissa.clipframes.backend.models.QuickPreset
import app.suhasdissa.clipframes.backend.models.QuickPresets
import app.suhasdissa.clipframes.ui.components.HighlightCard
import app.suhasdissa.clipframes.ui.components.QuickPresetCard

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(onNavigate: (Destination) -> Unit) {
    var selectedTab by remember { mutableStateOf(0) }
    val tabs = listOf("Quick Actions", "Video Presets", "Audio Presets")

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        stringResource(id = R.string.app_name),
                        color = MaterialTheme.colorScheme.primary,
                        style = MaterialTheme.typography.titleLarge,
                        modifier = Modifier.padding(8.dp)
                    )
                }, actions = {
                    IconButton(onClick = { onNavigate(Destination.Settings) }) {
                        Icon(imageVector = Icons.Default.Settings, contentDescription = "Settings")
                    }
                }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            // Tab Row
            TabRow(selectedTabIndex = selectedTab) {
                tabs.forEachIndexed { index, title ->
                    Tab(
                        selected = selectedTab == index,
                        onClick = { selectedTab = index },
                        text = { Text(title) }
                    )
                }
            }

            // Content
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .weight(1f),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                when (selectedTab) {
                    0 -> {
                        // Quick Actions
                        item {
                            Text(
                                text = "Get Started",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.padding(bottom = 8.dp)
                            )
                        }
                        item {
                            HighlightCard(name = R.string.open_video_file, onClick = {
                                onNavigate(Destination.VideoTool)
                            })
                        }
                        item {
                            HighlightCard(name = R.string.open_audio_file, onClick = {
                                onNavigate(Destination.AudioTool)
                            })
                        }

                        item {
                            Spacer(modifier = Modifier.height(16.dp))
                            Text(
                                text = "Popular Actions",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.padding(bottom = 8.dp)
                            )
                        }

                        // Show popular presets
                        val popularPresets = listOf(
                            QuickPresets.videoPresets.first { it.id == "convert_mp4" },
                            QuickPresets.videoPresets.first { it.id == "compress_video" },
                            QuickPresets.videoPresets.first { it.id == "extract_audio" },
                            QuickPresets.audioPresets.first { it.id == "convert_mp3" }
                        )
                        items(popularPresets.size) { index ->
                            QuickPresetCard(
                                preset = popularPresets[index],
                                onClick = { onNavigate(Destination.VideoTool) }
                            )
                        }
                    }
                    1 -> {
                        // Video Presets grouped by category
                        val groupedPresets = QuickPresets.videoPresets.groupBy { it.category }
                        PresetCategory.values().forEach { category ->
                            groupedPresets[category]?.let { presets ->
                                item {
                                    Text(
                                        text = category.displayName,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.padding(vertical = 8.dp)
                                    )
                                }
                                items(presets.size) { index ->
                                    QuickPresetCard(
                                        preset = presets[index],
                                        onClick = { onNavigate(Destination.VideoTool) }
                                    )
                                }
                            }
                        }
                    }
                    2 -> {
                        // Audio Presets grouped by category
                        val groupedPresets = QuickPresets.audioPresets.groupBy { it.category }
                        PresetCategory.values().forEach { category ->
                            groupedPresets[category]?.let { presets ->
                                item {
                                    Text(
                                        text = category.displayName,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.padding(vertical = 8.dp)
                                    )
                                }
                                items(presets.size) { index ->
                                    QuickPresetCard(
                                        preset = presets[index],
                                        onClick = { onNavigate(Destination.AudioTool) }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
