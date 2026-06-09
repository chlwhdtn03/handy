@file:OptIn(kotlin.time.ExperimentalTime::class)

package io.github.chlwhdtn03.handy.screen.dashboard

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeContentPadding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import io.github.chlwhdtn03.data.Discussion
import io.github.chlwhdtn03.handy.AppShape
import io.github.chlwhdtn03.handy.CardShape
import io.github.chlwhdtn03.handy.DashboardUiState
import io.github.chlwhdtn03.handy.EmptySectionCopy
import io.github.chlwhdtn03.handy.ErrorCard
import io.github.chlwhdtn03.handy.InfoLine
import io.github.chlwhdtn03.handy.ItemShape
import io.github.chlwhdtn03.handy.LabelPill
import io.github.chlwhdtn03.handy.LoadingProgressBlock
import io.github.chlwhdtn03.handy.PageBackground
import io.github.chlwhdtn03.handy.PillShape
import io.github.chlwhdtn03.handy.SmallMetaPill
import io.github.chlwhdtn03.handy.SummaryPill
import io.github.chlwhdtn03.handy.courseCode
import io.github.chlwhdtn03.handy.displayTitle
import io.github.chlwhdtn03.handy.formatTimestamp
import io.github.chlwhdtn03.handy.getPlatform
import io.github.chlwhdtn03.handy.subtleSurface
import io.github.chlwhdtn03.handy.screen.notice.NoticeEntry
import io.github.chlwhdtn03.handy.screen.notice.noticeEntries
import io.github.chlwhdtn03.handy.screen.notice.toNoticeEntry
import io.github.chlwhdtn03.data.ScoredAssignment
import io.github.chlwhdtn03.data.AttendanceType
import io.github.chlwhdtn03.data.Subject
import io.github.chlwhdtn03.data.Term
import io.github.chlwhdtn03.data.TodoList
import io.github.chlwhdtn03.handy.toPlainText
import kotlin.math.round
import kotlin.math.roundToInt
import kotlin.time.Instant

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun DashboardScreen(
    state: DashboardUiState,
    onRefresh: () -> Unit,
    onSelectTerm: (Int) -> Unit,
    onLogout: () -> Unit,
    onToggleSubject: (Int) -> Unit,
    onOpenNotice: (NoticeEntry) -> Unit,
    onOpenNoticeList: () -> Unit,
) {
    val totalTodoCount = state.subjects.sumOf { it.todoList.size }
    val allNotices = remember(state.subjects) { state.subjects.noticeEntries() }
    val latestNotices = remember(allNotices) { allNotices.take(3) }
    val platformName = remember { getPlatform().name }
    val isMacOS = remember(platformName) { platformName.startsWith("macOS") }
    val selectedTerm = remember(state.terms, state.selectedTermId) {
        state.terms.firstOrNull { it.id == state.selectedTermId }
    }

    PageBackground {
        if (isMacOS) {
            DashboardContent(
                state = state,
                isMacOS = true,
                latestNotices = latestNotices,
                selectedTerm = selectedTerm,
                totalTodoCount = totalTodoCount,
                totalDiscussionCount = allNotices.size,
                onRefresh = onRefresh,
                onSelectTerm = onSelectTerm,
                onLogout = onLogout,
                onToggleSubject = onToggleSubject,
                onOpenNotice = onOpenNotice,
                onOpenNoticeList = onOpenNoticeList,
            )
        } else {
            PullToRefreshBox(
                isRefreshing = state.isRefreshing,
                onRefresh = onRefresh,
                state = rememberPullToRefreshState(),
                modifier = Modifier.fillMaxWidth(),
            ) {
                DashboardContent(
                    state = state,
                    isMacOS = false,
                    latestNotices = latestNotices,
                    selectedTerm = selectedTerm,
                    totalTodoCount = totalTodoCount,
                    totalDiscussionCount = allNotices.size,
                    onRefresh = onRefresh,
                    onSelectTerm = onSelectTerm,
                    onLogout = onLogout,
                    onToggleSubject = onToggleSubject,
                    onOpenNotice = onOpenNotice,
                    onOpenNoticeList = onOpenNoticeList,
                )
            }
        }
    }
}

@Composable
private fun DashboardContent(
    state: DashboardUiState,
    isMacOS: Boolean,
    latestNotices: List<NoticeEntry>,
    selectedTerm: Term?,
    totalTodoCount: Int,
    totalDiscussionCount: Int,
    onRefresh: () -> Unit,
    onSelectTerm: (Int) -> Unit,
    onLogout: () -> Unit,
    onToggleSubject: (Int) -> Unit,
    onOpenNotice: (NoticeEntry) -> Unit,
    onOpenNoticeList: () -> Unit,
) {
    LazyColumn(
        modifier = Modifier
            .safeDrawingPadding()
            .fillMaxWidth(),
        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        item {
            DashboardHeader(
                terms = state.terms,
                selectedTerm = selectedTerm,
                showRefreshAction = isMacOS,
                isTermSelectionEnabled = !state.isRefreshing,
                isLoading = state.isRefreshing,
                loadingProgress = state.loadingProgress,
                onRefresh = onRefresh,
                onSelectTerm = onSelectTerm,
                subjectCount = state.subjects.size,
                totalTodoCount = totalTodoCount,
                totalDiscussionCount = totalDiscussionCount,
                lastSyncedAt = state.lastSyncedAt,
                onLogout = onLogout,
            )
        }

        state.errorMessage?.let { message ->
            item {
                ErrorCard(message = message)
            }
        }

        item {
            LatestNoticeSection(
                notices = latestNotices,
                onOpenNotice = onOpenNotice,
                onOpenNoticeList = onOpenNoticeList,
            )
        }

        if (state.subjects.isEmpty()) {
            item {
                DashboardEmptyState()
            }
        } else if (isMacOS) {
            item {
                MacSubjectColumns(
                    subjects = state.subjects,
                    expandedSubjectIds = state.expandedSubjectIds,
                    onToggleSubject = onToggleSubject,
                    onOpenNotice = onOpenNotice,
                )
            }
        } else {
            items(state.subjects, key = { it.id }) { subject ->
                SubjectCard(
                    subject = subject,
                    isExpanded = subject.id in state.expandedSubjectIds,
                    onToggle = { onToggleSubject(subject.id) },
                    onOpenNotice = onOpenNotice,
                )
            }
        }

        item {
            DeveloperInfoFooter(info = dashboardDeveloperInfo)
        }
    }
}

@Composable
private fun DashboardHeader(
    terms: List<Term>,
    selectedTerm: Term?,
    showRefreshAction: Boolean,
    isTermSelectionEnabled: Boolean,
    isLoading: Boolean,
    loadingProgress: Float,
    onRefresh: () -> Unit,
    onSelectTerm: (Int) -> Unit,
    subjectCount: Int,
    totalTodoCount: Int,
    totalDiscussionCount: Int,
    lastSyncedAt: Instant?,
    onLogout: () -> Unit,
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top,
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(3.dp),
            ) {
                Text(
                    text = "Handy - LMS",
                    style = MaterialTheme.typography.displaySmall,
                    fontWeight = FontWeight.SemiBold,
                )
                Text(
                    text = buildString {
                        append(subjectCount)
                        append("개 과목 · ")
                        append(totalTodoCount)
                        append("개 할 일 · ")
                        append(totalDiscussionCount)
                        append("개 공지")
                    },
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                lastSyncedAt?.let {
                    Text(
                        text = "최근 동기화 ${formatTimestamp(it.toString(), includeTime = true)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }

                if (terms.isNotEmpty()) {
                    TermSelector(
                        terms = terms,
                        selectedTerm = selectedTerm,
                        enabled = isTermSelectionEnabled,
                        onSelectTerm = onSelectTerm,
                    )
                }

                if (isLoading) {
                    LoadingProgressBlock(
                        label = "동기화 중",
                        progress = loadingProgress,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (showRefreshAction) {
                    TextButton(
                        onClick = onRefresh,
                        enabled = !isLoading,
                    ) {
                        Text(if (isLoading) "새로고침 중" else "새로고침")
                    }
                }

                TextButton(onClick = onLogout) {
                    Text("로그아웃")
                }
            }
        }

        HorizontalDivider(color = MaterialTheme.colorScheme.outline)
    }
}

@Composable
private fun TermSelector(
    terms: List<Term>,
    selectedTerm: Term?,
    enabled: Boolean,
    onSelectTerm: (Int) -> Unit,
) {
    var expanded by remember(terms, selectedTerm?.id) { mutableStateOf(false) }

    Column(
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {

        Box {
            Row(
                modifier = Modifier
                    .clickable(enabled = enabled) { expanded = true }
                    .padding(vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = selectedTerm?.name ?: "학기 선택",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Medium,
                )
                Text(
                    text = "▼",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            DropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false },
            ) {
                terms.forEach { term ->
                    DropdownMenuItem(
                        text = {
                            Column(
                                verticalArrangement = Arrangement.spacedBy(2.dp),
                            ) {
                                Text(term.name ?: "학기 정보 없음")
                                term.start_at?.let { startAt ->
                                    Text(
                                        text = "시작 ${formatTimestamp(startAt.toString(), includeTime = false)}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                            }
                        },
                        onClick = {
                            expanded = false
                            term.id?.let(onSelectTerm)
                        },
                        enabled = enabled && term.id != null,
                    )
                }
            }
        }
    }
}

@Composable
private fun LatestNoticeSection(
    notices: List<NoticeEntry>,
    onOpenNotice: (NoticeEntry) -> Unit,
    onOpenNoticeList: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .subtleSurface(
                shape = CardShape,
                innerHorizontal = 18.dp,
                innerVertical = 18.dp,
            ),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "전체 과목 최신 공지",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
            )

            TextButton(onClick = onOpenNoticeList) {
                Text("전체 과목 보기")
            }
        }

        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.45f))

        if (notices.isEmpty()) {
            EmptySectionCopy("불러온 공지가 없습니다.")
            return
        }

        notices.forEach { notice ->
            NoticeHeadlineItem(
                notice = notice,
                onClick = { onOpenNotice(notice) },
            )
        }
    }
}

@Composable
private fun NoticeHeadlineItem(
    notice: NoticeEntry,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(3.dp),
        ) {
            Text(
                text = notice.subjectTitle,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = notice.discussion.title.ifBlank { "제목 없음" },
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = formatTimestamp(notice.discussion.created_at, includeTime = true),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }

        Text(
            text = "열기",
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.primary,
            fontWeight = FontWeight.SemiBold,
        )
    }

}

private data class DeveloperInfo(
    val name: String,
    val email: String,
    val organization: String,
    val website: String,
    val extraLines: List<String>,
)

private val dashboardDeveloperInfo = DeveloperInfo(
    name = "최종수",
    email = "campo.urssu@gmail.com",
    organization = "숭실대학교 컴퓨터학부/201SIG",
    website = "",
    extraLines = listOf(
        "KMP 멀티플랫폼 (Android/iOS)",
        "1.1.3"
    ),
)

@Composable
private fun DeveloperInfoFooter(info: DeveloperInfo) {
    val lines = buildList {
        add("개발자 정보")
        info.name.takeIf { it.isNotBlank() }?.let { add("이름: $it") }
        info.email.takeIf { it.isNotBlank() }?.let { add("이메일: $it") }
        info.organization.takeIf { it.isNotBlank() }?.let { add("소속: $it") }
        info.website.takeIf { it.isNotBlank() }?.let { add("웹사이트: $it") }
        addAll(info.extraLines.filter { it.isNotBlank() })
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        lines.forEachIndexed { index, line ->
            Text(
                text = line,
                style = if (index == 0) {
                    MaterialTheme.typography.labelSmall
                } else {
                    MaterialTheme.typography.bodySmall
                },
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(
                    alpha = if (index == 0) 0.9f else 0.78f,
                ),
            )
        }
    }
}

@Composable
internal fun DashboardEmptyState() {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .subtleSurface(
                shape = CardShape,
                innerHorizontal = 18.dp,
                innerVertical = 18.dp,
            ),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Text(
            text = "불러온 과목이 없습니다.",
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.SemiBold,
        )
        Text(
            text = "로그인은 유지되고 있으니 화면을 아래로 끌어 다시 시도할 수 있습니다.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        HorizontalDivider(
            modifier = Modifier.padding(top = 8.dp),
            color = MaterialTheme.colorScheme.outline,
        )
    }
}

@Composable
private fun SubjectCard(
    subject: Subject,
    isExpanded: Boolean,
    onToggle: () -> Unit,
    onOpenNotice: (NoticeEntry) -> Unit,
) {
    val attendanceTable = remember(subject.attendances) { subject.attendanceTable() }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .subtleSurface(
                shape = CardShape,
                innerHorizontal = 18.dp,
                innerVertical = 18.dp,
            )
            .animateContentSize(),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top,
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(3.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    subject.courseCode()?.let { code ->
                        LabelPill(
                            label = code,
                            background = MaterialTheme.colorScheme.surfaceVariant,
                            contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }

                    Text(
                        text = subject.displayTitle(),
                        modifier = Modifier.weight(1f),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }

                Text(
                    text = "${subject.professor} · ${subject.termName}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            TextButton(onClick = onToggle) {
                Text(if (isExpanded) "접기" else "펼치기")
            }
        }

        Text(
            text = "할 일 ${subject.todoList.size}개 · 공지 ${subject.discussions.size}개",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        AttendanceSummaryTable(table = attendanceTable)
        if (subject.scoredAssignments.isNotEmpty()) {
            ScoredAssignmentsSection(assignments = subject.scoredAssignments)
        }

        if (isExpanded) {
            HorizontalDivider(color = MaterialTheme.colorScheme.outline)
            TodoSection(subject = subject)
            DiscussionSection(
                subject = subject,
                onOpenNotice = onOpenNotice,
            )
        }
    }
}

@Composable
private fun MacSubjectColumns(
    subjects: List<Subject>,
    expandedSubjectIds: Set<Int>,
    onToggleSubject: (Int) -> Unit,
    onOpenNotice: (NoticeEntry) -> Unit,
) {
    val (leftColumnSubjects, rightColumnSubjects) = remember(subjects) {
        subjects.withIndex().partition { indexedValue ->
            indexedValue.index % 2 == 0
        }.let { (left, right) ->
            left.map { it.value } to right.map { it.value }
        }
    }

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.Top,
    ) {
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            leftColumnSubjects.forEach { subject ->
                SubjectCard(
                    subject = subject,
                    isExpanded = subject.id in expandedSubjectIds,
                    onToggle = { onToggleSubject(subject.id) },
                    onOpenNotice = onOpenNotice,
                )
            }
        }

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            rightColumnSubjects.forEach { subject ->
                SubjectCard(
                    subject = subject,
                    isExpanded = subject.id in expandedSubjectIds,
                    onToggle = { onToggleSubject(subject.id) },
                    onOpenNotice = onOpenNotice,
                )
            }
        }
    }
}

@Composable
private fun AttendanceSummaryTable(table: AttendanceTable) {
    Column(
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Text(
            text = "출석 요약",
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.SemiBold,
        )

        if (table.weeks.isEmpty()) {
            EmptySectionCopy("출석 데이터가 없습니다.")
            return
        }

        val textMeasurer = rememberTextMeasurer()
        val density = LocalDensity.current
        val headerTextStyle = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold)
        val bodyTextStyle = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold)
        val headerLabels = remember(table) {
            buildList {
                add("차시")
                addAll(table.weeks.map { "${it}주" })
                addAll(table.rows.map { "${it.sessionIndex}차" })
            }
        }
        val bodyLabels = remember {
            listOf(
                AttendanceType.ATTENDANCE.fullLabel(),
                AttendanceType.LATE.fullLabel(),
                AttendanceType.ABSENT.fullLabel(),
                AttendanceType.NONE.fullLabel(),
                "-",
            )
        }
        val minHeaderWidthPx = remember(headerLabels, density, textMeasurer, headerTextStyle) {
            with(density) {
                val horizontalPaddingPx = 32.dp.roundToPx()
                headerLabels.maxOf { label ->
                    textMeasurer.measure(
                        text = label,
                        style = headerTextStyle,
                    ).size.width + horizontalPaddingPx
                }
            }
        }
        val minCellWidthPx = remember(bodyLabels, density, textMeasurer, bodyTextStyle) {
            with(density) {
                val horizontalPaddingPx = 32.dp.roundToPx()
                bodyLabels.maxOf { label ->
                    textMeasurer.measure(
                        text = label,
                        style = bodyTextStyle,
                    ).size.width + horizontalPaddingPx
                }
            }
        }

        BoxWithConstraints(
            modifier = Modifier.fillMaxWidth(),
        ) {
            val weekCount = table.weeks.size
            val availableWidthPx = with(density) { maxWidth.roundToPx() }
            val requiresScroll = weekCount > 0 &&
                (minHeaderWidthPx + (minCellWidthPx * weekCount)) > availableWidthPx
            val cellWidthPx = if (requiresScroll) {
                minCellWidthPx
            } else {
                ((availableWidthPx - minHeaderWidthPx) / weekCount).coerceAtLeast(minCellWidthPx)
            }
            val headerWidthPx = if (requiresScroll) {
                minHeaderWidthPx
            } else {
                availableWidthPx - (cellWidthPx * weekCount)
            }
            val headerWidth = with(density) { headerWidthPx.toDp() }
            val cellWidth = with(density) { cellWidthPx.toDp() }
            val tableWidth = with(density) {
                if (requiresScroll) {
                    (headerWidthPx + (cellWidthPx * weekCount)).toDp()
                } else {
                    availableWidthPx.toDp()
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .width(tableWidth)
                    .then(
                        if (requiresScroll) {
                            Modifier.horizontalScroll(rememberScrollState())
                        } else {
                            Modifier
                        },
                    ),
            ) {
                Column(
                    modifier = if (requiresScroll) {
                        Modifier.width(tableWidth)
                    } else {
                        Modifier.fillMaxWidth()
                    },
                ) {
                    AttendanceHeaderRow(
                        weeks = table.weeks,
                        headerWidth = headerWidth,
                        cellWidth = cellWidth,
                        useFlexibleCells = !requiresScroll,
                    )
                    table.rows.forEach { row ->
                        AttendanceDataRow(
                            row = row,
                            headerWidth = headerWidth,
                            cellWidth = cellWidth,
                            useFlexibleCells = !requiresScroll,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ScoredAssignmentsSection(assignments: List<ScoredAssignment>) {
    Column(
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Text(
            text = "점수 현황",
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.SemiBold,
        )

        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            assignments.forEach { assignment ->
                ScoredAssignmentCard(assignment = assignment)
            }
        }
    }
}

@Composable
private fun ScoredAssignmentCard(assignment: ScoredAssignment) {
    val ratio = remember(assignment.score, assignment.maxScore) {
        assignment.scoreRatio()
    }
    val accentColor = scoreGaugeColor(ratio)

    Column(
        modifier = Modifier
            .width(155.dp)
            .padding(vertical = 4.dp)
            .clip(ItemShape)
            .background(MaterialTheme.colorScheme.surface)
            .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.55f), ItemShape)
            .padding(horizontal = 12.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(7.dp),
    ) {
        Text(
            text = assignment.name.ifBlank { "점수 항목" },
            style = MaterialTheme.typography.bodySmall,
            fontWeight = FontWeight.SemiBold,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )

        Column(
            verticalArrangement = Arrangement.spacedBy(0.dp),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(),
                contentAlignment = Alignment.Center,
            ) {
                ScoreGauge(
                    ratio = ratio.toFloat(),
                    accentColor = accentColor,
                )

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    Text(
                        text = assignment.score.scoreText(),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = accentColor,
                    )
                    Text(
                        text = "/ ${assignment.maxScore.scoreText()}점",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            Text(
                text = assignment.groupName,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun ScoreGauge(
    ratio: Float,
    accentColor: Color,
) {
    val trackColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.7f)

    Canvas(
        modifier = Modifier
            .fillMaxWidth()
            .height(90.dp),
    ) {
        val strokeWidth = 10.dp.toPx()
        val diameter = minOf(size.width * 0.58f, size.height * 1.15f)
        val arcSize = Size(diameter, diameter)
        val topLeft = Offset(
            x = (size.width - diameter) / 2f,
            y = size.height - diameter - 3.dp.toPx(),
        )

        drawArc(
            color = trackColor,
            startAngle = 150f,
            sweepAngle = 240f,
            useCenter = false,
            topLeft = topLeft,
            size = arcSize,
            style = Stroke(width = strokeWidth, cap = StrokeCap.Round),
        )

        drawArc(
            color = accentColor,
            startAngle = 150f,
            sweepAngle = 240f * ratio.coerceIn(0f, 1f),
            useCenter = false,
            topLeft = topLeft,
            size = arcSize,
            style = Stroke(width = strokeWidth, cap = StrokeCap.Round),
        )
    }
}

@Composable
private fun AttendanceHeaderRow(
    weeks: List<Int>,
    headerWidth: Dp,
    cellWidth: Dp,
    useFlexibleCells: Boolean,
) {
    val primaryHeaderBackground = MaterialTheme.colorScheme.primary
    val primaryHeaderContent = MaterialTheme.colorScheme.onPrimary
    val weekHeaderBackground = attendanceWeekHeaderBackground()
    val weekHeaderContent = attendanceWeekHeaderContentColor()

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(IntrinsicSize.Min),
    ) {
        AttendanceTableCell(
            text = "차시",
            modifier = Modifier.width(headerWidth),
            background = primaryHeaderBackground,
            contentColor = primaryHeaderContent,
            isHeader = true,
        )
        weeks.forEach { week ->
            AttendanceTableCell(
                text = "${week}주",
                modifier = if (useFlexibleCells) {
                    Modifier.weight(1f)
                } else {
                    Modifier.width(cellWidth)
                },
                background = weekHeaderBackground,
                contentColor = weekHeaderContent,
                isHeader = true,
            )
        }
    }
}

@Composable
private fun AttendanceDataRow(
    row: AttendanceTableRow,
    headerWidth: Dp,
    cellWidth: Dp,
    useFlexibleCells: Boolean,
) {
    val sessionHeaderBackground = attendanceSessionHeaderBackground()
    val sessionHeaderContent = attendanceSessionHeaderContentColor()

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(IntrinsicSize.Min),
    ) {
        AttendanceTableCell(
            text = "${row.sessionIndex}차",
            modifier = Modifier.width(headerWidth),
            background = sessionHeaderBackground,
            contentColor = sessionHeaderContent,
            isHeader = true,
        )
        row.statuses.forEach { status ->
            AttendanceTableCell(
                text = status?.fullLabel() ?: "-",
                modifier = if (useFlexibleCells) {
                    Modifier.weight(1f)
                } else {
                    Modifier.width(cellWidth)
                },
                background = status?.attendanceBackground() ?: MaterialTheme.colorScheme.surface,
                contentColor = status?.attendanceColor() ?: MaterialTheme.colorScheme.onSurfaceVariant,
                isHeader = false,
            )
        }
    }
}

@Composable
private fun AttendanceTableCell(
    text: String,
    modifier: Modifier,
    background: Color,
    contentColor: Color,
    isHeader: Boolean,
) {
    Column(
        modifier = modifier
            .fillMaxHeight()
            .border(0.5.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.3f))
            .background(background)
            .padding(horizontal = 12.dp, vertical = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Text(
            text = text,
            style = if (isHeader) {
                MaterialTheme.typography.labelLarge
            } else {
                MaterialTheme.typography.bodySmall
            },
            color = contentColor,
            fontWeight = FontWeight.SemiBold,
            textAlign = TextAlign.Center,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun TodoSection(subject: Subject) {
    SectionBlock(title = "할 일") {
        if (subject.todoList.isEmpty()) {
            EmptySectionCopy("남은 일정이 없습니다.")
            return@SectionBlock
        }

        subject.todoList
            .sortedBy { it.due_date }
            .forEach { todo ->
                TodoItem(todo = todo)
            }
    }
}

@Composable
private fun TodoItem(todo: TodoList) {
    val dueLabel = remember(todo.due_date) {
        todo.due_date.takeIf { it.isNotBlank() }?.let {
            formatTimestamp(it, includeTime = true)
        } ?: "마감일 미정"
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
            .clip(ItemShape)
            .background(MaterialTheme.colorScheme.surface)
            .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.55f), ItemShape)
            .padding(horizontal = 14.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Text(
            text = todo.title,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.SemiBold,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )

        Text(
            text = dueLabel,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun DiscussionSection(
    subject: Subject,
    onOpenNotice: (NoticeEntry) -> Unit,
) {
    SectionBlock(title = "공지") {
        if (subject.discussions.isEmpty()) {
            EmptySectionCopy("등록된 공지가 없습니다.")
            return@SectionBlock
        }

        subject.discussions
            .sortedByDescending { it.created_at }
            .forEach { discussion ->
                DiscussionItem(
                    discussion = discussion,
                    onClick = { onOpenNotice(subject.toNoticeEntry(discussion)) },
                )
            }
    }
}

@Composable
private fun DiscussionItem(
    discussion: Discussion,
    onClick: () -> Unit,
) {
    val bodyText = remember(discussion.message) { discussion.message.toPlainText() }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
            .clip(ItemShape)
            .clickable(onClick = onClick)
            .background(MaterialTheme.colorScheme.surface)
            .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.55f), ItemShape)
            .padding(horizontal = 14.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Text(
            text = discussion.title.ifBlank { "제목 없음" },
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.SemiBold,
        )

        Text(
            text = bodyText.ifBlank { "본문이 없습니다." },
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 3,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun SectionBlock(
    title: String,
    content: @Composable () -> Unit,
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.SemiBold,
        )
        content()
    }
}

private data class AttendanceTable(
    val weeks: List<Int>,
    val rows: List<AttendanceTableRow>,
)

private data class AttendanceTableRow(
    val sessionIndex: Int,
    val statuses: List<AttendanceType?>,
)

private fun Subject.attendanceTable(): AttendanceTable {
    if (attendances.isEmpty()) {
        return AttendanceTable(
            weeks = emptyList(),
            rows = emptyList(),
        )
    }

    val weeks = attendances.indices.map { it + 1 }
    val maxSessionCount = attendances.maxOfOrNull { it.size } ?: 0
    val rows = (0 until maxSessionCount).map { sessionIndex ->
        AttendanceTableRow(
            sessionIndex = sessionIndex + 1,
            statuses = attendances.map { entries -> entries.getOrNull(sessionIndex) },
        )
    }

    return AttendanceTable(
        weeks = weeks,
        rows = rows,
    )
}

@Composable
private fun attendanceWeekHeaderBackground(): Color {
    return if (isSystemInDarkTheme()) {
        Color(0xFF165447)
    } else {
        Color(0xFF146C5A)
    }
}

@Composable
private fun attendanceWeekHeaderContentColor(): Color {
    return if (isSystemInDarkTheme()) {
        Color(0xFFE8FFF8)
    } else {
        Color.White
    }
}

@Composable
private fun attendanceSessionHeaderBackground(): Color {
    return if (isSystemInDarkTheme()) {
        Color(0xFF15352E)
    } else {
        Color(0xFFE2F2EC)
    }
}

@Composable
private fun attendanceSessionHeaderContentColor(): Color {
    return if (isSystemInDarkTheme()) {
        Color(0xFFA8E5D2)
    } else {
        Color(0xFF0B5F4A)
    }
}

@Composable
private fun AttendanceType.attendanceColor(): Color {
    val darkTheme = isSystemInDarkTheme()

    return when (this) {
        AttendanceType.ATTENDANCE -> if (darkTheme) Color(0xFF6FE0B5) else Color(0xFF0C8F62)
        AttendanceType.LATE -> if (darkTheme) Color(0xFFFFC867) else Color(0xFF9A680D)
        AttendanceType.ABSENT -> if (darkTheme) Color(0xFFFF9DA8) else Color(0xFFB23A48)
        AttendanceType.NONE -> if (darkTheme) Color(0xFF9CAABA) else Color(0xFF64748B)
    }
}

@Composable
private fun AttendanceType.attendanceBackground(): Color {
    val darkTheme = isSystemInDarkTheme()

    return when (this) {
        AttendanceType.ATTENDANCE -> if (darkTheme) Color(0xFF15382F) else Color(0xFFDFF4EA)
        AttendanceType.LATE -> if (darkTheme) Color(0xFF3C2D12) else Color(0xFFF6E7C8)
        AttendanceType.ABSENT -> if (darkTheme) Color(0xFF43212A) else Color(0xFFF5D8DE)
        AttendanceType.NONE -> if (darkTheme) Color(0xFF222A33) else Color(0xFFE7ECF3)
    }
}

private fun AttendanceType.fullLabel(): String {
    return when (this) {
        AttendanceType.ATTENDANCE -> "출석"
        AttendanceType.LATE -> "지각"
        AttendanceType.ABSENT -> "결석"
        AttendanceType.NONE -> ""
    }
}

private fun ScoredAssignment.scoreRatio(): Double {
    if (maxScore <= 0.0) return 0.0
    return (score / maxScore).coerceIn(0.0, 1.0)
}

@Composable
private fun scoreGaugeColor(ratio: Double): Color {
    val darkTheme = isSystemInDarkTheme()

    return when {
        ratio >= 0.7 -> if (darkTheme) Color(0xFF64D8B0) else Color(0xFF0F7D67)
        ratio >= 0.4 -> if (darkTheme) Color(0xFFFFC768) else Color(0xFFB07A10)
        else -> if (darkTheme) Color(0xFFFF98A4) else Color(0xFFB14B57)
    }
}

private fun Double.scoreText(): String {
    val rounded = round(this * 10) / 10
    return if (rounded % 1.0 == 0.0) {
        rounded.toInt().toString()
    } else {
        rounded.toString()
    }
}

private fun Double.format(scale: Int): String {
    val multiplier = 10.0.pow(scale)
    val rounded = round(this * multiplier) / multiplier
    val integerPart = rounded.toLong()
    val fraction = ((rounded - integerPart) * multiplier).toLong().toString().padStart(scale, '0')
    return "$integerPart.$fraction"
}

private fun Double.pow(scale: Int): Double {
    var result = 1.0
    repeat(scale) {
        result *= this
    }
    return result
}
