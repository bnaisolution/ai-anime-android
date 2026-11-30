package org.dpdns.bnai.anime.ui.batch2

import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTextReplacement
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.dpdns.bnai.anime.core.auth.TokenManager
import org.dpdns.bnai.anime.core.network.BiblePatchDto
import org.dpdns.bnai.anime.core.network.CommandIntent
import org.dpdns.bnai.anime.core.network.SystemPromptDto
import org.dpdns.bnai.anime.ui.character.CharacterListScreen
import org.dpdns.bnai.anime.ui.episode.EpisodePlannerScreen
import org.dpdns.bnai.anime.ui.production.ProductionScreen
import org.dpdns.bnai.anime.ui.project.BibleScreen
import org.dpdns.bnai.anime.ui.project.ProjectDetailScreen
import org.dpdns.bnai.anime.ui.review.ReviewInboxScreen
import org.dpdns.bnai.anime.ui.settings.SettingsScreen
import org.dpdns.bnai.anime.ui.studio.PromptStudioScreen
import org.dpdns.bnai.anime.ui.studio.StudioDashboardScreen
import org.dpdns.bnai.anime.ui.testing.TestTags
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class Batch2ControlBehaviorTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Before
    fun setUp() {
        TokenManager.resetForTests()
    }

    @After
    fun tearDown() {
        TokenManager.resetForTests()
    }

    private fun waitForCall(container: Batch2RecordingContainer, method: String) {
        composeRule.waitUntil(timeoutMillis = 5_000) {
            container.recorder.lastCall(method) != null
        }
    }

    private fun waitForTag(tag: String) {
        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithTag(tag).fetchSemanticsNodes().isNotEmpty()
        }
    }

    private fun waitForText(text: String) {
        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithText(text).fetchSemanticsNodes().isNotEmpty()
        }
    }

    @Test
    fun studioCreateProjectSubmitsEnteredName() {
        val container = Batch2RecordingContainer()
        composeRule.setBatch2Content(container) { StudioDashboardScreen() }

        composeRule.onNodeWithTag(TestTags.Studio.CREATE_PROJECT).performClick()
        composeRule.onNodeWithTag(TestTags.Studio.PROJECT_NAME_FIELD).performTextInput("New Show")
        composeRule.onNodeWithTag(TestTags.Studio.CREATE_CONFIRM).performClick()

        waitForCall(container, "createProjectSync")
        assertEquals("New Show", container.recorder.lastCall("createProjectSync")?.args?.get(0))
    }

    @Test
    fun reviewApproveSubmitsApprovedDecision() {
        val container = Batch2RecordingContainer()
        composeRule.setBatch2Content(container) { ReviewInboxScreen() }
        waitForTag(TestTags.Review.APPROVE)

        composeRule.onNodeWithTag(TestTags.Review.APPROVE).performClick()

        waitForCall(container, "submitApprovalDecision")
        val call = container.recorder.lastCall("submitApprovalDecision")
        assertEquals("approval-1", call?.args?.get(1))
        assertEquals("APPROVED", call?.args?.get(2))
        assertEquals(3, (call?.args?.get(4) as Number).toInt())
    }

    @Test
    fun reviewRejectSubmitsReasonAndDecision() {
        val container = Batch2RecordingContainer()
        composeRule.setBatch2Content(container) { ReviewInboxScreen() }
        waitForTag(TestTags.Review.REJECT)

        composeRule.onNodeWithTag(TestTags.Review.REJECT).performClick()
        waitForTag(TestTags.Review.REJECT_REASON)
        composeRule.onNodeWithTag(TestTags.Review.REJECT_REASON).performTextInput("Canon break")
        composeRule.onNodeWithTag(TestTags.Review.REJECT_CONFIRM).performClick()

        waitForCall(container, "submitApprovalDecision")
        val call = container.recorder.lastCall("submitApprovalDecision")
        assertEquals("REJECTED", call?.args?.get(2))
        assertEquals("Canon break", call?.args?.get(3))
    }

    @Test
    fun promptStudioSaveSubmitsEditedPrompt() {
        val container = Batch2RecordingContainer()
        composeRule.setBatch2Content(container) { PromptStudioScreen() }
        waitForCall(container, "fetchSystemPrompts")
        waitForTag(TestTags.item(TestTags.PromptStudio.CARD_PREFIX, "prompt-1"))

        composeRule.onNodeWithTag(TestTags.item(TestTags.PromptStudio.CARD_PREFIX, "prompt-1"))
            .performScrollTo()
            .performClick()
        waitForTag(TestTags.PromptStudio.EDIT)
        composeRule.onNodeWithTag(TestTags.PromptStudio.EDIT).performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag(TestTags.PromptStudio.TEXT_FIELD)
            .performScrollTo()
            .performClick()
            .performTextReplacement("Edited prompt")
        composeRule.waitForIdle()
        composeRule.onNodeWithTag(TestTags.PromptStudio.SAVE)
            .performScrollTo()
            .assertIsEnabled()
            .performSemanticsAction(SemanticsActions.OnClick)

        waitForCall(container, "updateSystemPrompt")
        val call = container.recorder.lastCall("updateSystemPrompt")
        assertEquals("prompt-1", call?.args?.get(0))
        assertEquals("Edited prompt", call?.args?.get(2))
        assertEquals("BIBLE", call?.args?.get(4))
    }

    @Test
    fun promptStudioSavesNewPromptWithGenreAndFormat() {
        val container = Batch2RecordingContainer()
        composeRule.setBatch2Content(container) { PromptStudioScreen() }
        waitForCall(container, "fetchPromptLibraryMeta")
        waitForCall(container, "fetchSystemPrompts")
        waitForTag(TestTags.PromptStudio.ADD)

        composeRule.onNodeWithTag(TestTags.PromptStudio.ADD).performScrollTo().performClick()
        waitForTag(TestTags.PromptStudio.ADD_NAME)
        composeRule.onNodeWithTag(TestTags.PromptStudio.ADD_NAME).performTextInput("Horror Bible")
        composeRule.onNodeWithTag(TestTags.PromptStudio.ADD_GENRE).performClick()
        composeRule.onNodeWithText("Horror").performClick()
        composeRule.onNodeWithTag(TestTags.PromptStudio.ADD_FORMAT).performClick()
        composeRule.onNodeWithText("SERIES").performClick()
        composeRule.onNodeWithTag(TestTags.PromptStudio.ADD_SAVE).performClick()

        waitForCall(container, "saveSystemPrompt")
        val call = container.recorder.lastCall("saveSystemPrompt")
        assertEquals("Horror Bible", call?.args?.get(1))
        assertEquals("BIBLE", call?.args?.get(4))
        assertEquals("Horror", call?.args?.get(5))
        assertEquals("SERIES", call?.args?.get(6))
    }

    @Test
    fun bibleScreenAssociatesAndActivatesOwnedPrompt() {
        val container = Batch2RecordingContainer()
        composeRule.setBatch2Content(container) { BibleScreen() }
        waitForCall(container, "fetchSystemPrompts")
        waitForTag(TestTags.item(TestTags.Bible.PROMPT_OPTION_PREFIX, "prompt-1"))

        composeRule.onNodeWithTag(TestTags.item(TestTags.Bible.PROMPT_OPTION_PREFIX, "prompt-1"))
            .performScrollTo()
            .performClick()

        waitForCall(container, "activateSystemPrompt")
        val activate = container.recorder.lastCall("activateSystemPrompt")
        assertEquals(BATCH2_PROJECT_ID, activate?.args?.get(0))
        assertEquals("prompt-1", activate?.args?.get(1))
        assertEquals("BIBLE", activate?.args?.get(2))
    }

    @Test
    fun settingsSavePersistsInfrastructureAndProjectPolicy() {
        val container = Batch2RecordingContainer()
        composeRule.setBatch2Content(container) { SettingsScreen() }
        waitForCall(container, "fetchGpuInfrastructure")

        composeRule.onNodeWithTag(TestTags.Settings.SAVE).performScrollTo().performClick()

        waitForCall(container, "saveGpuInfrastructure")
        val infra = container.recorder.lastCall("saveGpuInfrastructure")?.args?.get(0) as? Map<*, *>
        assertEquals("KAGGLE_AUTO", infra?.get("preferred_mode"))
        assertEquals("groq", infra?.get("primary_llm_provider"))

        waitForCall(container, "updateProjectSettings")
        val settings = container.recorder.lastCall("updateProjectSettings")?.args?.get(1) as? Map<*, *>
        assertEquals(false, settings?.get("auto_approve"))
        assertEquals("gemini", settings?.get("vision_provider"))
    }

    @Test
    fun projectDetailSavePersistsSettings() {
        val container = Batch2RecordingContainer()
        composeRule.setBatch2Content(container) { ProjectDetailScreen() }
        waitForCall(container, "fetchProjectOverviewRaw")

        composeRule.onNodeWithTag(TestTags.ProjectDetail.SETTINGS_BUTTON).performClick()
        composeRule.onNodeWithTag(TestTags.ProjectDetail.AUTO_APPROVE).performScrollTo().performClick()
        composeRule.onNodeWithTag(TestTags.ProjectDetail.AUTO_APPROVE).performScrollTo().performClick()
        composeRule.onNodeWithTag(TestTags.ProjectDetail.SAVE_SETTINGS).performClick()

        waitForCall(container, "updateProjectSettings")
        val updates = container.recorder.lastCall("updateProjectSettings")?.args?.get(1) as? Map<*, *>
        assertEquals("Batch 2 Project", updates?.get("name"))
        assertEquals("ANIME", updates?.get("visual_medium"))
        assertEquals(false, updates?.get("auto_approve"))
    }

    @Test
    fun productionCancelDispatchesStopCommand() {
        val container = Batch2RecordingContainer()
        composeRule.setBatch2Content(container) { ProductionScreen() }

        composeRule.onNodeWithTag(TestTags.Production.CANCEL).performClick()

        waitForCall(container, "submitStudioCommand")
        val call = container.recorder.lastCall("submitStudioCommand")
        assertEquals(CommandIntent.ADMIN_STOP_KAGGLE, call?.args?.get(1))
    }

    @Test
    fun characterAddCreatesCharacterWithoutBibleCommand() {
        val container = Batch2RecordingContainer()
        composeRule.setBatch2Content(container) { CharacterListScreen() }
        waitForCall(container, "fetchCharacters")

        composeRule.onNodeWithText("Add Character").performClick()
        composeRule.onNodeWithTag(TestTags.Character.NAME_FIELD).performTextInput("Ren")
        composeRule.onNodeWithTag(TestTags.Character.ADD_CONFIRM).performClick()

        waitForCall(container, "createCharacterSync")
        val call = container.recorder.lastCall("createCharacterSync")
        assertEquals("Ren", call?.args?.get(1))
        assertEquals("Protagonist", call?.args?.get(2))
        assertTrue(container.recorder.calls.none {
            it.method == "submitStudioCommand" && it.args.getOrNull(1) == CommandIntent.SAVE_BIBLE
        })
    }

    @Test
    fun bibleSaveDraftSubmitsBiblePayload() {
        val container = Batch2RecordingContainer()
        composeRule.setBatch2Content(container) { BibleScreen() }
        waitForCall(container, "fetchBible")
        composeRule.waitForIdle()
        composeRule.onNodeWithTag(TestTags.Bible.PREMISE_FIELD)
            .performScrollTo()
            .performTextReplacement("Edited premise")
        composeRule.waitForIdle()

        composeRule.onNodeWithTag(TestTags.Bible.SAVE_DRAFT).performScrollTo().performClick()

        waitForCall(container, "updateProjectBible")
        val payload = container.recorder.lastCall("updateProjectBible")?.args?.get(1) as? Map<*, *>
        assertTrue(payload?.containsKey("premise") == true)
        assertTrue(payload?.containsKey("tone") == true)
        assertTrue(payload?.containsKey("genre") != true)
        assertTrue(payload?.containsKey("world_setting") == true)
        assertTrue(payload?.containsKey("world_rules") == true)
        assertTrue(payload?.containsKey("power_system") == true)
        assertTrue(payload?.containsKey("character_foundations") == true)
        assertTrue(payload?.containsKey("timeline") == true)
    }

    @Test
    fun bibleAiExpandDispatchesSaveBibleStudioCommand() {
        val container = Batch2RecordingContainer()
        composeRule.setBatch2Content(container) { BibleScreen() }

        composeRule.onNodeWithTag(TestTags.Bible.STRUCTURE_INSTRUCTION)
            .performScrollTo()
            .performTextInput("Expand into a complete production-ready story bible")
        composeRule.onNodeWithText("AI Expand Bible").performScrollTo().performClick()

        waitForCall(container, "submitStudioCommand")
        val call = container.recorder.lastCall("submitStudioCommand")
        assertEquals(BATCH2_PROJECT_ID, call?.args?.get(0))
        assertEquals(CommandIntent.SAVE_BIBLE, call?.args?.get(1))
        val payload = call?.args?.get(4) as? Map<*, *>
        assertTrue(payload?.containsKey("premise") == true)
        assertTrue(payload?.containsKey("tone") == true)
        assertTrue(payload?.containsKey("base_hash") == true)
        assertTrue(payload?.containsKey("world_setting") == true)
        assertTrue(payload?.containsKey("world_rules") == true)
        assertTrue(payload?.containsKey("power_system") == true)
    }

    @Test
    fun bibleUnsavedEditsIndicatorShowsAfterEdit() {
        val container = Batch2RecordingContainer()
        composeRule.setBatch2Content(container) { BibleScreen() }
        waitForCall(container, "fetchBible")
        composeRule.waitForIdle()

        composeRule.onNodeWithTag(TestTags.Bible.PREMISE_FIELD)
            .performScrollTo()
            .performTextReplacement("Edited premise")
        composeRule.waitForIdle()

        composeRule.onNodeWithText("UNSAVED EDITS").assertExists()
    }

    @Test
    fun biblePatchPreviewRequiresExplicitApproval() {
        val container = Batch2RecordingContainer(
            fakeState = Batch2FakeState().apply {
                biblePatches = listOf(
                    BiblePatchDto(
                        id = "patch-1",
                        status = "PATCH_READY",
                        base_hash = "batch2-bible-hash",
                        base_version = 1,
                        fields = mapOf("premise" to "A darker hero rises"),
                        summary = "Tighten the premise"
                    )
                )
            }
        )
        composeRule.setBatch2Content(container) { BibleScreen() }
        waitForCall(container, "fetchBiblePatches")
        waitForTag(TestTags.item(TestTags.Bible.PATCH_APPROVE_PREFIX, "patch-1"))

        composeRule.onNodeWithTag(TestTags.item(TestTags.Bible.PATCH_APPROVE_PREFIX, "patch-1"))
            .performScrollTo()
            .performClick()

        waitForCall(container, "approveBiblePatch")
        val call = container.recorder.lastCall("approveBiblePatch")
        assertEquals(BATCH2_PROJECT_ID, call?.args?.get(0))
        assertEquals("patch-1", call?.args?.get(1))
        assertEquals("batch2-bible-hash", call?.args?.get(2))
    }

    @Test
    fun episodePlannerSaveMetadataSubmitsPatch() {
        val container = Batch2RecordingContainer()
        composeRule.setBatch2Content(container) { EpisodePlannerScreen() }

        composeRule.onNodeWithTag(TestTags.EpisodePlanner.SAVE_METADATA).performScrollTo().performClick()

        waitForCall(container, "updateEpisodeSync")
        val updates = container.recorder.lastCall("updateEpisodeSync")?.args?.get(2) as? Map<*, *>
        assertTrue(updates?.containsKey("script_text") == true)
    }

    @Test
    fun episodePlannerGenerateIncludesCurrentScript() {
        val container = Batch2RecordingContainer()
        composeRule.setBatch2Content(container) { EpisodePlannerScreen() }
        waitForText("Pilot")

        composeRule.onNodeWithTag(TestTags.EpisodePlanner.GENERATE).performScrollTo().performClick()

        waitForCall(container, "submitStudioCommand")
        val payload = container.recorder.lastCall("submitStudioCommand")?.args?.get(4) as? Map<*, *>
        assertEquals("INT. STUDIO - DAY", payload?.get("script_text"))
        assertEquals("INT. STUDIO - DAY", payload?.get("raw_script"))
    }

    @Test
    fun promptStudioSearchFiltersSavedPrompts() {
        val container = Batch2RecordingContainer(
            fakeState = Batch2FakeState().apply {
                systemPrompts = listOf(
                    SystemPromptDto(
                        id = "prompt-alpha",
                        title = "Alpha Bible",
                        prompt_text = "Alpha instructions",
                        prompt_category = "BIBLE"
                    ),
                    SystemPromptDto(
                        id = "prompt-beta",
                        title = "Beta Bible",
                        prompt_text = "Beta instructions",
                        prompt_category = "BIBLE",
                        is_favorite = true
                    )
                )
            }
        )
        composeRule.setBatch2Content(container) { PromptStudioScreen() }
        waitForTag(TestTags.item(TestTags.PromptStudio.CARD_PREFIX, "prompt-alpha"))

        composeRule.onNodeWithTag(TestTags.PromptStudio.SEARCH).performTextInput("Beta")
        composeRule.waitForIdle()

        composeRule.onNodeWithTag(TestTags.item(TestTags.PromptStudio.CARD_PREFIX, "prompt-beta")).assertExists()
        composeRule.onNodeWithTag(TestTags.item(TestTags.PromptStudio.CARD_PREFIX, "prompt-alpha")).assertDoesNotExist()
    }

    @Test
    fun promptStudioFavoritesFilterAndToggleDispatch() {
        val container = Batch2RecordingContainer(
            fakeState = Batch2FakeState().apply {
                systemPrompts = listOf(
                    SystemPromptDto(
                        id = "prompt-alpha",
                        title = "Alpha Bible",
                        prompt_text = "Alpha instructions",
                        prompt_category = "BIBLE"
                    ),
                    SystemPromptDto(
                        id = "prompt-beta",
                        title = "Beta Bible",
                        prompt_text = "Beta instructions",
                        prompt_category = "BIBLE",
                        is_favorite = true
                    )
                )
            }
        )
        composeRule.setBatch2Content(container) { PromptStudioScreen() }
        waitForTag(TestTags.item(TestTags.PromptStudio.CARD_PREFIX, "prompt-alpha"))

        composeRule.onNodeWithTag(TestTags.PromptStudio.FAVORITES).performClick()
        composeRule.waitForIdle()

        composeRule.onNodeWithTag(TestTags.item(TestTags.PromptStudio.CARD_PREFIX, "prompt-beta")).assertExists()
        composeRule.onNodeWithTag(TestTags.item(TestTags.PromptStudio.CARD_PREFIX, "prompt-alpha")).assertDoesNotExist()

        composeRule.onNodeWithTag(TestTags.item(TestTags.PromptStudio.FAVORITE_PREFIX, "prompt-beta"))
            .performScrollTo()
            .performClick()

        waitForCall(container, "togglePromptFavorite")
        assertEquals("prompt-beta", container.recorder.lastCall("togglePromptFavorite")?.args?.get(0))
    }

    @Test
    fun promptStudioMediumSelectionIsForwardedOnSave() {
        val container = Batch2RecordingContainer()
        composeRule.setBatch2Content(container) { PromptStudioScreen() }
        waitForCall(container, "fetchSystemPrompts")
        composeRule.onNodeWithTag(TestTags.item(TestTags.PromptStudio.TAB_PREFIX, "IMAGE")).performClick()
        waitForTag(TestTags.PromptStudio.ADD)

        composeRule.onNodeWithTag(TestTags.PromptStudio.ADD).performScrollTo().performClick()
        waitForTag(TestTags.PromptStudio.ADD_NAME)
        composeRule.onNodeWithTag(TestTags.PromptStudio.ADD_NAME).performTextInput("Real Human Keyframe")
        composeRule.onNodeWithTag(TestTags.PromptStudio.ADD_MEDIUM).performClick()
        composeRule.onNodeWithText("REAL_HUMAN").performClick()
        composeRule.onNodeWithTag(TestTags.PromptStudio.ADD_SAVE).performClick()

        waitForCall(container, "saveSystemPrompt")
        val call = container.recorder.lastCall("saveSystemPrompt")
        assertEquals("Real Human Keyframe", call?.args?.get(1))
        assertEquals("REAL_HUMAN", call?.args?.get(3))
        assertEquals("IMAGE", call?.args?.get(4))
    }

    @Test
    fun studioCreateProjectAttachesSelectedPrompt() {
        val container = Batch2RecordingContainer()
        composeRule.setBatch2Content(container) { StudioDashboardScreen() }

        composeRule.onNodeWithTag(TestTags.Studio.CREATE_PROJECT).performClick()
        waitForTag(TestTags.item(TestTags.Studio.PROMPT_OPTION_PREFIX, "prompt-1"))
        composeRule.onNodeWithTag(TestTags.item(TestTags.Studio.PROMPT_OPTION_PREFIX, "prompt-1")).performClick()
        composeRule.onNodeWithTag(TestTags.Studio.PROJECT_NAME_FIELD).performTextInput("Attached Show")
        composeRule.onNodeWithTag(TestTags.Studio.CREATE_CONFIRM).performClick()

        waitForCall(container, "createProjectSync")
        val call = container.recorder.lastCall("createProjectSync")
        assertEquals("Attached Show", call?.args?.get(0))
        assertEquals(listOf("prompt-1"), call?.args?.get(1))
    }
}
