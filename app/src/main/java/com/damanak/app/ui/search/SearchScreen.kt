package com.damanak.app.ui.search

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.damanak.app.R
import com.damanak.app.ui.components.DamanakBottomBar
import com.damanak.app.ui.home.WarrantyCardItem
import com.damanak.app.ui.home.WarrantyItem
import com.damanak.app.ui.home.WarrantyStatus
import com.damanak.app.ui.home.sampleWarranties
import com.damanak.app.ui.theme.*
import java.time.LocalDate

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SearchScreen(
    uiState: SearchUiState,
    onQueryChange: (String) -> Unit,
    onToggleStatus: (WarrantyStatus) -> Unit,
    onSortChange: (SearchSort) -> Unit,
    onOpenWarranty: (String) -> Unit,
    onTabClick: (Int) -> Unit
) {
    val today = LocalDate.now()

    Scaffold(
        containerColor = Background,
        bottomBar = {
            DamanakBottomBar(
                selectedTab = 1,
                onTabClick = onTabClick
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Search Bar
            item {
                OutlinedTextField(
                    value = uiState.query,
                    onValueChange = onQueryChange,
                    modifier = Modifier.fillMaxWidth(),
                    shape = CornerRadii.lg,
                    placeholder = {
                        Text(
                            text = stringResource(R.string.search_placeholder),
                            fontFamily = CairoFontFamily,
                            color = Neutral500
                        )
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.Search,
                            contentDescription = stringResource(R.string.search_icon_desc),
                            tint = Navy900
                        )
                    },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Navy900,
                        unfocusedBorderColor = Neutral300,
                        focusedContainerColor = Surface,
                        unfocusedContainerColor = Surface
                    ),
                    singleLine = true
                )
            }

            // Status Filter Section
            item {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = stringResource(R.string.search_filter_status_label),
                        fontFamily = CairoFontFamily,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = Navy900
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(CornerRadii.lg)
                            .background(Surface),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        WarrantyStatus.values().forEach { status ->
                            val isChecked = uiState.statuses.contains(status)
                            val dotColor = when (status) {
                                WarrantyStatus.ACTIVE -> StatusActive
                                WarrantyStatus.EXPIRING_SOON -> StatusExpiring
                                WarrantyStatus.EXPIRED -> StatusExpired
                            }
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { onToggleStatus(status) }
                                    .padding(horizontal = 16.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Checkbox(
                                        checked = isChecked,
                                        onCheckedChange = { onToggleStatus(status) },
                                        colors = CheckboxDefaults.colors(
                                            checkedColor = Navy900,
                                            uncheckedColor = Neutral500,
                                            checkmarkColor = Surface
                                        )
                                    )
                                    Text(
                                        text = status.labelAr,
                                        fontFamily = CairoFontFamily,
                                        fontSize = 14.sp,
                                        color = Navy900
                                    )
                                }
                                Box(
                                    modifier = Modifier
                                        .size(10.dp)
                                        .clip(CircleShape)
                                        .background(dotColor)
                                )
                            }
                        }
                    }
                }
            }

            // Sort Section
            item {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = stringResource(R.string.search_sort_label),
                        fontFamily = CairoFontFamily,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = Navy900
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        val sorts = listOf(
                            SearchSort.EXPIRY_SOON to stringResource(R.string.search_sort_expiry_soon),
                            SearchSort.NEWEST to stringResource(R.string.search_sort_newest),
                            SearchSort.ALPHABETICAL to stringResource(R.string.search_sort_alphabetical)
                        )
                        sorts.forEach { (sortEnum, label) ->
                            val isSelected = uiState.sort == sortEnum
                            Surface(
                                modifier = Modifier
                                    .weight(1f)
                                    .clickable { onSortChange(sortEnum) },
                                shape = CornerRadii.lg,
                                color = if (isSelected) Brown else Surface,
                                border = if (isSelected) null else BorderStroke(1.dp, Neutral300)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 10.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = label,
                                        fontFamily = CairoFontFamily,
                                        fontSize = 12.sp,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                        color = if (isSelected) Surface else Navy900,
                                        textAlign = TextAlign.Center
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Results Count Header
            item {
                Text(
                    text = stringResource(R.string.search_results_count, uiState.results.size),
                    fontFamily = CairoFontFamily,
                    fontSize = 13.sp,
                    color = Neutral500
                )
            }

            // Results List or Empty State
            if (uiState.results.isEmpty()) {
                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 40.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .size(80.dp)
                                .clip(CircleShape)
                                .background(Neutral200),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Search,
                                contentDescription = stringResource(R.string.search_icon_desc),
                                tint = Neutral500,
                                modifier = Modifier.size(36.dp)
                            )
                        }
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = stringResource(R.string.search_empty_results),
                            fontFamily = CairoFontFamily,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = Navy900
                        )
                    }
                }
            } else {
                items(uiState.results, key = { it.id }) { item ->
                    WarrantyCardItem(
                        item = item,
                        today = today,
                        onClick = { onOpenWarranty(item.id) }
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun SearchScreenPreview() {
    DamanakTheme {
        SearchScreen(
            uiState = SearchUiState(results = sampleWarranties()),
            onQueryChange = {},
            onToggleStatus = {},
            onSortChange = {},
            onOpenWarranty = {},
            onTabClick = {}
        )
    }
}
