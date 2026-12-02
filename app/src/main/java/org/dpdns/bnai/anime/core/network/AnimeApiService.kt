package org.dpdns.bnai.anime.core.network

import com.google.gson.annotations.SerializedName
import retrofit2.Response
import retrofit2.http.*

typealias JsonMap = Map<String, @JvmSuppressWildcards Any?>

data class ApiMeta(val request_id: String? = null)
data class ApiEnvelope<T>(val data: T?, val meta: ApiMeta? = null)

data class LoginRequest(val email: String, val password: String)
data class RefreshTokenRequest(
    @SerializedName("refresh_token", alternate = ["refreshToken"]) val refreshToken: String
)
data class LoginResponse(
    val token: String? = null,
    val access_token: String? = null,
    @SerializedName("refresh_token", alternate = ["refreshToken"]) val refreshToken: String? = null,
    @SerializedName("expires_in", alternate = ["expiresIn"]) val expiresIn: Long? = null,
    @SerializedName("token_type", alternate = ["tokenType"]) val tokenType: String? = null,
    @SerializedName("user_id", alternate = ["userId"]) val userId: String? = null,
    @SerializedName("workspace_id", alternate = ["workspaceId"]) val workspaceId: String? = null,
    val email: String? = null,
    val role: String? = "normal_user"
)
data class AuthMeResponse(val status: String? = null, val user: JsonMap? = null)

data class RequestedDirectorActionDto(
    val intent: String,
    val payload: JsonMap = emptyMap(),
    val season_no: Int? = null,
    val episode_no: Int? = null,
    val target_duration_sec: Int? = null,
    val mode: String? = null
)

data class AiChatRequest(
    val message: String,
    val project_id: String? = null,
    val skill_key: String = "cinematic_director",
    val current_screen: String? = null,
    val conversation_id: String? = null,
    val request_id: String? = null,
    val season_no: Int? = null,
    val episode_no: Int? = null,
    val target_duration_sec: Int? = null,
    val requested_action: RequestedDirectorActionDto? = null
)

data class DirectorActionPreviewDto(
    val project_id: String? = null,
    val intent: String? = null,
    val season_no: Int? = null,
    val episode_no: Int? = null,
    val target_duration_sec: Int? = null,
    val mode: String? = null,
    val payload: JsonMap = emptyMap()
)

data class DirectorActionDto(
    val action_id: String = "",
    val intent: String = "",
    val label: String = "",
    val description: String = "",
    val risk: String = "",
    val requires_confirmation: Boolean = true,
    val preview: DirectorActionPreviewDto? = null,
    val context_version: String? = null,
    val expires_at: String? = null
)

data class DirectorContextDto(
    val context_version: String? = null,
    val project: JsonMap? = null,
    val setup: DirectorSetupDto? = null,
    val access: JsonMap? = null,
    val target: JsonMap? = null,
    val episode: JsonMap? = null,
    val resources: JsonMap? = null,
    val quota: JsonMap? = null
)

data class AiChatResponse(
    val request_id: String? = null,
    val status: String? = null,
    val reply: String? = null,
    val message: String? = null,
    val provider: String? = null,
    val model: String? = null,
    val action: String? = null,
    val conversation_id: String? = null,
    val key_source: String? = null,
    val context: DirectorContextDto? = null,
    val actions: List<DirectorActionDto> = emptyList()
)

data class DirectorActionExecuteRequest(
    val action_id: String,
    val project_id: String
)

data class DirectorClearRequest(
    val project_id: String
)

data class DirectorTimelineRetryRequest(
    val project_id: String
)

data class DirectorActionExecutionDto(
    val action_id: String? = null,
    val intent: String? = null,
    val command_id: String? = null,
    val status: String? = null,
    val idempotent_replay: Boolean = false
)

data class DirectorCapabilityDto(
    val key: String = "",
    val intent: String = "",
    val label: String = "",
    val description: String = "",
    val risk: String = "",
    val required_role: String = "",
    val required_resources: List<String> = emptyList(),
    val requires_confirmation: Boolean = true,
    val deep_link: String? = null,
    val workflow: String? = null,
    val mode: String? = null,
    val enabled: Boolean = true,
    val version: Int = 1
)

data class DirectorCapabilitiesPayload(
    val version: String? = null,
    val capabilities: List<DirectorCapabilityDto> = emptyList()
)

data class ReadinessResourceDto(
    val status: String = "missing",
    val mode: String? = null,
    val reason: String? = null,
    val provider: String? = null,
    val model: String? = null
)

data class ReadinessBlockDto(
    val capability: String = "",
    val label: String = "",
    val missing: List<String> = emptyList(),
    val deep_links: List<String> = emptyList()
)

data class SetupHintDto(
    val resource: String = "",
    val message: String = "",
    val deep_link: String = ""
)

data class DirectorProjectSetupDto(
    val exists: Boolean = false,
    val settings_complete: Boolean = false,
    val missing_settings: List<String> = emptyList(),
    val bible_draft_ready: Boolean = false,
    val bible_approved: Boolean = false,
    val cast_ready: Boolean = false,
    val ready_for_production: Boolean = false,
    val next_step: String = "project_settings",
    val deep_link: String = "project_detail"
)

data class DirectorSetupTrackDto(
    val complete: Boolean = false,
    val missing: List<String> = emptyList(),
    val configured: Map<String, Boolean> = emptyMap()
)

data class DirectorSaasSetupDto(
    val enabled: Boolean = false,
    val tenant_configured: Boolean = false,
    val complete: Boolean = false
)

data class DirectorSetupDto(
    val complete: Boolean = false,
    val active_track: String? = null,
    val byod: DirectorSetupTrackDto = DirectorSetupTrackDto(),
    val saas: DirectorSaasSetupDto = DirectorSaasSetupDto(),
    val project: DirectorProjectSetupDto? = null,
    val next_step: String = "byod_setup",
    val deep_link: String = "settings"
)

data class DirectorReadinessDto(
    val project_id: String? = null,
    val overall: String = "blocked",
    val checked_at: String? = null,
    val resources: Map<String, ReadinessResourceDto> = emptyMap(),
    val blocking: List<ReadinessBlockDto> = emptyList(),
    val setup_hints: List<SetupHintDto> = emptyList(),
    val setup: DirectorSetupDto? = null
)

data class DirectorProjectCreatePayload(
    val project: ProjectDto? = null,
    val readiness: DirectorReadinessDto? = null
)

data class DirectorTimelineStageDto(
    val key: String = "",
    val label: String = "",
    val status: String = "pending"
)

data class DirectorTimelineEpisodeDto(
    val season_no: Int = 1,
    val episode_no: Int = 1,
    val state: String = "UNKNOWN",
    val qc_status: String = "PENDING",
    val approval_status: String = "PENDING",
    val scene_count: Int = 0,
    val clip_count: Int = 0
)

data class DirectorTimelineJobDto(
    val status: String = "",
    val failure_reason: String? = null,
    val retry_count: Int = 0,
    val retryable: Boolean = false
)

data class DirectorTimelineDto(
    val command_id: String? = null,
    val intent: String? = null,
    val command_status: String? = null,
    val stage_index: Int = 0,
    val stages: List<DirectorTimelineStageDto> = emptyList(),
    val episode: DirectorTimelineEpisodeDto? = null,
    val job: DirectorTimelineJobDto? = null,
    val updated_at: String? = null
)

data class DirectorPlanStepRequest(
    val intent: String,
    val season_no: Int? = null,
    val episode_no: Int? = null,
    val payload: JsonMap? = null
)

data class DirectorPlanRequest(
    val project_id: String,
    val goal: String? = null,
    val steps: List<DirectorPlanStepRequest>? = null
)

data class DirectorPlanStepDto(
    val order: Int = 0,
    val capability: String = "",
    val label: String = "",
    val risk: String = "",
    val required_role: String = "",
    val required_resources: List<String> = emptyList(),
    val missing_resources: List<String> = emptyList(),
    val ready: Boolean = false,
    val blocked_reason: String? = null,
    val action: DirectorActionDto? = null
)

data class DirectorPlanDto(
    val plan_id: String = "",
    val project_id: String = "",
    val goal: String? = null,
    val overall: String = "blocked",
    val steps: List<DirectorPlanStepDto> = emptyList(),
    val created_at: String? = null
)

data class PublishChannelDto(
    val id: String = "",
    val platform: String = "",
    val account_ref: String? = null,
    val channel_name: String? = null,
    val scopes: List<String> = emptyList(),
    val status: String = "active",
    val expires_at: String? = null,
    val last_verified_at: String? = null,
    val created_at: String? = null
)

data class PublishChannelsPayload(
    val channels: List<PublishChannelDto> = emptyList(),
    val configured: Map<String, Boolean> = emptyMap()
)

data class PublishOAuthStartPayload(
    val configured: Boolean = false,
    val authorization_url: String? = null,
    val state: String? = null
)

data class PublishChannelTestPayload(
    val ok: Boolean = false,
    val channel: PublishChannelDto? = null,
    val reason: String? = null
)

data class CpuTargetDto(
    val kind: String = "none",
    val badge: String = "",
    val worker_url: String? = null,
    val repository: String? = null,
    val workflow: String? = null,
    val ref: String = "main",
    val has_token: Boolean = false
)

data class CpuTestDto(
    val ok: Boolean = false,
    val kind: String = "none",
    val latencyMs: Long? = null,
    val status: Int? = null,
    val error: String? = null
)

data class SaasPlanDto(
    val key: String = "",
    val name: String = "",
    val description: String? = null,
    val price_inr: Double = 0.0,
    val price_usd: Double = 0.0,
    val byod_required: Boolean = true,
    val limits: Map<String, Double> = emptyMap(),
    val sort_order: Int = 0
)

data class SaasPlansPayload(
    val plans: List<SaasPlanDto> = emptyList(),
    val billing_enabled: Boolean = false
)

data class SaasSubscriptionDto(
    val plan_key: String = "free",
    val plan_name: String = "Free",
    val status: String = "active",
    val provider: String? = null,
    val current_period_end: String? = null,
    val cancel_at_period_end: Boolean = false,
    val limits: Map<String, Double> = emptyMap(),
    val byod_required: Boolean = true
)

data class SaasUsageDto(
    val window_days: Int = 30,
    val renders: Int = 0,
    val commands: Int = 0,
    val ai_tokens: Int = 0,
    val estimated_cost_usd: Double = 0.0,
    val limit: Int? = null,
    val remaining: Int? = null
)

data class ModelCatalogEntryDto(
    val provider: String = "",
    val model_id: String = "",
    val display_name: String = "",
    val capabilities: List<String> = emptyList(),
    val context_window: Int = 0,
    val input_cost: Double = 0.0,
    val output_cost: Double = 0.0,
    val status: String = "active",
    val validated: Boolean = false,
    val min_plan: String = "free",
    val notes: String? = null
)

data class RenderProfileDto(
    val key: String = "",
    val label: String = "",
    val description: String = "",
    val gpu_bundle: List<String> = emptyList(),
    val cpu_preset: String = "",
    val enabled: Boolean = true
)

data class ModelCatalogPayload(
    val models: List<ModelCatalogEntryDto> = emptyList(),
    val render_profiles: List<RenderProfileDto> = emptyList()
)

data class ModelSelectRequest(
    val purpose: String,
    val provider: String,
    val model_id: String,
    val render_profile: String? = null
)

data class ModelPreferenceDto(
    val purpose: String = "",
    val provider: String = "",
    val model_id: String = "",
    val render_profile: String? = null,
    val updated_at: String? = null
)

data class ModelPreferencesPayload(
    val preferences: List<ModelPreferenceDto> = emptyList()
)

data class ModelSelectionPayload(
    val stored: Boolean = false,
    val selection: JsonMap? = null,
    val model: ModelCatalogEntryDto? = null
)

data class HealthResponseDto(
    val ok: Boolean = false,
    val status: String? = null,
    val db: String? = null,
    val database: String? = null,
    val version: String? = null,
    val timestamp: String? = null
)

enum class CommandIntent {
    CREATE_PROJECT,
    OPEN_PROJECT,
    SAVE_BIBLE,
    BIBLE_CHAT,
    QUICK_GENERATE_REEL,
    GENERATE_EPISODE,
    REGENERATE_EPISODE,
    CONTINUE_EPISODE,
    QUICK_GENERATE_IMAGE,
    QUICK_GENERATE_VIDEO,
    SAVE_TO_PROJECT,
    VISION_ANALYSIS,
    CHANGE_CHARACTER_VOICE,
    PREVIEW_VOICE,
    LIST_VOICES,
    RESET_VOICE,
    CHECK_CANON,
    VIEW_CANON,
    APPROVE_CANON_CHANGE,
    REJECT_CANON_CHANGE,
    CHECK_CONTINUITY,
    CHECK_QUOTA,
    RETRY_FAILED,
    VIEW_STATE,
    VIEW_AUDIT,
    RUN_QC,
    PUBLISH_NOW,
    VIEW_ANALYTICS,
    ADMIN_START_KAGGLE,
    ADMIN_STOP_KAGGLE,
    ADMIN_STATUS,
    DB_TEST,
    SYSTEM_HEALTH
}

data class CreateCommandRequest(
    val project_id: String,
    val intent: String,
    val mode: String = "SAVE",
    val episode_no: Int? = null,
    val season_no: Int? = null,
    val payload: JsonMap = emptyMap()
)

data class ApiCommandRecordDto(
    val id: String,
    val project_id: String? = null,
    val intent: String? = null,
    val status: String? = null,
    val error_message: String? = null,
    val payload: JsonMap? = null,
    val result: JsonMap? = null,
    val created_at: String? = null,
    val updated_at: String? = null
) {
    val error: String?
        get() = error_message
}

data class SubmitCommandResultDto(
    val status: String? = null,
    val command_id: String? = null,
    val wf_key: String? = null,
    val command: ApiCommandRecordDto? = null
)

data class ProjectDto(
    val id: String,
    val name: String,
    val is_active: Boolean? = true,
    val story_bible: JsonMap? = null,
    val genre: String? = null,
    val visual_medium: String? = null,
    val visual_style: String? = null,
    val language: String? = null,
    val current_season: Int? = 1,
    val current_episode: Int? = 1,
    val budget_ceiling: Double? = null,
    val active_system_prompt_id: String? = null,
    val production_status: String? = null,
    val active_jobs_count: Int? = null,
    val latest_job_status: String? = null,
    val latest_job_at: String? = null
)

data class UpdateProjectSettingsRequest(
    val name: String? = null,
    val visual_medium: String? = null,
    val visual_style: String? = null,
    val language: String? = null,
    val script_word_count: Int? = null,
    val genre: String? = null,
    val auto_approve: Boolean? = null,
    val cover_image_url: String? = null,
    val budget_ceiling: Int? = null,
    val active_system_prompt_id: String? = null,
    val target_episode_count: Int? = null,
    val total_seasons: Int? = null,
    val episodes_per_season: Int? = null,
    val episode_duration_min: Int? = null,
    val project_format: String? = null
)

data class UpdateBudgetRequest(
    val budget_ceiling: Int
)

data class StorageUploadRequest(
    val key: String,
    val filename: String,
    val content_type: String,
    val data_base64: String
)

data class BiblePatchDto(
    val id: String,
    val draft_id: String? = null,
    val status: String? = null,
    val base_hash: String? = null,
    val base_version: Int? = null,
    val fields: JsonMap = emptyMap(),
    val entities: JsonMap = emptyMap(),
    val summary: String? = null,
    val created_at: String? = null,
    val expires_at: String? = null,
    val error: String? = null
)

data class ProjectOverviewDto(
    val project: ProjectDto? = null,
    val stats: JsonMap? = null,
    val counts: JsonMap? = null,
    val status: JsonMap? = null,
    val errors: JsonMap? = null,
    val series: JsonMap? = null,
    val latest_episode: JsonMap? = null,
    val next_episode: JsonMap? = null,
    val episodes_count: Int? = null,
    val characters_count: Int? = null,
    val scenes_count: Int? = null,
    val pending_approvals: Int? = null,
    val active_jobs: Int? = null,
    val canon_status: String? = null,
    val continuity_status: String? = null
)

data class EpisodeDto(
    val id: String,
    val project_id: String? = null,
    val season_no: Int? = null,
    val episode_no: Int,
    val title: String? = null,
    val synopsis: String? = null,
    val current_state: String? = null,
    val status: String? = null,
    val qc_status: String? = null,
    val continuity_status: String? = null,
    val approval_status: String? = null,
    val script_json: Any? = null,
    val output_media: JsonMap? = null,
    val artifact_manifest: JsonMap? = null,
    val master_video_url: String? = null,
    val thumbnail_url: String? = null,
    val viral_metadata: JsonMap? = null,
    val updated_at: String? = null
)

data class ClipDto(
    val id: String? = null,
    val scene_order: Int? = null,
    val scene_no: Int? = null,
    val clip_url: String? = null,
    @com.google.gson.annotations.SerializedName("playback_url")
    val playback_url: String? = null,
    val provider: String? = null,
    val duration_sec: Double? = null,
    val status: String? = null
)

data class SceneDto(
    val id: String,
    val episode_no: Int? = null,
    val scene_order: Int? = null,
    val scene_no: Int? = null,
    val description: String? = null,
    val visual_prompt: String? = null,
    val dialogue_speaker_id: String? = null,
    val voice_text: String? = null,
    val bgm_hint: String? = null,
    val sfx_hint: String? = null,
    val transition_in: String? = null,
    val transition_out: String? = null,
    val status: String? = null,
    val shot_manifest: List<JsonMap>? = null,
    val camera_json: JsonMap? = null,
    val continuity_json: JsonMap? = null,
    val scene_state_json: JsonMap? = null,
    val keyframe_url: String? = null,
    val clips: List<ClipDto>? = null
)

data class CharacterDto(
    val id: String? = null,
    val character_code: String? = null,
    val name: String? = null,
    val role: String? = null,
    val description: String? = null,
    val initial_status: String? = null,
    val image_url: String? = null,
    val canon_lock_status: String? = null,
    val visual_dna: JsonMap? = null,
    val voice_config: JsonMap? = null,
    val powers_and_lore: JsonMap? = null
)

data class JobDto(
    val id: String,
    val project_id: String? = null,
    val intent: String? = null,
    val status: String? = null,
    val episode_no: Int? = null,
    val episode_state: JsonMap? = null,
    val payload: JsonMap? = null,
    val pending_actions: List<JsonMap>? = null,
    val attempt_count: Int? = 0,
    val max_attempts: Int? = 3,
    val error_message: String? = null,
    val created_at: String? = null
)

data class ApprovalDecisionDto(
    val id: String,
    val project_id: String? = null,
    val type: String = "APPROVAL",
    val resource_id: String? = null,
    val resource_version: Int = 1,
    val status: String? = null,
    val risk: String? = null,
    @SerializedName("decision_reason", alternate = ["reason"]) val reason: String? = null,
    val decision: String? = null,
    val exact_diff: JsonMap? = null,
    val expires_at: String? = null,
    val created_at: String? = null
) {
    val resource_type: String
        get() = type
}

data class DecideApprovalRequest(
    val decision: String,
    val reason: String,
    val resource_version: Int = 1
)

data class QuickGenerateRequest(
    val prompt: String,
    val style_preset: String? = "anime_cinematic",
    val aspect_ratio: String? = "16:9",
    val duration_sec: Int? = null
)

data class VisionAnalyzeRequest(
    val media_url: String,
    val analysis_type: String = "GENERAL",
    val prompt: String = "Extract 11-field Visual DNA",
    val character_code: String? = null,
    val save_to_character: Boolean = false,
    val mode: String? = null
)

data class GenreTemplateDto(
    val id: String,
    val genre: String,
    val title: String,
    val visual_medium: String = "ANIME",
    val format: String = "SERIES",
    val model_hint: String? = null,
    val tags: List<String> = emptyList(),
    val prompt_text: String
)

data class PromptLibraryMetaDto(
    val categories: List<String> = emptyList(),
    val media: List<String> = emptyList(),
    val formats: List<String> = emptyList(),
    val models: List<String> = emptyList(),
    val genres: List<String> = emptyList(),
    val genre_definitions: List<JsonMap> = emptyList(),
    val medium_definitions: List<JsonMap> = emptyList(),
    val project_selected_genres: List<String> = emptyList(),
    val project_visual_medium: String = "ANIME",
    val project_format: String = "SERIES",
    val genre_templates: List<GenreTemplateDto> = emptyList()
)

data class MemoryItemDto(
    val id: String? = null,
    val owner_id: String? = null,
    val workspace_id: String? = null,
    val project_id: String? = null,
    val scope: String? = null,
    val content: String = "",
    val category: String? = null,
    val knowledge_status: String? = null,
    val idempotency_key: String? = null,
    val created_at: String? = null
)

data class MemoryReadResultDto(
    val status: String? = null,
    val memory_items: List<MemoryItemDto> = emptyList()
)

data class MemoryWriteResultDto(
    val status: String? = null,
    val memory_item: MemoryItemDto? = null,
    val deduplicated: Boolean = false,
    val errors: List<JsonMap> = emptyList()
)

data class SystemPromptDto(
    val id: String,
    val project_id: String? = null,
    val title: String,
    val visual_medium: String = "ANIME",
    val prompt_category: String? = "BIBLE",
    val genre: String? = null,
    val format: String? = null,
    val model_hint: String? = null,
    val tags: List<String> = emptyList(),
    val is_favorite: Boolean = false,
    val is_archived: Boolean = false,
    val version: Int = 1,
    val prompt_text: String,
    val is_default: Boolean? = false
)

data class PromptVersionDto(
    val id: String,
    val prompt_id: String? = null,
    val version: Int = 1,
    val title: String = "",
    val visual_medium: String = "ANIME",
    val prompt_category: String? = null,
    val genre: String? = null,
    val format: String? = null,
    val model_hint: String? = null,
    val prompt_text: String = "",
    val created_at: String? = null
)

data class CreateSystemPromptRequest(
    val project_id: String? = null,
    val title: String,
    val visual_medium: String,
    val prompt_category: String = "BIBLE",
    val genre: String? = null,
    val format: String? = null,
    val model_hint: String? = null,
    val tags: List<String> = emptyList(),
    val is_favorite: Boolean = false,
    val prompt_text: String,
    val set_active: Boolean = true
)

data class UpdateSystemPromptRequest(
    val title: String? = null,
    val visual_medium: String? = null,
    val prompt_category: String? = null,
    val genre: String? = null,
    val format: String? = null,
    val model_hint: String? = null,
    val tags: List<String>? = null,
    val is_favorite: Boolean? = null,
    val is_archived: Boolean? = null,
    val prompt_text: String? = null
)

data class CustomGpuConfigDto(
    val enabled: Boolean = false,
    val worker_url: String = "",
    val api_key: String? = null
)

data class KaggleAccountConfigDto(
    val username: String = "",
    val api_key: String = "",
    val notebook_slug: String? = "anime-gpu-worker",
    val worker_url: String? = null
)

data class TelegramStorageConfigDto(
    val bot_token: String = "",
    val storage_chat_id: String = "",
    val stream_bridge_base_url: String? = "https://api.bnai.dpdns.org/v1/media/telegram"
)

data class GpuSetupRequest(
    val preferred_mode: String = "KAGGLE_AUTO",
    val models_dataset_slug: String? = "bnaisolution/anime-engine-models-v1",
    val auto_deploy_kaggle: Boolean = true,
    val custom_gpu: CustomGpuConfigDto? = null,
    val kaggle_primary: KaggleAccountConfigDto? = null,
    val kaggle_secondary: KaggleAccountConfigDto? = null,
    val telegram_storage: TelegramStorageConfigDto? = null,
    val github_worker_url: String? = null
)

data class GpuSetupResponseDto(
    val ok: Boolean = false,
    val preferred_mode: String? = null,
    val kaggle_deploy: JsonMap? = null
)

interface AnimeApiService {
    @POST("api/v1/auth/login")
    suspend fun login(@Body request: LoginRequest): Response<LoginResponse>

    @POST("api/v1/auth/refresh")
    suspend fun refresh(@Body request: RefreshTokenRequest): Response<LoginResponse>

    @POST("api/v1/auth/logout")
    suspend fun logout(): Response<JsonMap>

    @GET("api/v1/auth/me")
    suspend fun getMe(): Response<AuthMeResponse>

    @POST("api/v1/ai/chat")
    suspend fun chatWithAi(@Body request: AiChatRequest): Response<AiChatResponse>

    @POST("api/v1/ai/director/chat")
    suspend fun directorChat(@Body request: AiChatRequest): Response<AiChatResponse>

    @POST("api/v1/ai/director/actions/execute")
    suspend fun executeDirectorAction(
        @Header("Idempotency-Key") idempotencyKey: String,
        @Body request: DirectorActionExecuteRequest
    ): Response<ApiEnvelope<DirectorActionExecutionDto>>

    @POST("api/v1/ai/director/conversation/clear")
    suspend fun clearDirectorConversation(@Body request: DirectorClearRequest): Response<JsonMap>

    @GET("api/v1/ai/director/capabilities")
    suspend fun directorCapabilities(): Response<ApiEnvelope<DirectorCapabilitiesPayload>>

    @POST("api/v1/ai/director/setup/project")
    suspend fun directorCreateProject(@Body body: JsonMap): Response<ApiEnvelope<DirectorProjectCreatePayload>>

    @GET("api/v1/ai/director/readiness")
    suspend fun directorReadiness(@Query("project_id") projectId: String? = null): Response<ApiEnvelope<DirectorReadinessDto>>

    @GET("api/v1/ai/director/timeline")
    suspend fun directorTimeline(
        @Query("project_id") projectId: String,
        @Query("command_id") commandId: String? = null,
        @Query("season_no") seasonNo: Int? = null,
        @Query("episode_no") episodeNo: Int? = null
    ): Response<ApiEnvelope<DirectorTimelineDto>>

    @POST("api/v1/ai/director/timeline/{command_id}/retry")
    suspend fun retryDirectorTimeline(
        @Path("command_id") commandId: String,
        @Header("Idempotency-Key") idempotencyKey: String,
        @Body request: DirectorTimelineRetryRequest
    ): Response<ApiEnvelope<DirectorActionExecutionDto>>

    @POST("api/v1/ai/director/plan")
    suspend fun directorPlan(@Body request: DirectorPlanRequest): Response<ApiEnvelope<DirectorPlanDto>>

    @GET("v1/anime/publish/channels")
    suspend fun publishChannels(): Response<ApiEnvelope<PublishChannelsPayload>>

    @POST("v1/anime/publish/oauth/{platform}/start")
    suspend fun startPublishOAuth(
        @Path("platform") platform: String,
        @Body body: JsonMap
    ): Response<ApiEnvelope<PublishOAuthStartPayload>>

    @POST("v1/anime/publish/channels/{id}/test")
    suspend fun testPublishChannel(@Path("id") channelId: String): Response<ApiEnvelope<PublishChannelTestPayload>>

    @POST("v1/anime/publish/channels/{id}/disconnect")
    suspend fun disconnectPublishChannel(@Path("id") channelId: String): Response<ApiEnvelope<JsonMap>>

    @GET("v1/anime/infrastructure/cpu/target")
    suspend fun cpuTarget(): Response<ApiEnvelope<CpuTargetDto>>

    @POST("v1/anime/infrastructure/cpu/test")
    suspend fun testCpuTarget(): Response<ApiEnvelope<CpuTestDto>>

    @GET("v1/anime/saas/plans")
    suspend fun saasPlans(): Response<ApiEnvelope<SaasPlansPayload>>

    @GET("v1/anime/saas/subscription")
    suspend fun saasSubscription(): Response<ApiEnvelope<SaasSubscriptionDto>>

    @GET("v1/anime/saas/usage")
    suspend fun saasUsage(@Query("days") days: Int = 30): Response<ApiEnvelope<SaasUsageDto>>

    @GET("api/v1/ai/models/catalog")
    suspend fun modelCatalog(): Response<ApiEnvelope<ModelCatalogPayload>>

    @GET("api/v1/ai/models/preferences")
    suspend fun modelPreferences(): Response<ApiEnvelope<ModelPreferencesPayload>>

    @POST("api/v1/ai/models/select")
    suspend fun selectModel(@Body request: ModelSelectRequest): Response<ApiEnvelope<ModelSelectionPayload>>

    @GET("v1/anime/health")
    suspend fun getAnimeHealth(): Response<HealthResponseDto>

    @POST("v1/anime/commands")
    suspend fun submitCommand(
        @Header("Idempotency-Key") idempotencyKey: String,
        @Body body: CreateCommandRequest
    ): Response<ApiEnvelope<SubmitCommandResultDto>>

    @GET("v1/anime/commands/{id}")
    suspend fun getCommandStatus(@Path("id") commandId: String): Response<ApiEnvelope<ApiCommandRecordDto>>

    @GET("v1/anime/projects")
    suspend fun getProjects(): Response<ApiEnvelope<List<ProjectDto>>>

    @POST("v1/anime/projects")
    suspend fun createProjectSync(@Body body: JsonMap): Response<ApiEnvelope<ProjectDto>>

    @DELETE("v1/anime/projects/{id}")
    suspend fun deleteProject(@Path("id") projectId: String): Response<ApiEnvelope<JsonMap>>

    @GET("v1/anime/projects/{id}/overview")
    suspend fun getProjectOverview(@Path("id") projectId: String): Response<ApiEnvelope<ProjectOverviewDto>>

    @PATCH("v1/anime/projects/{id}")
    suspend fun updateProjectSettings(
        @Path("id") projectId: String,
        @Body body: UpdateProjectSettingsRequest
    ): Response<ApiEnvelope<ProjectDto>>

    @PATCH("v1/anime/projects/{id}/bible")
    suspend fun updateProjectBible(
        @Path("id") projectId: String,
        @Body body: JsonMap
    ): Response<ApiEnvelope<JsonMap>>

    @GET("v1/anime/projects/{id}/bible/patches")
    suspend fun getBiblePatches(@Path("id") projectId: String): Response<ApiEnvelope<List<BiblePatchDto>>>

    @POST("v1/anime/projects/{id}/bible/patches/{patchId}/approve")
    suspend fun approveBiblePatch(
        @Path("id") projectId: String,
        @Path("patchId") patchId: String,
        @Body body: JsonMap
    ): Response<ApiEnvelope<JsonMap>>

    @POST("v1/anime/projects/{id}/bible/patches/{patchId}/reject")
    suspend fun rejectBiblePatch(
        @Path("id") projectId: String,
        @Path("patchId") patchId: String,
        @Body body: JsonMap
    ): Response<ApiEnvelope<JsonMap>>

    @POST("v1/anime/prompts/{promptId}/activate")
    suspend fun activateSystemPrompt(
        @Path("promptId") promptId: String,
        @Body body: JsonMap
    ): Response<ApiEnvelope<JsonMap>>

    @PATCH("v1/anime/projects/{id}/budget")
    suspend fun updateProjectBudget(
        @Path("id") projectId: String,
        @Body body: UpdateBudgetRequest
    ): Response<ApiEnvelope<JsonMap>>

    @GET("v1/anime/projects/{id}/episodes")
    suspend fun getProjectEpisodes(
        @Path("id") projectId: String,
        @Query("seasonNo") seasonNo: Int? = null
    ): Response<ApiEnvelope<List<EpisodeDto>>>

    @GET("v1/anime/projects/{id}/episodes/{episodeNo}")
    suspend fun getEpisodeDetail(@Path("id") projectId: String, @Path("episodeNo") episodeNo: Int): Response<ApiEnvelope<EpisodeDto>>

    @PATCH("v1/anime/projects/{id}/episodes/{episodeNo}")
    suspend fun updateEpisode(
        @Path("id") projectId: String,
        @Path("episodeNo") episodeNo: Int,
        @Body body: JsonMap
    ): Response<ApiEnvelope<EpisodeDto>>

    @POST("v1/anime/projects/{id}/episodes/{episodeNo}/approval")
    suspend fun decideEpisodeApproval(
        @Path("id") projectId: String,
        @Path("episodeNo") episodeNo: Int,
        @Body body: JsonMap
    ): Response<ApiEnvelope<EpisodeDto>>

    @GET("v1/anime/projects/{id}/episodes/{episodeNo}/plan")
    suspend fun getEpisodePlan(
        @Path("id") projectId: String,
        @Path("episodeNo") episodeNo: Int,
        @Query("seasonNo") seasonNo: Int? = null
    ): Response<ApiEnvelope<JsonMap>>

    @GET("v1/anime/projects/{id}/episodes/{episodeNo}/scenes")
    suspend fun getEpisodeScenes(
        @Path("id") projectId: String,
        @Path("episodeNo") episodeNo: Int,
        @Query("seasonNo") seasonNo: Int? = null
    ): Response<ApiEnvelope<List<SceneDto>>>

    @PATCH("v1/anime/projects/{id}/episodes/{episodeNo}/scenes/{sceneId}")
    suspend fun updateScene(
        @Path("id") projectId: String,
        @Path("episodeNo") episodeNo: Int,
        @Path("sceneId") sceneId: String,
        @Body body: JsonMap
    ): Response<ApiEnvelope<SceneDto>>

    @GET("v1/anime/projects/{id}/media")
    suspend fun getProjectMedia(@Path("id") projectId: String): Response<ApiEnvelope<JsonMap>>

    @GET("v1/anime/projects/{id}/jobs")
    suspend fun getProjectJobs(@Path("id") projectId: String): Response<ApiEnvelope<List<JobDto>>>

    @GET("v1/anime/projects/{id}/jobs/{jobId}")
    suspend fun getJobDetail(@Path("id") projectId: String, @Path("jobId") jobId: String): Response<ApiEnvelope<JobDto>>

    @POST("v1/anime/projects/{id}/jobs/{jobId}/cancel")
    suspend fun cancelJob(
        @Path("id") projectId: String,
        @Path("jobId") jobId: String
    ): Response<ApiEnvelope<JsonMap>>

    @GET("v1/anime/projects/{id}/bible")
    suspend fun getProjectBible(@Path("id") projectId: String): Response<ApiEnvelope<JsonMap>>

    @GET("v1/anime/projects/{id}/canon")
    suspend fun getProjectCanon(@Path("id") projectId: String): Response<ApiEnvelope<List<JsonMap>>>

    @GET("v1/anime/projects/{id}/canon/proposals")
    suspend fun getCanonProposals(@Path("id") projectId: String): Response<ApiEnvelope<List<JsonMap>>>

    @GET("v1/anime/projects/{id}/characters")
    suspend fun getProjectCharacters(@Path("id") projectId: String): Response<ApiEnvelope<List<CharacterDto>>>

    @POST("v1/anime/projects/{id}/characters")
    suspend fun createCharacter(
        @Path("id") projectId: String,
        @Body body: JsonMap
    ): Response<ApiEnvelope<CharacterDto>>

    @PATCH("v1/anime/projects/{id}/characters/{cid}")
    suspend fun updateCharacter(
        @Path("id") projectId: String,
        @Path("cid") characterIdOrCode: String,
        @Body body: JsonMap
    ): Response<ApiEnvelope<CharacterDto>>

    @GET("v1/anime/projects/{id}/timeline")
    suspend fun getProjectTimeline(@Path("id") projectId: String): Response<ApiEnvelope<List<JsonMap>>>

    @GET("v1/anime/projects/{id}/analytics")
    suspend fun getProjectAnalytics(@Path("id") projectId: String): Response<ApiEnvelope<JsonMap>>

    @GET("v1/anime/projects/{id}/audit")
    suspend fun getProjectAudit(@Path("id") projectId: String): Response<ApiEnvelope<List<JsonMap>>>

    @GET("v1/anime/projects/{id}/notifications")
    suspend fun getProjectNotifications(@Path("id") projectId: String): Response<ApiEnvelope<List<JsonMap>>>

    @POST("v1/anime/projects/{id}/quick/image")
    suspend fun quickGenerateImage(
        @Path("id") projectId: String,
        @Header("Idempotency-Key") idempotencyKey: String,
        @Body body: QuickGenerateRequest
    ): Response<ApiEnvelope<SubmitCommandResultDto>>

    @POST("v1/anime/projects/{id}/quick/video")
    suspend fun quickGenerateVideo(
        @Path("id") projectId: String,
        @Header("Idempotency-Key") idempotencyKey: String,
        @Body body: QuickGenerateRequest
    ): Response<ApiEnvelope<SubmitCommandResultDto>>

    @POST("v1/anime/projects/{id}/vision/analyze")
    suspend fun analyzeVision(
        @Path("id") projectId: String,
        @Header("Idempotency-Key") idempotencyKey: String,
        @Body body: VisionAnalyzeRequest
    ): Response<ApiEnvelope<SubmitCommandResultDto>>

    @GET("v1/anime/projects/{id}/approvals")
    suspend fun getProjectApprovals(@Path("id") projectId: String): Response<ApiEnvelope<List<ApprovalDecisionDto>>>

    @POST("v1/anime/projects/{id}/approvals/{approvalId}/decisions")
    suspend fun decideApproval(
        @Path("id") projectId: String,
        @Path("approvalId") approvalId: String,
        @Header("Idempotency-Key") idempotencyKey: String,
        @Body body: DecideApprovalRequest
    ): Response<ApiEnvelope<ApprovalDecisionDto>>

    @GET("v1/anime/admin/workflows")
    suspend fun getAdminWorkflows(@Query("project_id") projectId: String): Response<ApiEnvelope<List<JsonMap>>>

    @GET("v1/anime/admin/queues")
    suspend fun getAdminQueues(@Query("project_id") projectId: String): Response<ApiEnvelope<JsonMap>>

    @GET("v1/admin/anime/workers")
    suspend fun getAdminWorkers(@Query("project_id") projectId: String): Response<ApiEnvelope<List<JsonMap>>>

    @GET("v1/admin/anime/ledger/summary")
    suspend fun getLedgerSummary(@Query("project_id") projectId: String): Response<ApiEnvelope<JsonMap>>

    @POST("api/v1/memory/read")
    suspend fun readMemory(@Body body: JsonMap): Response<MemoryReadResultDto>

    @POST("api/v1/memory/write")
    suspend fun writeMemory(@Body body: JsonMap): Response<MemoryWriteResultDto>

    @POST("api/v1/memory/correct")
    suspend fun correctMemory(@Body body: JsonMap): Response<MemoryWriteResultDto>

    @POST("api/v1/memory/delete")
    suspend fun deleteMemory(@Body body: JsonMap): Response<JsonMap>

    @POST("api/v1/memory/reconcile")
    suspend fun reconcileMemory(@Body body: JsonMap): Response<JsonMap>

    @GET("v1/anime/prompts/library/meta")
    suspend fun getPromptLibraryMeta(
        @Query("project_id") projectId: String? = null
    ): Response<ApiEnvelope<PromptLibraryMetaDto>>

    @GET("v1/anime/prompts")
    suspend fun getSystemPrompts(
        @Query("project_id") projectId: String? = null,
        @Query("prompt_category") promptCategory: String? = null,
        @Query("q") query: String? = null,
        @Query("is_favorite") favoritesOnly: Boolean? = null,
        @Query("genre") genre: String? = null,
        @Query("format") format: String? = null
    ): Response<ApiEnvelope<List<SystemPromptDto>>>

    @GET("v1/anime/prompts/{promptId}/versions")
    suspend fun getPromptVersions(
        @Path("promptId") promptId: String
    ): Response<ApiEnvelope<List<PromptVersionDto>>>

    @POST("v1/anime/prompts/{promptId}/associate")
    suspend fun associatePromptWithProject(
        @Path("promptId") promptId: String,
        @Body body: JsonMap
    ): Response<ApiEnvelope<JsonMap>>

    @POST("v1/anime/prompts")
    suspend fun createSystemPrompt(@Body body: CreateSystemPromptRequest): Response<ApiEnvelope<SystemPromptDto>>

    @PATCH("v1/anime/prompts/{promptId}")
    suspend fun updateSystemPrompt(
        @Path("promptId") promptId: String,
        @Body body: UpdateSystemPromptRequest
    ): Response<ApiEnvelope<SystemPromptDto>>

    @POST("v1/anime/prompts/{promptId}/favorite")
    suspend fun togglePromptFavorite(@Path("promptId") promptId: String): Response<ApiEnvelope<SystemPromptDto>>

    @DELETE("v1/anime/prompts/{promptId}")
    suspend fun deleteSystemPrompt(@Path("promptId") promptId: String): Response<ApiEnvelope<JsonMap>>

    @GET("v1/anime/platform/status")
    suspend fun getPlatformManagedStatus(): Response<ApiEnvelope<JsonMap>>

    @GET("v1/anime/owner/replication/status")
    suspend fun getReplicationStatus(): Response<ApiEnvelope<JsonMap>>

    @GET("v1/anime/owner/quota")
    suspend fun getOwnerQuota(): Response<ApiEnvelope<JsonMap>>

    @GET("v1/anime/owner/tenants")
    suspend fun getOwnerTenants(): Response<ApiEnvelope<List<JsonMap>>>

    @GET("v1/anime/owner/tenant-databases")
    suspend fun getOwnerTenantDatabases(
        @Query("status") status: String? = null,
        @Query("mode") mode: String? = null,
        @Query("provider") provider: String? = null,
        @Query("q") query: String? = null
    ): Response<ApiEnvelope<List<JsonMap>>>

    @GET("v1/anime/owner/tenant-databases/{tenantId}/audit")
    suspend fun getOwnerTenantDatabaseAudit(
        @Path("tenantId") tenantId: String,
        @Query("limit") limit: Int = 20
    ): Response<ApiEnvelope<List<JsonMap>>>

    @POST("v1/anime/owner/tenant-databases/{tenantId}/health-check")
    suspend fun recheckOwnerTenantDatabase(@Path("tenantId") tenantId: String): Response<ApiEnvelope<JsonMap>>

    @POST("v1/anime/owner/tenant-databases/{tenantId}/provision")
    suspend fun provisionOwnerTenantDatabase(@Path("tenantId") tenantId: String): Response<ApiEnvelope<JsonMap>>

    @GET("v1/anime/owner/features")
    suspend fun getOwnerFeatureFlags(): Response<ApiEnvelope<JsonMap>>

    @GET("v1/anime/tenants/me/database")
    suspend fun getTenantDatabase(): Response<ApiEnvelope<JsonMap>>

    @POST("v1/anime/tenants/me/database/test")
    suspend fun testTenantDatabase(@Body body: JsonMap): Response<ApiEnvelope<JsonMap>>

    @POST("v1/anime/tenants/me/database/connect")
    suspend fun connectTenantDatabase(@Body body: JsonMap): Response<ApiEnvelope<JsonMap>>

    @DELETE("v1/anime/tenants/me/database")
    suspend fun disconnectTenantDatabase(): Response<ApiEnvelope<JsonMap>>

    @GET("v1/anime/tenants/me/database/health")
    suspend fun getTenantDatabaseHealth(): Response<ApiEnvelope<JsonMap>>

    @POST("v1/anime/tenants/me/database/migrate")
    suspend fun migrateTenantProjects(@Body body: JsonMap): Response<ApiEnvelope<JsonMap>>

    @GET("v1/anime/tenants/me/wallet")
    suspend fun getTenantWallet(): Response<ApiEnvelope<JsonMap>>

    @GET("v1/anime/owner/tenants/{tenantId}/wallet")
    suspend fun getOwnerTenantWallet(@Path("tenantId") tenantId: String): Response<ApiEnvelope<JsonMap>>

    @GET("v1/anime/ready")
    suspend fun getReadiness(): Response<JsonMap>

    @GET("v1/anime/storage/status")
    suspend fun getStorageStatus(): Response<ApiEnvelope<JsonMap>>

    @POST("v1/anime/storage/upload")
    suspend fun uploadStorageObject(@Body body: StorageUploadRequest): Response<ApiEnvelope<JsonMap>>

    @GET("v1/anime/infrastructure/gpu")
    suspend fun getGpuConfig(): Response<ApiEnvelope<JsonMap>>

    @POST("v1/anime/infrastructure/gpu")
    suspend fun saveGpuConfig(@Body request: GpuSetupRequest): Response<ApiEnvelope<GpuSetupResponseDto>>

    @POST("v1/anime/infrastructure/gpu")
    suspend fun saveGpuConfigRaw(@Body request: JsonMap): Response<ApiEnvelope<JsonMap>>

    @GET("v1/anime/projects/{id}/quota")
    suspend fun getProjectQuota(@Path("id") projectId: String): Response<ApiEnvelope<JsonMap>>

    @GET("v1/anime/projects/{id}/continuity")
    suspend fun getProjectContinuity(@Path("id") projectId: String): Response<ApiEnvelope<List<JsonMap>>>

    @GET("v1/anime/projects/{id}/retries")
    suspend fun getProjectRetries(@Path("id") projectId: String): Response<ApiEnvelope<List<JsonMap>>>

    @GET("v1/anime/projects/{id}/characters/{characterId}/reference-history")
    suspend fun getCharacterReferenceHistory(
        @Path("id") projectId: String,
        @Path("characterId") characterId: String
    ): Response<ApiEnvelope<List<JsonMap>>>

    @GET("v1/anime/projects/{id}/{category}")
    suspend fun getProjectCategoryList(
        @Path("id") projectId: String,
        @Path("category") category: String
    ): Response<ApiEnvelope<List<JsonMap>>>
}
