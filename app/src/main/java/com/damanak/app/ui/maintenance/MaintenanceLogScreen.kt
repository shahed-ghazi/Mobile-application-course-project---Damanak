package com.damanak.app.ui.maintenance

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.damanak.app.R
import com.damanak.app.ui.components.DamanakHeader
import com.damanak.app.ui.detail.AddVisitDialog
import com.damanak.app.ui.detail.VisitCard
import com.damanak.app.ui.detail.VisitItem
import com.damanak.app.ui.theme.Background
import com.damanak.app.ui.theme.CairoFontFamily
import com.damanak.app.ui.theme.CornerRadii
import com.damanak.app.ui.theme.DamanakTheme
import com.damanak.app.ui.theme.Navy900
import com.damanak.app.ui.theme.Neutral200
import com.damanak.app.ui.theme.Neutral500
import com.damanak.app.ui.theme.Spacing
import com.damanak.app.ui.theme.StatusActive
import com.damanak.app.ui.theme.Surface

@Composable
internal fun MaintenanceLogRoute(
    productId: String,
    onBack: () -> Unit,
    viewModel: MaintenanceLogViewModel = viewModel(factory = MaintenanceLogViewModel.factory(productId))
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    MaintenanceLogScreen(
        uiState = uiState,
        onBack = onBack,
        onAddClick = viewModel::onAddClick,
        onDismissAdd = viewModel::onDismissAdd,
        onSaveVisit = viewModel::onSaveVisit
    )
}

@Composable
internal fun MaintenanceLogScreen(
    uiState: MaintenanceLogUiState,
    onBack: () -> Unit,
    onAddClick: () -> Unit,
    onDismissAdd: () -> Unit,
    onSaveVisit: (VisitItem) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Background)
    ) {
        DamanakHeader(
            title = stringResource(R.string.maintenance_log_title),
            subtitle = uiState.productName,
            onBack = onBack
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(Spacing.space24),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            // Summary Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = CornerRadii.lg,
                colors = CardDefaults.cardColors(containerColor = Surface),
                border = BorderStroke(1.dp, Neutral200)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(Spacing.space16),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Number of visits
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(Spacing.space4)
                    ) {
                        Text(
                            text = "${uiState.visits.size}",
                            style = TextStyle(
                                fontFamily = CairoFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 20.sp
                            ),
                            color = Navy900
                        )
                        Text(
                            text = stringResource(R.string.maintenance_log_visits_count),
                            style = TextStyle(
                                fontFamily = CairoFontFamily,
                                fontWeight = FontWeight.Normal,
                                fontSize = 12.sp
                            ),
                            color = Neutral500
                        )
                    }

                    VerticalDivider(
                        modifier = Modifier.height(32.dp),
                        color = Neutral200,
                        thickness = 1.dp
                    )

                    // Covered count
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(Spacing.space4)
                    ) {
                        Text(
                            text = "${uiState.coveredCount}",
                            style = TextStyle(
                                fontFamily = CairoFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 20.sp
                            ),
                            color = StatusActive
                        )
                        Text(
                            text = stringResource(R.string.maintenance_log_covered_count),
                            style = TextStyle(
                                fontFamily = CairoFontFamily,
                                fontWeight = FontWeight.Normal,
                                fontSize = 12.sp
                            ),
                            color = Neutral500
                        )
                    }

                    VerticalDivider(
                        modifier = Modifier.height(32.dp),
                        color = Neutral200,
                        thickness = 1.dp
                    )

                    // Total paid
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(Spacing.space4)
                    ) {
                        val formattedPaid = if (uiState.totalPaid % 1.0 == 0.0) {
                            uiState.totalPaid.toLong().toString()
                        } else {
                            uiState.totalPaid.toString()
                        }
                        Text(
                            text = stringResource(R.string.maintenance_log_currency_format, formattedPaid),
                            style = TextStyle(
                                fontFamily = CairoFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 20.sp
                            ),
                            color = Navy900
                        )
                        Text(
                            text = stringResource(R.string.maintenance_log_total_paid),
                            style = TextStyle(
                                fontFamily = CairoFontFamily,
                                fontWeight = FontWeight.Normal,
                                fontSize = 12.sp
                            ),
                            color = Neutral500
                        )
                    }
                }
            }

            // Visits List
            if (uiState.visits.isEmpty()) {
                Text(
                    text = stringResource(R.string.maintenance_log_empty),
                    style = TextStyle(
                        fontFamily = CairoFontFamily,
                        fontWeight = FontWeight.Normal,
                        fontSize = 14.sp
                    ),
                    color = Neutral500,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = Spacing.space32)
                )
            } else {
                Column(
                    verticalArrangement = Arrangement.spacedBy(Spacing.space12)
                ) {
                    uiState.visits.forEach { visit ->
                        VisitCard(visit = visit)
                    }
                }
            }
        }

        // Bottom Action Button
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = Spacing.space24, end = Spacing.space24, top = Spacing.space16, bottom = Spacing.space8)
                .navigationBarsPadding()
        ) {
            Button(
                onClick = onAddClick,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                shape = CircleShape,
                colors = ButtonDefaults.buttonColors(
                    containerColor = Navy900,
                    contentColor = Surface
                )
            ) {
                Text(
                    text = stringResource(R.string.maintenance_log_add_button),
                    style = TextStyle(
                        fontFamily = CairoFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    ),
                    color = Surface
                )
            }
        }
    }

    if (uiState.showAddDialog) {
        AddVisitDialog(
            onDismiss = onDismissAdd,
            onSave = onSaveVisit
        )
    }
}

@Preview(showBackground = true)
@Composable
fun MaintenanceLogScreenPreview() {
    DamanakTheme {
        MaintenanceLogScreen(
            uiState = MaintenanceLogUiState(
                productName = "آيفون 15 برو",
                visits = listOf(
                    VisitItem("2026-03-20", "كسر في الشاشة", false, 350.0),
                    VisitItem("2026-03-12", "الشاشة لا تعمل", true, 0.0),
                    VisitItem("2026-01-15", "فحص الصوت والسماعات", true, 0.0)
                ),
                coveredCount = 2,
                totalPaid = 350.0,
                showAddDialog = false
            ),
            onBack = {},
            onAddClick = {},
            onDismissAdd = {},
            onSaveVisit = {}
        )
    }
}
