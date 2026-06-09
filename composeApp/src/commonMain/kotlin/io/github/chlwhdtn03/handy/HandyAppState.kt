@file:OptIn(kotlin.time.ExperimentalTime::class)

package io.github.chlwhdtn03.handy

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import io.github.chlwhdtn03.data.Discussion
import io.github.chlwhdtn03.data.Subject
import io.github.chlwhdtn03.data.Term
import io.github.chlwhdtn03.getSubjects
import io.github.chlwhdtn03.getTerms
import io.github.chlwhdtn03.isLoggined
import io.github.chlwhdtn03.loginLMS
import io.github.chlwhdtn03.handy.screen.dashboard.deserializeDashboardCache
import io.github.chlwhdtn03.handy.screen.dashboard.serializeForCache
import io.github.chlwhdtn03.handy.screen.notice.NoticeEntry
import io.github.chlwhdtn03.handy.screen.notice.toNoticeDetailUiState
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import kotlin.time.Clock
import kotlin.time.Duration.Companion.days
import kotlin.time.Instant

internal enum class HandyScreen {
    Splash,
    Login,
    LegalInfo,
    Dashboard,
    NoticeList,
    NoticeDetail,
}

internal data class LoginUiState(
    val studentId: String = "",
    val password: String = "",
    val hasAcceptedLegalInfo: Boolean = false,
    val showLegalConsentHighlight: Boolean = false,
    val isLoading: Boolean = false,
    val loadingProgress: Float = 0f,
    val errorMessage: String? = null,
)

internal data class DashboardUiState(
    val subjects: List<Subject> = emptyList(),
    val terms: List<Term> = emptyList(),
    val selectedTermId: Int? = null,
    val expandedSubjectIds: Set<Int> = emptySet(),
    val isRefreshing: Boolean = false,
    val loadingProgress: Float = 0f,
    val errorMessage: String? = null,
    val lastSyncedAt: Instant? = null,
)

internal data class NoticeDetailUiState(
    val subjectTitle: String,
    val courseCode: String?,
    val professor: String,
    val termName: String,
    val discussion: Discussion,
)

private enum class AuthenticationSource {
    AutoLogin,
    ManualLogin,
    Refresh,
}

@Stable
internal class HandyAppState(
    private val scope: CoroutineScope,
    private val credentialStore: CredentialStore,
    private val previewMode: Boolean,
    initialSubjects: List<Subject>,
) {
    var screen by mutableStateOf(if (previewMode) HandyScreen.Dashboard else HandyScreen.Splash)
        private set

    var hasSavedCredentials by mutableStateOf(previewMode)
        private set

    var loginState by mutableStateOf(
        LoginUiState(
            studentId = if (previewMode) "20260000" else "",
            password = if (previewMode) "preview-password" else "",
        ),
    )
        private set

    var dashboardState by mutableStateOf(
        DashboardUiState(
            subjects = initialSubjects,
            terms = initialSubjects.previewTerms(),
            selectedTermId = initialSubjects.firstOrNull()?.termId,
            expandedSubjectIds = emptySet(),
            lastSyncedAt = initialSubjects.takeIf { it.isNotEmpty() }?.let { Clock.System.now() },
        ),
    )
        private set

    var noticeDetailState by mutableStateOf<NoticeDetailUiState?>(null)
        private set

    private var noticeDetailReturnScreen by mutableStateOf(HandyScreen.Dashboard)
    private var legalInfoReturnScreen by mutableStateOf(HandyScreen.Login)

    private var hasStarted = false

    fun start() {
        if (hasStarted) return
        hasStarted = true

        if (previewMode) {
            screen = HandyScreen.Dashboard
            return
        }

        scope.launch {
            val storedCredentials = credentialStore.load()
            if (storedCredentials == null) {
                credentialStore.clearDashboardCache()
                screen = HandyScreen.Login
                return@launch
            }

            hasSavedCredentials = true
            loginState = loginState.copy(
                studentId = storedCredentials.studentId,
                password = storedCredentials.password,
                hasAcceptedLegalInfo = storedCredentials.hasAcceptedLegalInfo,
                showLegalConsentHighlight = !storedCredentials.hasAcceptedLegalInfo,
                loadingProgress = 0f,
                errorMessage = null,
                isLoading = false,
            )
            if (!storedCredentials.hasAcceptedLegalInfo) {
                screen = HandyScreen.Login
                return@launch
            }

            val cachedDashboard = loadCachedDashboard()
            if (cachedDashboard != null) {
                dashboardState = cachedDashboard
                noticeDetailState = null
                noticeDetailReturnScreen = HandyScreen.Dashboard
                screen = HandyScreen.Dashboard
                return@launch
            }

            screen = HandyScreen.Splash
            authenticate(
                credentials = storedCredentials,
                source = AuthenticationSource.AutoLogin,
                persistOnSuccess = false,
            )
        }
    }

    fun updateStudentId(value: String) {
        loginState = loginState.copy(
            studentId = value,
            errorMessage = null,
        )
    }

    fun updatePassword(value: String) {
        loginState = loginState.copy(
            password = value,
            errorMessage = null,
        )
    }

    fun updateLegalConsent(accepted: Boolean) {
        loginState = loginState.copy(
            hasAcceptedLegalInfo = accepted,
            showLegalConsentHighlight = false,
        )
    }

    fun submitLogin() {
        if (!loginState.hasAcceptedLegalInfo) {
            loginState = loginState.copy(showLegalConsentHighlight = true)
            screen = HandyScreen.Login
            return
        }

        val credentials = StoredCredentials(
            studentId = loginState.studentId.trim(),
            password = loginState.password,
            hasAcceptedLegalInfo = loginState.hasAcceptedLegalInfo,
        )

        if (credentials.studentId.isBlank() || credentials.password.isBlank()) {
            loginState = loginState.copy(
                studentId = credentials.studentId,
                errorMessage = "아이디와 비밀번호를 모두 입력해 주세요.",
            )
            screen = HandyScreen.Login
            return
        }

        authenticate(
            credentials = credentials,
            source = AuthenticationSource.ManualLogin,
            persistOnSuccess = true,
        )
    }

    fun refreshSubjects() {
        val credentials = currentCredentials()
        if (credentials == null) {
            loginState = loginState.copy(errorMessage = "저장된 로그인 정보가 없습니다. 다시 로그인해 주세요.")
            screen = HandyScreen.Login
            return
        }

        authenticate(
            credentials = credentials,
            source = AuthenticationSource.Refresh,
            persistOnSuccess = false,
        )
    }

    fun toggleSubject(subjectId: Int) {
        val updatedIds = if (subjectId in dashboardState.expandedSubjectIds) {
            dashboardState.expandedSubjectIds - subjectId
        } else {
            dashboardState.expandedSubjectIds + subjectId
        }

        dashboardState = dashboardState.copy(expandedSubjectIds = updatedIds)
    }

    fun selectTerm(termId: Int) {
        if (dashboardState.isRefreshing || dashboardState.selectedTermId == termId) return

        val selectedTerm = dashboardState.terms.firstOrNull { it.id == termId } ?: return
        val previousTermId = dashboardState.selectedTermId
        val credentials = currentCredentials()
        if (credentials == null) {
            loginState = loginState.copy(errorMessage = "저장된 로그인 정보가 없습니다. 다시 로그인해 주세요.")
            screen = HandyScreen.Login
            return
        }

        scope.launch {
            dashboardState = dashboardState.copy(
                isRefreshing = true,
                loadingProgress = 0f,
                errorMessage = null,
                selectedTermId = termId,
            )

            try {
                ensureAuthenticatedSession(credentials)
                val loadedSubjects = getSubjects(selectedTerm) { progress ->
                    dashboardState = dashboardState.copy(
                        loadingProgress = progress.toUiLoadingProgress(),
                    )
                }
                val nextDashboardState = dashboardState.copy(
                    subjects = loadedSubjects,
                    expandedSubjectIds = nextExpandedIds(loadedSubjects),
                    selectedTermId = termId,
                    isRefreshing = false,
                    loadingProgress = 0f,
                    errorMessage = null,
                    lastSyncedAt = Clock.System.now(),
                )
                dashboardState = nextDashboardState
                persistDashboardState(nextDashboardState)
            } catch (throwable: Throwable) {
                dashboardState = dashboardState.copy(
                    selectedTermId = previousTermId,
                    isRefreshing = false,
                    loadingProgress = 0f,
                    errorMessage = throwable.message ?: "과목 정보를 불러오지 못했습니다.",
                )
            }
        }
    }

    private suspend fun ensureAuthenticatedSession(credentials: StoredCredentials) {
        if (isLoggined) return

        val loginSucceeded = loginLMS(credentials.studentId, credentials.password)
        if (!loginSucceeded) {
            throw IllegalStateException("LMS 로그인에 실패했습니다.")
        }
    }

    fun openNotice(notice: NoticeEntry) {
        noticeDetailReturnScreen = screen
        noticeDetailState = notice.toNoticeDetailUiState()
        screen = HandyScreen.NoticeDetail
    }

    fun openNoticeList() {
        screen = HandyScreen.NoticeList
    }

    fun openLegalInfo() {
        legalInfoReturnScreen = screen
        screen = HandyScreen.LegalInfo
    }

    fun closeLegalInfo() {
        screen = legalInfoReturnScreen
    }

    fun closeNoticeList() {
        screen = HandyScreen.Dashboard
    }

    fun closeNoticeDetail() {
        noticeDetailState = null
        screen = noticeDetailReturnScreen
    }

    fun clearLoginInputs() {
        loginState = LoginUiState()
    }

    fun clearSavedCredentials() {
        scope.launch {
            credentialStore.clear()
            credentialStore.clearDashboardCache()
            hasSavedCredentials = false
            loginState = LoginUiState()
            noticeDetailState = null
            noticeDetailReturnScreen = HandyScreen.Dashboard
            legalInfoReturnScreen = HandyScreen.Login
            screen = HandyScreen.Login
        }
    }

    fun logout() {
        scope.launch {
            credentialStore.clear()
            credentialStore.clearDashboardCache()
            hasSavedCredentials = false
            loginState = LoginUiState()
            dashboardState = DashboardUiState()
            noticeDetailState = null
            noticeDetailReturnScreen = HandyScreen.Dashboard
            legalInfoReturnScreen = HandyScreen.Login
            screen = HandyScreen.Login
        }
    }

    private fun currentCredentials(): StoredCredentials? {
        val currentId = loginState.studentId.trim()
        val currentPassword = loginState.password
        if (currentId.isNotBlank() && currentPassword.isNotBlank()) {
            return StoredCredentials(
                studentId = currentId,
                password = currentPassword,
                hasAcceptedLegalInfo = loginState.hasAcceptedLegalInfo,
            )
        }
        return null
    }

    private fun authenticate(
        credentials: StoredCredentials,
        source: AuthenticationSource,
        persistOnSuccess: Boolean,
    ) {
        scope.launch {
            when (source) {
                AuthenticationSource.AutoLogin -> {
                    screen = HandyScreen.Splash
                    loginState = loginState.copy(
                        studentId = credentials.studentId,
                        password = credentials.password,
                        hasAcceptedLegalInfo = credentials.hasAcceptedLegalInfo,
                        isLoading = true,
                        loadingProgress = 0f,
                        errorMessage = null,
                    )
                }

                AuthenticationSource.ManualLogin -> {
                    screen = HandyScreen.Login
                    loginState = loginState.copy(
                        studentId = credentials.studentId,
                        password = credentials.password,
                        hasAcceptedLegalInfo = credentials.hasAcceptedLegalInfo,
                        isLoading = true,
                        loadingProgress = 0f,
                        errorMessage = null,
                    )
                }

                AuthenticationSource.Refresh -> {
                    dashboardState = dashboardState.copy(
                        isRefreshing = true,
                        loadingProgress = 0f,
                        errorMessage = null,
                    )
                }
            }

            try {
                val loginSucceeded = loginLMS(credentials.studentId, credentials.password)
                if (!loginSucceeded) {
                    throw IllegalStateException("LMS 로그인에 실패했습니다.")
                }

                val loadedDashboard = loadDashboard(
                    preferredTermId = if (source == AuthenticationSource.Refresh) {
                        dashboardState.selectedTermId
                    } else {
                        null
                    },
                    onSubjectsLoadingProgress = { progress ->
                        when (source) {
                            AuthenticationSource.AutoLogin,
                            AuthenticationSource.ManualLogin,
                            -> {
                                loginState = loginState.copy(
                                    loadingProgress = progress.toUiLoadingProgress(),
                                )
                            }

                            AuthenticationSource.Refresh -> {
                                dashboardState = dashboardState.copy(
                                    loadingProgress = progress.toUiLoadingProgress(),
                                )
                            }
                        }
                    },
                )
                if (persistOnSuccess) {
                    credentialStore.save(credentials)
                    hasSavedCredentials = true
                }

                loginState = loginState.copy(
                    studentId = credentials.studentId,
                    password = credentials.password,
                    hasAcceptedLegalInfo = credentials.hasAcceptedLegalInfo,
                    showLegalConsentHighlight = false,
                    isLoading = false,
                    loadingProgress = 0f,
                    errorMessage = null,
                )
                noticeDetailState = null
                noticeDetailReturnScreen = HandyScreen.Dashboard
                val nextDashboardState = DashboardUiState(
                    subjects = loadedDashboard.subjects,
                    terms = loadedDashboard.terms,
                    selectedTermId = loadedDashboard.selectedTerm.id,
                    expandedSubjectIds = nextExpandedIds(loadedDashboard.subjects),
                    isRefreshing = false,
                    loadingProgress = 0f,
                    errorMessage = null,
                    lastSyncedAt = Clock.System.now(),
                )
                dashboardState = nextDashboardState
                persistDashboardState(nextDashboardState)
                screen = HandyScreen.Dashboard
            } catch (throwable: Throwable) {
                val message = throwable.message ?: "과목 정보를 불러오지 못했습니다."
                when (source) {
                    AuthenticationSource.AutoLogin -> {
                        loginState = loginState.copy(
                            studentId = credentials.studentId,
                            password = credentials.password,
                            hasAcceptedLegalInfo = credentials.hasAcceptedLegalInfo,
                            isLoading = false,
                            loadingProgress = 0f,
                            errorMessage = "자동 로그인에 실패했습니다. 다시 로그인해 주세요.\n$message",
                        )
                        screen = HandyScreen.Login
                    }

                    AuthenticationSource.ManualLogin -> {
                        loginState = loginState.copy(
                            studentId = credentials.studentId,
                            password = credentials.password,
                            hasAcceptedLegalInfo = credentials.hasAcceptedLegalInfo,
                            isLoading = false,
                            loadingProgress = 0f,
                            errorMessage = message,
                        )
                        screen = HandyScreen.Login
                    }

                    AuthenticationSource.Refresh -> {
                        dashboardState = dashboardState.copy(
                            isRefreshing = false,
                            loadingProgress = 0f,
                            errorMessage = message,
                        )
                    }
                }
            }
        }
    }

    private fun nextExpandedIds(subjects: List<Subject>): Set<Int> {
        if (subjects.isEmpty()) return emptySet()

        val subjectIds = subjects.map { it.id }.toSet()
        return dashboardState.expandedSubjectIds.intersect(subjectIds)
    }

    private suspend fun loadDashboard(
        preferredTermId: Int?,
        onSubjectsLoadingProgress: (Float) -> Unit,
    ): LoadedDashboard {
        val availableTerms = getTerms().recentSelectableTerms()
        val selectedTerm = availableTerms.firstOrNull { it.id == preferredTermId }
            ?: availableTerms.firstOrNull()
            ?: throw IllegalStateException("선택 가능한 학기 정보가 없습니다.")

        return LoadedDashboard(
            terms = availableTerms,
            selectedTerm = selectedTerm,
            subjects = getSubjects(selectedTerm) { progress ->
                onSubjectsLoadingProgress(progress)
            },
        )
    }

    private suspend fun loadCachedDashboard(): DashboardUiState? {
        val rawCache = credentialStore.loadDashboardCache() ?: return null
        return deserializeDashboardCache(rawCache) ?: run {
            credentialStore.clearDashboardCache()
            null
        }
    }

    private suspend fun persistDashboardState(state: DashboardUiState) {
        credentialStore.saveDashboardCache(state.serializeForCache())
    }
}

private fun Float.toUiLoadingProgress(): Float {
    return this.coerceIn(0f, 1f)
}

private data class LoadedDashboard(
    val terms: List<Term>,
    val selectedTerm: Term,
    val subjects: List<Subject>,
)

private fun List<Term>.recentSelectableTerms(now: Instant = Clock.System.now()): List<Term> {
    val sortedTerms = this
        .filter { it.id != null && !it.name.isNullOrBlank() }
        .sortedByDescending { it.start_at?.toEpochMilliseconds() ?: Long.MIN_VALUE }

    val recentTerms = sortedTerms.filter { term ->
        val startAt = term.start_at ?: return@filter false
        startAt <= now && (now - startAt) <= 270.days
    }

    return if (recentTerms.isNotEmpty()) {
        recentTerms
    } else {
        sortedTerms
    }
}

private fun List<Subject>.previewTerms(): List<Term> {
    return distinctBy { it.termId }
        .map { subject ->
            Term(
                id = subject.termId,
                name = subject.termName,
                start_at = null,
                end_at = null,
            )
        }
}

@Composable
internal fun rememberHandyAppState(
    previewMode: Boolean,
    initialSubjects: List<Subject>,
): HandyAppState {
    val scope = rememberCoroutineScope()
    val credentialStore = rememberCredentialStore()
    val appState = remember(scope, credentialStore, previewMode, initialSubjects) {
        HandyAppState(
            scope = scope,
            credentialStore = credentialStore,
            previewMode = previewMode,
            initialSubjects = initialSubjects,
        )
    }

    LaunchedEffect(appState) {
        appState.start()
    }

    return appState
}
