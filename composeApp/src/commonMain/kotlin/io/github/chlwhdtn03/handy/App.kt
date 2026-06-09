package io.github.chlwhdtn03.handy

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.tooling.preview.Preview
import io.github.chlwhdtn03.data.Attachment
import io.github.chlwhdtn03.data.Discussion
import io.github.chlwhdtn03.data.AttendanceType
import io.github.chlwhdtn03.data.ScoredAssignment
import io.github.chlwhdtn03.data.Subject
import io.github.chlwhdtn03.data.TodoList
import io.github.chlwhdtn03.handy.screen.dashboard.DashboardScreen
import io.github.chlwhdtn03.handy.screen.legal.LegalInfoScreen
import io.github.chlwhdtn03.handy.screen.login.LoginScreen
import io.github.chlwhdtn03.handy.screen.login.SplashScreen
import io.github.chlwhdtn03.handy.screen.notice.NoticeDetailScreen
import io.github.chlwhdtn03.handy.screen.notice.NoticeListScreen
import io.github.chlwhdtn03.handy.screen.notice.noticeEntries

@Composable
@Preview
fun App() {
    HandyTheme {
        val isPreview = LocalInspectionMode.current
        val previewSubjects = remember { previewSubjects() }
        val appState = rememberHandyAppState(
            previewMode = isPreview,
            initialSubjects = if (isPreview) previewSubjects else emptyList(),
        )
        val backAction = remember(
            appState.screen,
            appState.noticeDetailState,
        ) {
            when (appState.screen) {
                HandyScreen.LegalInfo -> appState::closeLegalInfo
                HandyScreen.NoticeList -> appState::closeNoticeList
                HandyScreen.NoticeDetail -> {
                    if (appState.noticeDetailState != null) appState::closeNoticeDetail else null
                }

                else -> null
            }
        }

        SystemBackHandler(
            enabled = backAction != null,
            onBack = { backAction?.invoke() },
        )

        when (appState.screen) {
            HandyScreen.Splash -> SplashScreen(
                hasSavedCredentials = appState.hasSavedCredentials,
                loadingProgress = appState.loginState.loadingProgress,
            )
            HandyScreen.Login -> LoginScreen(
                state = appState.loginState,
                hasSavedCredentials = appState.hasSavedCredentials,
                onStudentIdChange = appState::updateStudentId,
                onPasswordChange = appState::updatePassword,
                onLogin = appState::submitLogin,
                onLegalConsentChange = appState::updateLegalConsent,
                onClearInputs = appState::clearLoginInputs,
                onClearSavedCredentials = appState::clearSavedCredentials,
                onOpenLegalInfo = appState::openLegalInfo,
            )

            HandyScreen.LegalInfo -> LegalInfoScreen(
                onBack = appState::closeLegalInfo,
            )

            HandyScreen.Dashboard -> DashboardScreen(
                state = appState.dashboardState,
                onRefresh = appState::refreshSubjects,
                onSelectTerm = appState::selectTerm,
                onLogout = appState::logout,
                onToggleSubject = appState::toggleSubject,
                onOpenNotice = appState::openNotice,
                onOpenNoticeList = appState::openNoticeList,
            )

            HandyScreen.NoticeList -> NoticeListScreen(
                notices = appState.dashboardState.subjects.noticeEntries(),
                onBack = appState::closeNoticeList,
                onOpenNotice = appState::openNotice,
            )

            HandyScreen.NoticeDetail -> appState.noticeDetailState?.let { detailState ->
                NoticeDetailScreen(
                    state = detailState,
                    onBack = appState::closeNoticeDetail,
                )
            }
        }
    }
}

private fun previewSubjects(): List<Subject> {
    return listOf(
        Subject(
            id = 45446,
            termId = 46,
            termName = "2026학년도 1학기",
            name = "리눅스시스템프로그래밍 (2150652502)",
            professor = "홍지만",
            totalStudents = 48,
            todoList = listOf(
                TodoList(
                    section_id = 1,
                    unit_id = 2,
                    component_id = 718158,
                    generated_from_lecture_content = false,
                    component_type = "assignment",
                    assignment_id = 718158,
                    title = "실습과제 1",
                    due_date = "2026-03-24T14:59:59Z",
                ),
                TodoList(
                    section_id = 2,
                    unit_id = 4,
                    component_id = 881245,
                    generated_from_lecture_content = true,
                    component_type = "commons",
                    assignment_id = null,
                    title = "4주차 강의 영상",
                    due_date = "2026-03-26T14:59:59Z",
                ),
            ),
            attendances = listOf(
                listOf(AttendanceType.ATTENDANCE, AttendanceType.ATTENDANCE),
                listOf(AttendanceType.ATTENDANCE, AttendanceType.LATE),
                listOf(AttendanceType.ATTENDANCE, AttendanceType.NONE),
            ),
            discussions = listOf(
                Discussion(
                    id = 205809,
                    title = "강의계획서 확인 후 구글클래스룸 가입",
                    message = "<p>과제 명세와 공지는 구글클래스룸을 통해서도 제공됩니다.<br>첫 주 안에 반드시 가입해 주세요.</p>",
                    url = "https://canvas.ssu.ac.kr/courses/45446/discussion_topics/205809",
                    published = true,
                    read_state = "unread",
                    created_at = "2026-03-20T07:30:00Z",
                    discussion_type = "announcement",
                    attachments = listOf(
                        Attachment(
                            id = 4228188,
                            uuid = "mcU1P4jDlM2OuqVN2Oep5UT7tcB5bEohgc58yW89",
                            folder_id = "763291",
                            display_name = "2026_LSP_syllabus_V0.991.pdf",
                            file_name = "2026_LSP_syllabus_V0.991.pdf",
                            content_type = "application/pdf",
                            url = "https://canvas.ssu.ac.kr/files/4228188/download",
                            size = 274360,
                            thumbnail_url = null,
                            created_at = "2026-03-04T15:26:13Z",
                            updated_at = "2026-03-04T15:26:13Z",
                            modified_at = "2026-03-04T15:26:13Z",
                            mime_class = "pdf",
                        ),
                    ),
                    user_name = "홍지만",
                ),
            ),
            scoredAssignments = listOf(
                ScoredAssignment(
                    groupName = "과제",
                    name = "실습과제 1",
                    score = 93.0,
                    maxScore = 100.0,
                ),
                ScoredAssignment(
                    groupName = "퀴즈",
                    name = "3주차 온라인 퀴즈",
                    score = 17.0,
                    maxScore = 20.0,
                ),
            ),
        ),
        Subject(
            id = 46012,
            termId = 46,
            termName = "2026학년도 1학기",
            name = "모바일시스템설계 (2150441201)",
            professor = "김유진",
            totalStudents = 34,
            todoList = listOf(
                TodoList(
                    section_id = 1,
                    unit_id = 1,
                    component_id = 910001,
                    generated_from_lecture_content = false,
                    component_type = "assignment",
                    assignment_id = 910001,
                    title = "기획안 제출",
                    due_date = "2026-03-28T14:59:59Z",
                ),
            ),
            attendances = listOf(
                listOf(AttendanceType.ATTENDANCE),
                listOf(AttendanceType.ABSENT),
            ),
            discussions = listOf(
                Discussion(
                    id = 310114,
                    title = "2주차 팀 편성 안내",
                    message = "<p>팀 구성은 LMS 설문 결과를 기준으로 진행했습니다.</p>",
                    url = "https://canvas.ssu.ac.kr/courses/46012/discussion_topics/310114",
                    published = true,
                    read_state = "read",
                    created_at = "2026-03-18T02:15:00Z",
                    discussion_type = "announcement",
                    attachments = emptyList(),
                    user_name = "김유진",
                ),
            ),
            scoredAssignments = listOf(
                ScoredAssignment(
                    groupName = "발표",
                    name = "기획안 발표",
                    score = 18.0,
                    maxScore = 20.0,
                ),
            ),
        ),
    )
}
