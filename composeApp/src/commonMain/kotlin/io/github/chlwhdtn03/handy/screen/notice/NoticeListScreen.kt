package io.github.chlwhdtn03.handy.screen.notice

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeContentPadding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import io.github.chlwhdtn03.handy.CardShape
import io.github.chlwhdtn03.handy.PageBackground
import io.github.chlwhdtn03.handy.formatTimestamp
import io.github.chlwhdtn03.handy.ItemShape
import io.github.chlwhdtn03.handy.subtleSurface

@Composable
internal fun NoticeListScreen(
    notices: List<NoticeEntry>,
    onBack: () -> Unit,
    onOpenNotice: (NoticeEntry) -> Unit,
) {
    PageBackground {
        LazyColumn(
            modifier = Modifier
                .safeDrawingPadding()
                .fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    TextButton(onClick = onBack) {
                        Text("뒤로")
                    }

                    Text(
                        text = "전체 과목 공지",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                    )
                    Text(
                        text = "${notices.size}개 공지",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            if (notices.isEmpty()) {
                item {
                    NoticeListEmptyState()
                }
            } else {
                items(notices, key = { it.key }) { notice ->
                    NoticeListItem(
                        notice = notice,
                        onClick = { onOpenNotice(notice) },
                    )
                }
            }
        }
    }
}

@Composable
private fun NoticeListItem(
    notice: NoticeEntry,
    onClick: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .subtleSurface(
                shape = ItemShape,
                innerHorizontal = 16.dp,
                innerVertical = 16.dp,
            )
            .clickable(onClick = onClick),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Text(
            text = notice.discussion.title.ifBlank { "제목 없음" },
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.SemiBold,
        )

        Text(
            text = "${notice.subjectTitle} · ${formatTimestamp(notice.discussion.created_at, includeTime = true)}",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun NoticeListEmptyState() {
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
            text = "불러온 공지가 없습니다.",
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.SemiBold,
        )
        Text(
            text = "대시보드에서 화면을 아래로 끌어 새로고침한 뒤 다시 확인할 수 있습니다.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        HorizontalDivider(
            modifier = Modifier.padding(top = 8.dp),
            color = MaterialTheme.colorScheme.outline,
        )
    }
}
