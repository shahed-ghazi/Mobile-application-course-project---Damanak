package com.damanak.app.ui.profile

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.damanak.app.R
import com.damanak.app.ui.components.DamanakBottomBar
import com.damanak.app.ui.theme.Background
import com.damanak.app.ui.theme.Brown
import com.damanak.app.ui.theme.Navy900
import com.damanak.app.ui.theme.Neutral500
import com.damanak.app.ui.theme.StatusExpired
import com.damanak.app.ui.theme.Surface

@Composable
fun ProfileScreen(
    uiState: ProfileUiState,
    onEdit: () -> Unit = {},
    onReset: () -> Unit = {},
    onSignOut: () -> Unit = {},
    onTabClick: (Int) -> Unit = {},
    modifier: Modifier = Modifier
) {
    Scaffold(
        modifier = modifier,
        containerColor = Background,
        bottomBar = {
            DamanakBottomBar(
                selectedTab = 3,
                onTabClick = onTabClick
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(175.dp)
                    .background(
                        Navy900,
                        RoundedCornerShape(
                            bottomStart = 24.dp,
                            bottomEnd = 24.dp
                        )
                    )
            ) {
                Row(
                    modifier = Modifier
                        .align(Alignment.Center)
                        .fillMaxWidth()
                        .padding(horizontal = 25.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(
                        modifier = Modifier.weight(1f),
                        horizontalAlignment = Alignment.End
                    ) {
                        Text(
                            text = uiState.name,
                            color = Color.White,
                            fontSize = 19.sp,
                            fontWeight = FontWeight.Bold
                        )

                        Spacer(Modifier.height(5.dp))

                        Text(
                            text = uiState.email,
                            color = Color.LightGray,
                            fontSize = 12.sp
                        )

                        Spacer(Modifier.height(12.dp))

                        Text(
                            text = stringResource(R.string.profile_last_sync),
                            color = Neutral500,
                            fontSize = 10.sp
                        )
                    }

                    Spacer(Modifier.width(15.dp))

                    Box(
                        modifier = Modifier
                            .size(65.dp)
                            .background(Brown, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = uiState.name.firstOrNull()?.toString()
                                ?: stringResource(R.string.profile_default_initial),
                            color = Color.White,
                            fontSize = 28.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 25.dp)
                    .offset(y = (-18).dp)
                    .background(
                        Surface,
                        RoundedCornerShape(14.dp)
                    )
                    .padding(vertical = 18.dp),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                SummaryValue(
                    number = (uiState.activeCount + uiState.expiredCount).toString(),
                    label = stringResource(R.string.profile_total)
                )
                SummaryValue(
                    number = uiState.activeCount.toString(),
                    label = stringResource(R.string.profile_active)
                )
                SummaryValue(
                    number = uiState.expiredCount.toString(),
                    label = stringResource(R.string.profile_expired)
                )
            }

            Spacer(Modifier.height(6.dp))

            SectionLabel(stringResource(R.string.profile_section_settings))

            Spacer(Modifier.height(10.dp))

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 25.dp)
                    .background(
                        Surface,
                        RoundedCornerShape(14.dp)
                    )
            ) {
                SettingItem(
                    title = stringResource(R.string.profile_language),
                    value = stringResource(R.string.profile_language_arabic)
                )

                HorizontalDivider(
                    color = Background,
                    modifier = Modifier.padding(horizontal = 15.dp)
                )

                SettingItem(
                    title = stringResource(R.string.profile_notifications),
                    value = stringResource(R.string.profile_enabled)
                )
            }

            Spacer(Modifier.height(24.dp))

            SectionLabel(stringResource(R.string.profile_section_account))

            Spacer(Modifier.height(10.dp))

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 25.dp)
                    .background(
                        Surface,
                        RoundedCornerShape(14.dp)
                    )
            ) {
                SettingItem(
                    title = stringResource(R.string.profile_edit_title),
                    value = "‹",
                    onClick = onEdit
                )

                HorizontalDivider(
                    color = Background,
                    modifier = Modifier.padding(horizontal = 15.dp)
                )

                SettingItem(
                    title = stringResource(R.string.profile_change_password),
                    value = "‹",
                    onClick = onReset
                )
            }

            Spacer(Modifier.height(45.dp))

            Button(
                onClick = onSignOut,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 25.dp)
                    .height(45.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = StatusExpired
                )
            ) {
                Text(stringResource(R.string.profile_sign_out))
            }

            Spacer(Modifier.height(20.dp))
        }
    }
}

@Composable
private fun SummaryValue(
    number: String,
    label: String
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = number,
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            color = Navy900
        )

        Spacer(Modifier.height(3.dp))

        Text(
            text = label,
            fontSize = 10.sp,
            color = Neutral500
        )
    }
}

@Composable
private fun SectionLabel(text: String) {
    Text(
        text = text,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 28.dp),
        textAlign = TextAlign.Right,
        fontSize = 12.sp,
        color = Neutral500
    )
}

@Composable
private fun SettingItem(
    title: String,
    value: String,
    onClick: () -> Unit = {}
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(50.dp)
            .clickable { onClick() }
            .padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = value,
            color = Neutral500,
            fontSize = 12.sp
        )

        Text(
            text = title,
            color = Navy900,
            fontSize = 13.sp
        )
    }
}
