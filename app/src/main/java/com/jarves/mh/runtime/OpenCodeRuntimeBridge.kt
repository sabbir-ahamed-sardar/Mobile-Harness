package com.jarves.mh.runtime

import android.content.Context
import com.jarves.mh.model.ChatMessage
import com.jarves.mh.model.ChangeItem
import com.jarves.mh.model.ProjectKind
import com.jarves.mh.model.ProviderProfile
import com.jarves.mh.model.RuntimeEvent
import com.jarves.mh.model.ToolRequest
import java.io.File
import java.util.UUID
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.launch

/**
 * OpenCode chat bridge. Existing agent bridges remain unchanged.
 * OpenCode manages its own provider authentication inside the guest.
 */
/** Validates both stored and fallback model IDs before passing them to the CLI. */
internal object OpenCodeModelSelection {
    private val validModelId = Regex("[A-Za-z0-9][A-Za-z0-9._-]*/[A-Za-z0-9][A-Za-z0-9._:/+-]*")

    fun resolve(savedModel: String?, fallbackModel: String?): String? =
        sequenceOf(savedModel, fallbackModel)
            .mapNotNull { it?.trim()?.takeIf(validModelId::matches) }
            .firstOrNull()
}

internal class OpenCodeRuntimeBridge(
    private val context: Context,
    private val fileChanges: RuntimeBridge,
    private val installer: RuntimeInstaller = RuntimeInstaller(context),
) : RuntimeBridge {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val eventBus = MutableSharedFlow<RuntimeEvent>(extraBufferCapacity = 128)
    override val events = eventBus.asSharedFlow()
    private val workspaceRoot = File(context.filesDir, "workspaces")
    private val modelPreferences = context.getSharedPreferences("opencode_model_selection", Context.MODE_PRIVATE)
    @Volatile private var active: Job? = null
    @Volatile private var activeId: String? = null

    override suspend fun startSession(
        projectId: String,
        projectSlug: String,
        projectKind: ProjectKind,
        prompt: String,
        conversationHistory: List<ChatMessage>,
        provider: ProviderProfile,
        selectedSkill: String?,
    ): String {
        require(projectId.matches(Regex("[a-zA-Z0-9_-]+"))) { "Invalid project ID" }
        require(prompt.isNotBlank()) { "Prompt cannot be blank" }
        stopActiveSession()
        val id = UUID.randomUUID().toString()
        activeId = id
        val workspace = File(workspaceRoot, projectId)
        active = scope.launch {
            eventBus.emit(RuntimeEvent.SessionStarted(id))
            try {
                check(installer.isOpenCodeInstalled()) {
                    "OpenCode CLI is not installed. Install OpenCode before starting chat."
                }
                check(workspace.isDirectory || workspace.mkdirs()) {
                    "Cannot create project workspace"
                }
                val model = checkNotNull(OpenCodeModelSelection.resolve(
                    modelPreferences.getString("model_id", null), null,
                )) { "Select a model in Agent → OpenCode before sending." }
                AgentSkillSession.prepare(
                    context, installer.installedRuntime(), com.jarves.mh.model.AgentKind.OPENCODE,
                    projectId, workspace, "/workspace", selectedSkill,
                ).use { skills ->
                    OpenCodeProotLauncher(installer, skills?.binds.orEmpty()).session().run(
                        workspace = workspace,
                        prompt = skills?.prompt(prompt, selectedSkill) ?: prompt,
                        model = model,
                        onText = { eventBus.emit(RuntimeEvent.AssistantDelta(id, it)) },
                    )
                }
                eventBus.emit(RuntimeEvent.SessionCompleted(id))
            } catch (cancelled: CancellationException) {
                eventBus.emit(RuntimeEvent.SessionFailed(id, "Session cancelled"))
                throw cancelled
            } catch (failure: Exception) {
                eventBus.emit(RuntimeEvent.SessionFailed(id, failure.message ?: "OpenCode failed"))
            } finally {
                if (activeId == id) activeId = null
            }
        }
        return id
    }

    override suspend fun respondToApproval(request: ToolRequest, approved: Boolean) {
        error("OpenCode interactive approvals are not supported by this bridge")
    }

    override suspend fun stopSession(sessionId: String) {
        if (activeId == sessionId) stopActiveSession()
    }

    override suspend fun stopActiveSession() {
        active?.cancel()
        active = null
        activeId = null
    }

    override suspend fun undoLastChanges(projectId: String): Boolean = fileChanges.undoLastChanges(projectId)
    override suspend fun acceptLastChanges(projectId: String) = fileChanges.acceptLastChanges(projectId)
    override suspend fun loadPendingChanges(projectId: String): List<ChangeItem> = fileChanges.loadPendingChanges(projectId)
    override suspend fun undoFileChange(projectId: String, path: String): Boolean = fileChanges.undoFileChange(projectId, path)
    override suspend fun acceptFileChange(projectId: String, path: String): Boolean = fileChanges.acceptFileChange(projectId, path)
}
