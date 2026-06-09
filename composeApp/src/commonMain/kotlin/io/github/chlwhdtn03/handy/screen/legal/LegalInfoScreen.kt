package io.github.chlwhdtn03.handy.screen.legal

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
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
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import io.github.chlwhdtn03.handy.AppShape
import io.github.chlwhdtn03.handy.CardShape
import io.github.chlwhdtn03.handy.InfoLine
import io.github.chlwhdtn03.handy.ItemShape
import io.github.chlwhdtn03.handy.PageBackground
import io.github.chlwhdtn03.handy.SmallMetaPill
import io.github.chlwhdtn03.handy.SummaryPill
import io.github.chlwhdtn03.handy.subtleSurface

private const val LegalEffectiveDate = "2026년 3월 23일"
private const val PrivacyPolicyUrl = "https://chlwhdtn03.github.io/docs/privacy/"
private const val SupportUrl = "https://chlwhdtn03.github.io/docs/support/"
private const val SupportEmail = "campo.urssu@gmail.com"

@Composable
internal fun LegalInfoScreen(
    onBack: () -> Unit,
) {
    val uriHandler = LocalUriHandler.current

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
                LegalInfoHeader()
            }

            item {
                LegalSectionCard(
                    title = "개인정보처리방침",
                    subtitle = "로그인 정보와 학습 정보가 어떻게 처리되는지 안내합니다.",
                ) {
                    LegalParagraph(
                        "Handy는 사용자가 직접 입력한 숭실대학교 LMS 아이디와 비밀번호를 " +
                            "로그인 인증 및 자동 로그인 기능 제공을 위해 처리합니다.",
                    )
                    LegalParagraph(
                        "입력된 로그인 정보는 개발자 자체 서버에 저장되지 않으며, " +
                            "사용자 기기 내부의 보안 저장소에만 보관됩니다.",
                    )
                    LegalParagraph(
                        "로그인 이후 조회되는 과목명, 공지, 출석, 할 일, 과제 점수 정보는 앱 화면에 표시하기 위해 " +
                            "처리되며, 현재 버전에서는 별도의 장기 저장소나 분석 시스템에 축적하지 않습니다.",
                    )

                    LegalBullet("필수 입력 정보: 숭실대학교 LMS 아이디, 비밀번호")
                    LegalBullet("자동 조회 정보: 과목명, 출석 현황, 공지, 할 일, 과제 점수 등 LMS 화면 정보")
                    LegalBullet("이용 목적: LMS 로그인, 자동 로그인, LMS 화면 정보 표시")
                    LegalBullet("적용 일자: $LegalEffectiveDate")

                    HorizontalDivider(
                        modifier = Modifier.padding(top = 10.dp),
                        color = MaterialTheme.colorScheme.outline.copy(alpha = 0.35f),
                    )
                    LegalExternalLink(
                        title = "공개 웹 개인정보처리방침",
                        url = PrivacyPolicyUrl,
                        actionLabel = "브라우저에서 열기",
                        onOpen = { uriHandler.openUri(PrivacyPolicyUrl) },
                    )
                }
            }

            item {
                LegalSectionCard(
                    title = "데이터 처리 및 보관 안내",
                    subtitle = "앱이 어떤 저장소와 통신 경로를 사용하는지 설명합니다.",
                ) {
                    InfoLine(
                        label = "개발자 서버 저장",
                        value = "없음",
                        valueColor = MaterialTheme.colorScheme.primary,
                    )
                    InfoLine(
                        label = "기기 내 저장 위치",
                        value = "Android Keystore / iOS Keychain",
                    )
                    InfoLine(
                        label = "외부 통신 목적",
                        value = "숭실대학교 LMS 인증 및 정보 조회",
                    )
                    InfoLine(
                        label = "광고/추적 SDK",
                        value = "사용하지 않음",
                    )

                    HorizontalDivider(
                        modifier = Modifier.padding(vertical = 10.dp),
                        color = MaterialTheme.colorScheme.outline.copy(alpha = 0.35f),
                    )

                    LegalParagraph(
                        "로그인 시 입력한 아이디와 비밀번호는 사용자가 요청한 인증을 수행하기 위해 " +
                            "숭실대학교 LMS 서비스와 통신하는 데 사용됩니다.",
                    )
                    LegalParagraph(
                        "앱은 별도의 회원 데이터베이스를 운영하지 않으며, 광고 식별자 수집, " +
                            "행동 추적, 제3자 마케팅 제공을 목적으로 개인정보를 사용하지 않습니다.",
                    )
                    LegalParagraph(
                        "저장된 로그인 정보는 로그인 화면의 '저장 정보 지우기' 또는 로그아웃을 통해 " +
                            "삭제할 수 있으며, 앱 삭제 시 기기 내 저장 정보도 함께 제거될 수 있습니다.",
                    )

                    LegalBullet("Android는 Keystore 기반 암호화 후 로컬 저장소에 보관합니다.")
                    LegalBullet("iOS는 Keychain에 로그인 정보를 저장합니다.")
                    LegalBullet("학습 정보는 앱 사용 중 메모리에서 표시되며, 현재 버전에서 별도 장기 보관하지 않습니다.")
                }
            }

            item {
                LegalSectionCard(
                    title = "계정, 삭제 및 지원 안내",
                    subtitle = "앱이 직접 관리하지 않는 계정 범위와 이용자 권리를 정리합니다.",
                ) {
                    LegalParagraph(
                        "Handy는 자체 회원가입 기능이나 별도 서비스 계정을 제공하지 않습니다. " +
                            "사용자는 기존 숭실대학교 LMS 계정으로만 로그인합니다.",
                    )
                    LegalParagraph(
                        "따라서 학교 LMS 계정 자체의 생성, 정지, 삭제는 해당 LMS 운영 정책과 학교 계정 정책에 따릅니다. " +
                            "앱에서 가능한 삭제 범위는 기기에 저장된 로그인 정보 삭제입니다.",
                    )
                    LegalParagraph(
                        "개인정보 처리 문의, 로컬 저장 정보 삭제 요청, 앱 이용 문의는 " +
                            "앱 내부 안내 또는 공개 지원 페이지를 통해 확인할 수 있으며, " +
                            "이메일 문의는 $SupportEmail 로 접수할 수 있습니다.",
                    )

                    LegalBullet("앱 내 저장 정보 삭제: 로그인 화면의 '저장 정보 지우기' 또는 로그아웃")
                    LegalBullet("앱 계정 삭제 의무 대상 아님: 앱 자체 회원 계정을 생성하지 않음")
                    LegalBullet("문의 범위: 개인정보 처리, 저장 정보 삭제, 앱 기능 이용 문의")
                    LegalBullet("지원 이메일: $SupportEmail")

                    HorizontalDivider(
                        modifier = Modifier.padding(top = 10.dp),
                        color = MaterialTheme.colorScheme.outline.copy(alpha = 0.35f),
                    )
                    LegalExternalLink(
                        title = "공개 웹 지원 안내",
                        url = SupportUrl,
                        actionLabel = "지원 페이지 열기",
                        onOpen = { uriHandler.openUri(SupportUrl) },
                    )
                }
            }
        }
    }
}

@Composable
private fun LegalInfoHeader() {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .subtleSurface(
                shape = AppShape,
                innerHorizontal = 22.dp,
                innerVertical = 24.dp,
            ),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Text(
            text = "개인정보 및 이용 안내",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.SemiBold,
        )
        Text(
            text = "Handy 앱의 개인정보처리방침, 데이터 처리 방식, 계정 및 지원 정책을 안내합니다. " +
                "본 문서는 $LegalEffectiveDate 기준으로 적용됩니다.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        Column(
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            SummaryPill(
                modifier = Modifier.fillMaxWidth(),
                label = "개발자 서버 저장",
                value = "로그인 정보를 자체 서버에 저장하지 않음",
            )
            SummaryPill(
                modifier = Modifier.fillMaxWidth(),
                label = "기기 보안 저장소",
                value = "Android Keystore / iOS Keychain 사용",
            )
            SummaryPill(
                modifier = Modifier.fillMaxWidth(),
                label = "추적 도구",
                value = "광고 식별자 및 분석 추적 SDK 미사용",
            )
        }

        Row(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            SmallMetaPill("Android / iOS 공통")
            SmallMetaPill("숭실대학교 LMS 연동")
        }

        HorizontalDivider(color = MaterialTheme.colorScheme.outline)
    }
}

@Composable
private fun LegalSectionCard(
    title: String,
    subtitle: String,
    content: @Composable ColumnScope.() -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .subtleSurface(
                shape = CardShape,
                innerHorizontal = 20.dp,
                innerVertical = 18.dp,
            ),
        verticalArrangement = Arrangement.spacedBy(8.dp),
        content = {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.35f))
            content()
            HorizontalDivider(
                modifier = Modifier.padding(top = 10.dp),
                color = MaterialTheme.colorScheme.outline,
            )
        },
    )
}

@Composable
private fun LegalParagraph(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurface,
    )
}

@Composable
private fun LegalBullet(text: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text(
            text = "•",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.primary,
            fontWeight = FontWeight.Bold,
        )
        Text(
            text = text,
            modifier = Modifier.weight(1f),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface,
        )
    }
}

@Composable
private fun LegalExternalLink(
    title: String,
    url: String,
    actionLabel: String,
    onOpen: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .subtleSurface(
                shape = ItemShape,
                outerVertical = 2.dp,
                innerHorizontal = 14.dp,
                innerVertical = 12.dp,
            ),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurface,
            fontWeight = FontWeight.SemiBold,
        )
        Text(
            text = url,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.primary,
        )
        TextButton(
            onClick = onOpen,
            modifier = Modifier.padding(top = 2.dp),
        ) {
            Text(actionLabel)
        }
    }
}
