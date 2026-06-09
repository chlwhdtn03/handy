package io.github.chlwhdtn03.handy.screen.notice

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeContentPadding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.chlwhdtn03.data.Attachment
import io.github.chlwhdtn03.handy.AppShape
import io.github.chlwhdtn03.handy.NoticeDetailUiState
import io.github.chlwhdtn03.handy.PageBackground
import io.github.chlwhdtn03.handy.formatFileSize
import io.github.chlwhdtn03.handy.formatTimestamp
import io.github.chlwhdtn03.handy.subtleSurface
import io.github.chlwhdtn03.handy.toPlainText

@Composable
internal fun NoticeDetailScreen(
    state: NoticeDetailUiState,
    onBack: () -> Unit,
) {
    val uriHandler = LocalUriHandler.current
    val discussion = state.discussion
    val bodyText = remember(discussion.message) { discussion.message.toPlainText() }

    PageBackground {
        LazyColumn(
            modifier = Modifier
                .safeDrawingPadding()
                .fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            item {
                TextButton(onClick = onBack) {
                    Text("뒤로")
                }
            }

            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .subtleSurface(
                            shape = AppShape,
                            innerHorizontal = 22.dp,
                            innerVertical = 24.dp,
                        ),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Text(
                            text = "공지",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold,
                        )

                        Text(
                            text = discussion.title.ifBlank { "제목 없음" },
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface,
                        )

                        Text(
                            text = state.subjectTitle + " - " + (state.courseCode ?: "과목코드 없음"),
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface,
                        )

                        NoticeMetaText("${state.professor} · ${state.termName}")
                        NoticeMetaText(formatTimestamp(discussion.created_at, includeTime = true))
                    }

//                    if (discussion.url.isNotBlank()) {
//                        Row(
//                            modifier = Modifier.fillMaxWidth(),
//                            horizontalArrangement = Arrangement.End,
//                        ) {
//                            TextButton(onClick = { uriHandler.openUri(discussion.url) }) {
//                                Text("웹에서 열기")
//                            }
//                        }
//                    }

                    HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.45f))

                    Text(
                        text = bodyText.ifBlank { "본문이 없습니다." },
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )

                    if (discussion.attachments.isNotEmpty()) {
                        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.35f))

                        Column(
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Text(
                                text = "첨부파일",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurface,
                            )

                            discussion.attachments.forEach { attachment ->
                                AttachmentArticleRow(
                                    attachment = attachment,
                                    onOpen = {
                                        attachment.url.takeIf { url -> url.isNotBlank() }?.let(uriHandler::openUri)
                                    },
                                )
                            }
                        }
                    }

                    if (discussion.url.isNotBlank()) {
                        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.35f))

                        TextButton(
                            onClick = { uriHandler.openUri(discussion.url) }
                        ) {
                            Text(
                                "브라우저에서 공지 열기"
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun NoticeMetaText(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
}

@Composable
private fun AttachmentArticleRow(
    attachment: Attachment,
    onOpen: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onOpen)
            .padding(vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(3.dp),
        ) {
            Text(
                text = attachment.display_name
                    .takeIf { it.isNotBlank() }
                    ?: attachment.file_name?.takeIf { it.isNotBlank() }
                    ?: "첨부파일",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurface,
                fontWeight = FontWeight.Medium,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )

            Text(
                text = buildString {
                    append(formatFileSize(attachment.size))
                    attachment.mime_class.takeIf { it.isNotBlank() }?.let { mimeClass ->
                        append(" · ")
                        append(mimeClass.uppercase())
                    }
                },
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
