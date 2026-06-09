@file:OptIn(kotlin.time.ExperimentalTime::class)

package io.github.chlwhdtn03.handy.screen.dashboard

import io.github.chlwhdtn03.data.Attachment
import io.github.chlwhdtn03.data.Discussion
import io.github.chlwhdtn03.handy.DashboardUiState
import io.github.chlwhdtn03.data.AttendanceType
import io.github.chlwhdtn03.data.ScoredAssignment
import io.github.chlwhdtn03.data.Subject
import io.github.chlwhdtn03.data.Term
import io.github.chlwhdtn03.data.TodoList
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import kotlin.time.Instant

private val dashboardCacheJson = Json {
    ignoreUnknownKeys = true
    encodeDefaults = true
}

@Serializable
private data class DashboardCachePayload(
    val subjects: List<CachedSubject>,
    val terms: List<CachedTerm>,
    val selectedTermId: Int? = null,
    val expandedSubjectIds: Set<Int> = emptySet(),
    val lastSyncedAtEpochMillis: Long? = null,
)

@Serializable
private data class CachedSubject(
    val id: Int,
    val termId: Int,
    val termName: String,
    val name: String,
    val professor: String,
    val totalStudents: Int,
    val todoList: List<CachedTodoList>,
    val attendances: List<List<String>>,
    val discussions: List<CachedDiscussion>,
    val scoredAssignments: List<CachedScoredAssignment>,
)

@Serializable
private data class CachedTodoList(
    val sectionId: Int,
    val unitId: Int,
    val componentId: Int,
    val generatedFromLectureContent: Boolean,
    val componentType: String,
    val assignmentId: Int? = null,
    val title: String,
    val dueDate: String = "",
)

@Serializable
private data class CachedDiscussion(
    val id: Int,
    val title: String,
    val message: String,
    val url: String,
    val published: Boolean,
    val readState: String,
    val createdAt: String,
    val discussionType: String,
    val attachments: List<CachedAttachment>,
    val userName: String,
)

@Serializable
private data class CachedAttachment(
    val id: Int,
    val uuid: String,
    val folderId: String = "",
    val displayName: String = "",
    val fileName: String = "",
    val contentType: String = "",
    val url: String,
    val size: Long,
    val thumbnailUrl: String = "",
    val createdAt: String = "",
    val updatedAt: String = "",
    val modifiedAt: String = "",
    val mimeClass: String = "",
)

@Serializable
private data class CachedScoredAssignment(
    val groupName: String,
    val name: String,
    val score: Double,
    val maxScore: Double,
)

@Serializable
private data class CachedTerm(
    val id: Int,
    val name: String,
    val startAtEpochMillis: Long? = null,
    val endAtEpochMillis: Long? = null,
)

internal fun DashboardUiState.serializeForCache(): String {
    return dashboardCacheJson.encodeToString(
        DashboardCachePayload(
            subjects = subjects.map(Subject::toCachedSubject),
            terms = terms.mapNotNull(Term::toCachedTerm),
            selectedTermId = selectedTermId,
            expandedSubjectIds = expandedSubjectIds,
            lastSyncedAtEpochMillis = lastSyncedAt?.toEpochMilliseconds(),
        ),
    )
}

internal fun deserializeDashboardCache(raw: String): DashboardUiState? {
    return runCatching {
        dashboardCacheJson
            .decodeFromString<DashboardCachePayload>(raw)
            .toDashboardUiState()
    }.getOrNull()
}

private fun DashboardCachePayload.toDashboardUiState(): DashboardUiState {
    val restoredSubjects = subjects.map(CachedSubject::toSubject)
    val restoredIds = restoredSubjects.map { it.id }.toSet()

    return DashboardUiState(
        subjects = restoredSubjects,
        terms = terms.map(CachedTerm::toTerm),
        selectedTermId = selectedTermId,
        expandedSubjectIds = expandedSubjectIds.intersect(restoredIds),
        lastSyncedAt = lastSyncedAtEpochMillis?.let(Instant::fromEpochMilliseconds),
    )
}

private fun Subject.toCachedSubject(): CachedSubject {
    return CachedSubject(
        id = id,
        termId = termId,
        termName = termName,
        name = name,
        professor = professor,
        totalStudents = totalStudents,
        todoList = todoList.map(TodoList::toCachedTodoList),
        attendances = attendances.map { statuses -> statuses.map(AttendanceType::name) },
        discussions = discussions.map(Discussion::toCachedDiscussion),
        scoredAssignments = scoredAssignments.map(ScoredAssignment::toCachedScoredAssignment),
    )
}

private fun CachedSubject.toSubject(): Subject {
    return Subject(
        id = id,
        termId = termId,
        termName = termName,
        name = name,
        professor = professor,
        totalStudents = totalStudents,
        todoList = todoList.map(CachedTodoList::toTodoList),
        attendances = attendances.map { statuses ->
            statuses.map { rawStatus ->
                runCatching { AttendanceType.valueOf(rawStatus) }.getOrDefault(AttendanceType.NONE)
            }
        },
        discussions = discussions.map(CachedDiscussion::toDiscussion),
        scoredAssignments = scoredAssignments.map(CachedScoredAssignment::toScoredAssignment),
    )
}

private fun TodoList.toCachedTodoList(): CachedTodoList {
    return CachedTodoList(
        sectionId = section_id,
        unitId = unit_id,
        componentId = component_id,
        generatedFromLectureContent = generated_from_lecture_content,
        componentType = component_type,
        assignmentId = assignment_id,
        title = title,
        dueDate = due_date.orEmpty(),
    )
}

private fun CachedTodoList.toTodoList(): TodoList {
    return TodoList(
        section_id = sectionId,
        unit_id = unitId,
        component_id = componentId,
        generated_from_lecture_content = generatedFromLectureContent,
        component_type = componentType,
        assignment_id = assignmentId,
        title = title,
        due_date = dueDate,
    )
}

private fun Discussion.toCachedDiscussion(): CachedDiscussion {
    return CachedDiscussion(
        id = id,
        title = title,
        message = message,
        url = url,
        published = published,
        readState = read_state,
        createdAt = created_at,
        discussionType = discussion_type,
        attachments = attachments.map(Attachment::toCachedAttachment),
        userName = user_name.orEmpty(),
    )
}

private fun CachedDiscussion.toDiscussion(): Discussion {
    return Discussion(
        id = id,
        title = title,
        message = message,
        url = url,
        published = published,
        read_state = readState,
        created_at = createdAt,
        discussion_type = discussionType,
        attachments = attachments.map(CachedAttachment::toAttachment),
        user_name = userName,
    )
}

private fun Attachment.toCachedAttachment(): CachedAttachment {
    return CachedAttachment(
        id = id,
        uuid = uuid,
        folderId = folder_id.orEmpty(),
        displayName = display_name.orEmpty(),
        fileName = file_name.orEmpty(),
        contentType = content_type.orEmpty(),
        url = url,
        size = size,
        thumbnailUrl = thumbnail_url.orEmpty(),
        createdAt = created_at.orEmpty(),
        updatedAt = updated_at.orEmpty(),
        modifiedAt = modified_at.orEmpty(),
        mimeClass = mime_class.orEmpty(),
    )
}

private fun CachedAttachment.toAttachment(): Attachment {
    return Attachment(
        id = id,
        uuid = uuid,
        folder_id = folderId,
        display_name = displayName,
        file_name = fileName,
        content_type = contentType,
        url = url,
        size = size,
        thumbnail_url = thumbnailUrl,
        created_at = createdAt,
        updated_at = updatedAt,
        modified_at = modifiedAt,
        mime_class = mimeClass,
    )
}

private fun ScoredAssignment.toCachedScoredAssignment(): CachedScoredAssignment {
    return CachedScoredAssignment(
        groupName = groupName,
        name = name,
        score = score,
        maxScore = maxScore,
    )
}

private fun CachedScoredAssignment.toScoredAssignment(): ScoredAssignment {
    return ScoredAssignment(
        groupName = groupName,
        name = name,
        score = score,
        maxScore = maxScore,
    )
}

private fun Term.toCachedTerm(): CachedTerm? {
    val termId = id ?: return null
    return CachedTerm(
        id = termId,
        name = name.orEmpty(),
        startAtEpochMillis = start_at?.toEpochMilliseconds(),
        endAtEpochMillis = end_at?.toEpochMilliseconds(),
    )
}

private fun CachedTerm.toTerm(): Term {
    return Term(
        id = id,
        name = name,
        start_at = startAtEpochMillis?.let(Instant::fromEpochMilliseconds),
        end_at = endAtEpochMillis?.let(Instant::fromEpochMilliseconds),
    )
}
