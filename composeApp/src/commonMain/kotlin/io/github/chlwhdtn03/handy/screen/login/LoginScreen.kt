package io.github.chlwhdtn03.handy.screen.login

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeContentPadding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Checkbox
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import io.github.chlwhdtn03.handy.AppShape
import io.github.chlwhdtn03.handy.ErrorCard
import io.github.chlwhdtn03.handy.ItemShape
import io.github.chlwhdtn03.handy.LoadingProgressBlock
import io.github.chlwhdtn03.handy.LoginUiState
import io.github.chlwhdtn03.handy.PageBackground
import io.github.chlwhdtn03.handy.subtleSurface

@Composable
internal fun SplashScreen(
    hasSavedCredentials: Boolean,
    loadingProgress: Float,
) {
    PageBackground {
        Column(
            modifier = Modifier
                .safeDrawingPadding()
                .fillMaxSize()
                .padding(10.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.Start,
        ) {
            Text(
                text = "Handy",
                style = MaterialTheme.typography.displaySmall,
                fontWeight = FontWeight.SemiBold,
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = if (hasSavedCredentials) {
                    "저장된 로그인 정보로 자동 로그인하는 중입니다."
                } else {
                    "화면을 준비하는 중입니다."
                },
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(modifier = Modifier.height(6.dp))
            if (hasSavedCredentials) {
                LoadingProgressBlock(
                    label = "과목 정보를 불러오는 중",
                    progress = loadingProgress,
                    modifier = Modifier.fillMaxWidth(),
                )
            } else {
                CircularProgressIndicator(
                    color = MaterialTheme.colorScheme.primary,
                    strokeWidth = 3.dp,
                )
            }
        }
    }
}

@Composable
internal fun LoginScreen(
    state: LoginUiState,
    hasSavedCredentials: Boolean,
    onStudentIdChange: (String) -> Unit,
    onPasswordChange: (String) -> Unit,
    onLogin: () -> Unit,
    onLegalConsentChange: (Boolean) -> Unit,
    onClearInputs: () -> Unit,
    onClearSavedCredentials: () -> Unit,
    onOpenLegalInfo: () -> Unit,
) {
    val consentNeedsAttention = state.showLegalConsentHighlight && !state.hasAcceptedLegalInfo
    val legalInfoModifier = if (consentNeedsAttention) {
        Modifier
            .fillMaxWidth()
            .padding(horizontal = 2.dp)
            .clip(ItemShape)
            .background(MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.72f))
            .border(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.7f), ItemShape)
            .padding(horizontal = 16.dp, vertical = 14.dp)
    } else {
        Modifier
            .fillMaxWidth()
            .subtleSurface(
                shape = ItemShape,
                outerHorizontal = 2.dp,
                outerVertical = 0.dp,
                innerHorizontal = 16.dp,
                innerVertical = 14.dp,
            )
    }

    PageBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(10.dp),
            verticalArrangement = Arrangement.Center,
        ) {
            Text(
                text = "Handy",
                style = MaterialTheme.typography.displaySmall,
                fontWeight = FontWeight.SemiBold,
            )
            Spacer(modifier = Modifier.height(6.dp))
            HorizontalDivider(
                modifier = Modifier.fillMaxWidth(),
                color = MaterialTheme.colorScheme.outline,
            )
            Spacer(modifier = Modifier.height(12.dp))

            state.errorMessage?.let { message ->
                ErrorCard(message = message)
                Spacer(modifier = Modifier.height(12.dp))
            }

            if (consentNeedsAttention) {
                ErrorCard(
                    title = "확인 필요",
                    message = "로그인하려면 개인정보 및 이용 안내를 확인하고 동의해 주세요.",
                    emphasized = true,
                )
                Spacer(modifier = Modifier.height(12.dp))
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .subtleSurface(
                        shape = AppShape,
                        outerHorizontal = 2.dp,
                        outerVertical = 0.dp,
                        innerHorizontal = 20.dp,
                        innerVertical = 20.dp,
                    ),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(5.dp),
                ) {
                    Text(
                        text = "LMS 로그인",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                    )
                    Text(
                        text = if (hasSavedCredentials) {
                            "저장된 로그인 정보가 있어 앱 시작 시 자동 로그인을 먼저 시도합니다."
                        } else {
                            "아이디와 비밀번호를 입력하면 과목 목록을 바로 불러옵니다."
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }

                OutlinedTextField(
                    value = state.studentId,
                    onValueChange = onStudentIdChange,
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    label = { Text("숭실대 LMS ID") },
                    placeholder = { Text("학번 또는 계정") },
                    enabled = !state.isLoading,
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Text,
                        imeAction = ImeAction.Next,
                    ),
                    shape = ItemShape,
                )

                OutlinedTextField(
                    value = state.password,
                    onValueChange = onPasswordChange,
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    label = { Text("비밀번호") },
                    placeholder = { Text("LMS 비밀번호") },
                    enabled = !state.isLoading,
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Password,
                        imeAction = ImeAction.Done,
                    ),
                    shape = ItemShape,
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Button(
                        onClick = onLogin,
                        modifier = Modifier.weight(1f),
                        enabled = !state.isLoading,
                        shape = ItemShape,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary,
                        ),
                        contentPadding = PaddingValues(vertical = 14.dp),
                    ) {
                        if (state.isLoading) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(18.dp),
                                strokeWidth = 2.dp,
                                color = MaterialTheme.colorScheme.onPrimary,
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                        }

                        Text(
                            text = "로그인",
                            style = MaterialTheme.typography.titleSmall,
                        )
                    }

                    TextButton(
                        onClick = if (hasSavedCredentials) onClearSavedCredentials else onClearInputs,
                        enabled = !state.isLoading,
                    ) {
                        Text(if (hasSavedCredentials) "저장 정보 지우기" else "입력 지우기")
                    }
                }

                if (state.isLoading) {
                    LoadingProgressBlock(
                        label = "과목 정보를 불러오는 중",
                        progress = state.loadingProgress,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))
            HorizontalDivider(
                modifier = Modifier.fillMaxWidth(),
                color = MaterialTheme.colorScheme.outline,
            )
            Spacer(modifier = Modifier.height(12.dp))

            Column(
                modifier = legalInfoModifier,
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Text(
                    text = "개인정보 및 이용 안내",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = if (consentNeedsAttention) {
                        MaterialTheme.colorScheme.error
                    } else {
                        MaterialTheme.colorScheme.onSurface
                    },
                )
                Text(
                    text = "개인정보처리방침, 로그인 정보 저장 방식, 계정 및 지원 안내를 앱에서 바로 확인할 수 있습니다.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = if (consentNeedsAttention) {
                        MaterialTheme.colorScheme.error.copy(alpha = 0.9f)
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    },
                )
                TextButton(
                    onClick = onOpenLegalInfo,
                    enabled = !state.isLoading,
                    modifier = Modifier.align(Alignment.Start),
                ) {
                    Text("자세히 보기")
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(ItemShape)
                        .clickable(enabled = !state.isLoading) {
                            onLegalConsentChange(!state.hasAcceptedLegalInfo)
                        }
                        .padding(vertical = 2.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Checkbox(
                        checked = state.hasAcceptedLegalInfo,
                        onCheckedChange = if (state.isLoading) {
                            null
                        } else {
                            onLegalConsentChange
                        },
                    )
                    Text(
                        text = "개인정보 및 이용 안내를 확인했고, 로그인 정보 처리 방식에 동의합니다.",
                        modifier = Modifier.weight(1f),
                        style = MaterialTheme.typography.bodySmall,
                        color = if (consentNeedsAttention) {
                            MaterialTheme.colorScheme.error
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        },
                    )
                }
                if (consentNeedsAttention) {
                    Text(
                        text = "로그인하려면 위 안내를 확인하고 체크해 주세요.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error,
                    )
                }
            }
        }
    }
}
