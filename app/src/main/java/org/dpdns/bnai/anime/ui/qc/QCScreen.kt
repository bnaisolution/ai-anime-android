package org.dpdns.bnai.anime.ui.qc
import androidx.compose.ui.platform.testTag
import org.dpdns.bnai.anime.ui.testing.TestTags

import org.dpdns.bnai.anime.ui.LocalAppContainer

import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch
import org.dpdns.bnai.anime.core.network.CommandIntent
import org.dpdns.bnai.anime.core.network.EpisodeDto
import org.dpdns.bnai.anime.core.network.Resource
import org.dpdns.bnai.anime.ui.components.ProjectSelectorBar
import org.dpdns.bnai.anime.ui.designsystem.*
import org.dpdns.bnai.anime.ui.library.VideoPlayerDialog

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QCScreen(
    onProceedToPublish: () -> Unit = {}
) {
    val context = LocalContext.current
    val repository = LocalAppContainer.current.repository
    val scope = rememberCoroutineScope()

    var episodes by remember { mutableStateOf<List<EpisodeDto>>(emptyList()) }
    var selectedEpNo by remember { mutableStateOf(1) }
    var epDropdownExpanded by remember { mutableStateOf(false) }
    var isUpdating by remember { mutableStateOf(false) }
    var playingVideoUrl by remember { mutableStateOf<String?>(null) }

    fun loadEpisodes() {
        val pid = repository.currentProjectId()
        if (pid.isBlank()) return
        scope.launch {
            val res = repository.fetchEpisodesRaw(pid)
            if (res is Resource.Success) {
                episodes = res.data
                if (res.data.isNotEmpty() && res.data.none { it.episode_no == selectedEpNo }) {
                    selectedEpNo = res.data.first().episode_no
                }
            }
        }
    }

    LaunchedEffect(Unit) {
        loadEpisodes()
    }

    val activeEp = episodes.find { it.episode_no == selectedEpNo }
    val rawQcStatus = (activeEp?.qc_status ?: "UNCHECKED").uppercase()
    val isApproved = rawQcStatus == "APPROVED" || rawQcStatus == "PASSED"

    Column(
        modifier = Modifier.testTag(TestTags.Screen.QC)
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        ProjectSelectorBar(
            onProjectChanged = { loadEpisodes() },
            onRefreshClick = { loadEpisodes() }
        )

        ScreenHeader(
            title = "Quality Control (QC Gate)",
            subtitle = "Inspect script, scene & media QC before unlocking publishing",
            trailingContent = { StatusChip(label = rawQcStatus) }
        )

        ExposedDropdownMenuBox(
            expanded = epDropdownExpanded,
            onExpandedChange = { epDropdownExpanded = !epDropdownExpanded },
            modifier = Modifier.fillMaxWidth()
        ) {
            OutlinedTextField(
                value = "Episode $selectedEpNo: ${activeEp?.title ?: "Untitled"}",
                onValueChange = {},
                readOnly = true,
                label = { Text("Select Episode for QC") },
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = epDropdownExpanded) },
                singleLine = true,
                modifier = Modifier.menuAnchor().fillMaxWidth()
            )
            ExposedDropdownMenu(
                expanded = epDropdownExpanded,
                onDismissRequest = { epDropdownExpanded = false }
            ) {
                val epNums = (episodes.map { it.episode_no } + listOf(1, 2, 3)).distinct().sorted()
                epNums.forEach { num ->
                    DropdownMenuItem(
                        text = { Text("Episode $num") },
                        onClick = {
                            selectedEpNo = num
                            epDropdownExpanded = false
                        }
                    )
                }
            }
        }

        StandardCard {
            SectionHeader(title = "Episode $selectedEpNo QC Summary", badgeText = rawQcStatus)
            val continuity = activeEp?.continuity_status?.uppercase().orEmpty()
            val approval = activeEp?.approval_status?.uppercase().orEmpty()
            val mediaUrl = activeEp?.output_media?.get("final_video_url")?.toString()
                ?.takeIf { it.isNotBlank() && it != "null" }
                ?: activeEp?.master_video_url?.takeIf { it.isNotBlank() }
            val artifactCount = (activeEp?.artifact_manifest?.get("shots") as? List<*>)?.size
                ?: (activeEp?.artifact_manifest?.get("artifact_manifest") as? List<*>)?.size
                ?: 0
            if (continuity.isNotBlank()) {
                Text("Continuity: $continuity", fontSize = 12.sp)
            }
            if (approval.isNotBlank()) {
                Text("Approval: $approval", fontSize = 12.sp)
            }
            Text(
                text = if (mediaUrl != null) "Master media: available" else "Master media: missing",
                fontSize = 12.sp
            )
            if (mediaUrl != null) {
                SecondaryButton(
                    text = "Play Episode Video",
                    onClick = { playingVideoUrl = mediaUrl },
                    modifier = Modifier.fillMaxWidth()
                )
            }
            if (artifactCount > 0) {
                Text("Rendered artifacts: $artifactCount", fontSize = 12.sp)
            }
            Text(
                text = when (rawQcStatus) {
                    "APPROVED", "PASSED" -> "All mandatory QC gates passed. Publishing is unlocked."
                    "SKIPPED" -> "QC was marked SKIPPED. Skipped checks are never treated as passed."
                    "FAILED", "REJECTED" -> "QC reported critical issues. Fix scenes or re-run QC."
                    else -> "QC has not been verified for this episode yet."
                },
                fontSize = 13.sp
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                SecondaryButton(
                    text = "Re-Run Automated QC",
                    enabled = !isUpdating,
                    onClick = {
                        val pid = repository.currentProjectId()
                        scope.launch {
                            val res = repository.submitStudioCommand(
                                projectId = pid,
                                intent = CommandIntent.RUN_QC,
                                episodeNo = selectedEpNo
                            )
                            if (res is Resource.Success) {
                                val cid = res.data.command_id.orEmpty()
                                Toast.makeText(context, "QC job queued (#${cid.take(6)})", Toast.LENGTH_SHORT).show()
                            }
                        }
                    },
                    modifier = Modifier.weight(1f)
                )

                PrimaryButton(
                    text = "Approve QC Gate",
                    isLoading = isUpdating,
                    onClick = {
                        val pid = repository.currentProjectId()
                        isUpdating = true
                        scope.launch {
                            val res = repository.updateEpisodeSync(
                                projectId = pid,
                                episodeNo = selectedEpNo,
                                updates = mapOf("qc_status" to "APPROVED")
                            )
                            isUpdating = false
                            if (res is Resource.Success) {
                                loadEpisodes()
                                Toast.makeText(context, "Episode $selectedEpNo QC marked APPROVED", Toast.LENGTH_SHORT).show()
                            }
                        }
                    },
                    modifier = Modifier.weight(1f)
                )
            }
        }

        PrimaryButton(
            text = if (isApproved) "Proceed to Publish Studio" else "Publish Locked (Requires QC APPROVED)",
            enabled = isApproved,
            onClick = onProceedToPublish,
            modifier = Modifier.fillMaxWidth()
        )
    }

    playingVideoUrl?.let { videoUrl ->
        VideoPlayerDialog(
            mediaUrl = videoUrl,
            title = "Episode $selectedEpNo: ${activeEp?.title ?: "Rendered Video"}",
            onDismiss = { playingVideoUrl = null }
        )
    }
}
