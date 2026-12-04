package com.damanak.app.ui.notifications

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.damanak.app.R
import com.damanak.app.ui.components.DamanakBottomBar
import com.damanak.app.ui.theme.Background
import com.damanak.app.ui.theme.Brown
import com.damanak.app.ui.theme.CairoFontFamily
import com.damanak.app.ui.theme.CornerRadii
import com.damanak.app.ui.theme.DamanakTheme
import com.damanak.app.ui.theme.Navy900
import com.damanak.app.ui.theme.Neutral100
import com.damanak.app.ui.theme.Neutral500
import com.damanak.app.ui.theme.Spacing
import com.damanak.app.ui.theme.StatusActive
import com.damanak.app.ui.theme.StatusExpired
import com.damanak.app.ui.theme.StatusExpiring
import com.damanak.app.ui.theme.StatusInfo
import com.damanak.app.ui.theme.Surface

@Composable
fun NotificationsScreen(
    uiState: NotificationsUiState,
    onNotificationClick: (NotificationItem) -> Unit,
    onTabClick: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    Scaffold(
        modifier = modifier,
        containerColor = Background,
        bottomBar = {
            DamanakBottomBar(
                selectedTab = 2,
                onTabClick = onTabClick
            )
        }
    ) { innerPadding ->
        val isEmpty = uiState.today.isEmpty() && uiState.thisWeek.isEmpty() && uiState.older.isEmpty()

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(Spacing.space16),
            verticalArrangement = Arrangement.spacedBy(Spacing.space12)
        ) {
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = Spacing.space8)
                ) {
                    Text(
                        text = stringResource(R.string.notifications_title),
                        fontFamily = CairoFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 24.sp,
                        color = Navy900
                    )
                    Spacer(modifier = Modifier.height(Spacing.space4))
                    Text(
                        text = stringResource(R.string.notifications_new_count, uiState.unreadCount),
                        fontFamily = CairoFontFamily,
                        fontWeight = FontWeight.Normal,
                        fontSize = 14.sp,
                        color = Neutral500
                    )
                }
            }

            if (isEmpty) {
                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = Spacing.space64),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Notifications,
                            contentDescription = stringResource(R.string.notifications_bell_icon_desc),
                            tint = Neutral500,
                            modifier = Modifier.size(Spacing.space64)
                        )
                        Spacer(modifier = Modifier.height(Spacing.space16))
                        Text(
                            text = stringResource(R.string.notifications_empty_title),
                            fontFamily = CairoFontFamily,
                            fontWeight = FontWeight.Medium,
                            fontSize = 16.sp,
                            color = Neutral500
                        )
                    }
                }
            } else {
                if (uiState.today.isNotEmpty()) {
                    item {
                        SectionHeader(text = stringResource(R.string.notifications_section_today))
                    }
                    items(uiState.today, key = { it.id }) { item ->
                        NotificationCard(
                            item = item,
                            onClick = { onNotificationClick(item) }
                        )
                    }
                }

                if (uiState.thisWeek.isNotEmpty()) {
                    item {
                        SectionHeader(text = stringResource(R.string.notifications_section_this_week))
                    }
                    items(uiState.thisWeek, key = { it.id }) { item ->
                        NotificationCard(
                            item = item,
                            onClick = { onNotificationClick(item) }
                        )
                    }
                }

                if (uiState.older.isNotEmpty()) {
                    item {
                        SectionHeader(text = stringResource(R.string.notifications_section_older))
                    }
                    items(uiState.older, key = { it.id }) { item ->
                        NotificationCard(
                            item = item,
                            onClick = { onNotificationClick(item) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SectionHeader(
    text: String,
    modifier: Modifier = Modifier
) {
    Text(
        text = text,
        fontFamily = CairoFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 12.sp,
        color = Neutral500,
        modifier = modifier.padding(top = Spacing.space8, bottom = Spacing.space4)
    )
}

@Composable
private fun NotificationCard(
    item: NotificationItem,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val statusColor = when (item.kind) {
        NotificationKind.EXPIRING -> StatusExpiring
        NotificationKind.EXPIRED -> StatusExpired
        NotificationKind.SAVED -> StatusActive
        NotificationKind.INFO -> StatusInfo
    }

    val containerColor = if (item.isRead) Neutral100 else Surface
    val elevation = if (item.isRead) 0.dp else 2.dp

    Card(
        onClick = onClick,
        modifier = modifier.fillMaxWidth(),
        shape = CornerRadii.lg,
        colors = CardDefaults.cardColors(containerColor = containerColor),
        elevation = CardDefaults.cardElevation(defaultElevation = elevation)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(Spacing.space16),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                modifier = Modifier.weight(1f)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = item.productName,
                        fontFamily = CairoFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        color = Navy900
                    )
                    if (!item.isRead) {
                        Spacer(modifier = Modifier.width(Spacing.space8))
                        Box(
                            modifier = Modifier
                                .size(Spacing.space8)
                                .background(color = Brown, shape = CircleShape)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(Spacing.space4))
                Text(
                    text = item.message,
                    fontFamily = CairoFontFamily,
                    fontWeight = FontWeight.Normal,
                    fontSize = 14.sp,
                    color = Neutral500
                )
            }

            Spacer(modifier = Modifier.width(Spacing.space12))

            Box(
                modifier = Modifier
                    .size(Spacing.space48)
                    .background(color = statusColor.copy(alpha = 0.15f), shape = CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(Spacing.space12)
                        .background(color = statusColor, shape = CircleShape)
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun NotificationsScreenPreview() {
    DamanakTheme {
        NotificationsScreen(
            uiState = NotificationsUiState(
                today = listOf(
                    NotificationItem(
                        id = 1L,
                        warrantyId = 1L,
                        productName = "غسالة LG",
                        message = "ينتهي الضمان خلال 18 يومًا",
                        kind = NotificationKind.EXPIRING,
                        isRead = false,
                        dateMillis = System.currentTimeMillis()
                    )
                ),
                thisWeek = listOf(
                    NotificationItem(
                        id = 2L,
                        warrantyId = 2L,
                        productName = "شاشة سامسونج",
                        message = "انتهى الضمان يوم أمس",
                        kind = NotificationKind.EXPIRED,
                        isRead = false,
                        dateMillis = System.currentTimeMillis() - 86400000L
                    ),
                    NotificationItem(
                        id = 3L,
                        warrantyId = 3L,
                        productName = "لابتوب ديل XPS",
                        message = "تم حفظ الضمان بنجاح",
                        kind = NotificationKind.SAVED,
                        isRead = true,
                        dateMillis = System.currentTimeMillis() - 259200000L
                    )
                ),
                older = listOf(
                    NotificationItem(
                        id = 4L,
                        warrantyId = 4L,
                        productName = "آيفون 15 برو",
                        message = "متبقي 11 شهرًا على انتهاء الضمان",
                        kind = NotificationKind.INFO,
                        isRead = true,
                        dateMillis = System.currentTimeMillis() - 864000000L
                    )
                ),
                unreadCount = 2
            ),
            onNotificationClick = {},
            onTabClick = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
fun NotificationsScreenEmptyPreview() {
    DamanakTheme {
        NotificationsScreen(
            uiState = NotificationsUiState(
                today = emptyList(),
                thisWeek = emptyList(),
                older = emptyList(),
                unreadCount = 0
            ),
            onNotificationClick = {},
            onTabClick = {}
        )
    }
}
