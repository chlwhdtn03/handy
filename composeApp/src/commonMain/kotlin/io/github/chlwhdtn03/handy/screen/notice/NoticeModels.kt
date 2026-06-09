package io.github.chlwhdtn03.handy.screen.notice

import io.github.chlwhdtn03.data.Discussion
import io.github.chlwhdtn03.handy.NoticeDetailUiState
import io.github.chlwhdtn03.handy.courseCode
import io.github.chlwhdtn03.handy.displayTitle
import io.github.chlwhdtn03.data.Subject

internal data class NoticeEntry(
    val subjectId: Int,
    val subjectTitle: String,
    val courseCode: String?,
    val professor: String,
    val termName: String,
    val discussion: Discussion,
) {
    val key: String
        get() = "$subjectId-${discussion.id}"
}

internal fun List<Subject>.noticeEntries(): List<NoticeEntry> {
    return flatMap { subject ->
        subject.discussions.map { discussion ->
            subject.toNoticeEntry(discussion)
        }
    }.sortedByDescending { it.discussion.created_at }
}

internal fun Subject.toNoticeEntry(discussion: Discussion): NoticeEntry {
    return NoticeEntry(
        subjectId = id,
        subjectTitle = displayTitle(),
        courseCode = courseCode(),
        professor = professor,
        termName = termName,
        discussion = discussion,
    )
}

internal fun NoticeEntry.toNoticeDetailUiState(): NoticeDetailUiState {
    return NoticeDetailUiState(
        subjectTitle = subjectTitle,
        courseCode = courseCode,
        professor = professor,
        termName = termName,
        discussion = discussion,
    )
}
