package com.damanak.app.ui.addedit

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.damanak.app.R
import com.damanak.app.ui.theme.*
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddEditWarrantyScreen(
    uiState: AddEditUiState,
    onProductNameChange: (String) -> Unit,
    onStoreNameChange: (String) -> Unit,
    onPurchaseDateChange: (LocalDate) -> Unit,
    onWarrantyDurationChange: (WarrantyDuration) -> Unit,
    onCustomMonthsChange: (String) -> Unit,
    onReminderEnabledChange: (Boolean) -> Unit,
    onBackClick: () -> Unit,
    onSaveClick: () -> Unit
) {
    var showDatePicker by remember { mutableStateOf(false) }

    val datePickerState = rememberDatePickerState(
        initialSelectedDateMillis = uiState.purchaseDate
            ?.atStartOfDay(ZoneOffset.UTC)
            ?.toInstant()
            ?.toEpochMilli()
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Background)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Navy900,
                    RoundedCornerShape(
                        bottomStart = 20.dp,
                        bottomEnd = 20.dp
                    )
                )
                .padding(
                    horizontal = 24.dp,
                    vertical = 24.dp
                ),
            horizontalArrangement = Arrangement.End,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = stringResource(R.string.addedit_title),
                color = Surface,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.width(16.dp))

            Text(
                text = "➜",
                color = Surface,
                fontSize = 24.sp,
                modifier = Modifier.clickable {
                    onBackClick()
                }
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp)
        ) {
            Spacer(modifier = Modifier.height(28.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(120.dp)
                    .background(
                        HeroBackground,
                        RoundedCornerShape(12.dp)
                    )
                    .border(
                        BorderStroke(1.dp, Sand),
                        RoundedCornerShape(12.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "▣",
                        fontSize = 32.sp,
                        color = Brown
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = stringResource(R.string.addedit_receipt),
                        fontSize = 14.sp,
                        color = Brown,
                        fontWeight = FontWeight.Medium
                    )

                    Text(
                        text = stringResource(R.string.addedit_receipt_hint),
                        fontSize = 11.sp,
                        color = Neutral500
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            WarrantyTextField(
                label = stringResource(R.string.addedit_product),
                value = uiState.productName,
                onValueChange = onProductNameChange,
                placeholder = stringResource(R.string.addedit_product_hint)
            )

            Spacer(modifier = Modifier.height(16.dp))

            WarrantyTextField(
                label = stringResource(R.string.addedit_store),
                value = uiState.storeName,
                onValueChange = onStoreNameChange,
                placeholder = stringResource(R.string.addedit_store_hint)
            )

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = stringResource(R.string.addedit_purchase_date),
                fontSize = 14.sp,
                color = Navy900,
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.End
            )

            Spacer(modifier = Modifier.height(8.dp))

            OutlinedButton(
                onClick = { showDatePicker = true },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.outlinedButtonColors(
                    containerColor = Surface
                ),
                border = BorderStroke(1.dp, Neutral200)
            ) {
                Text(
                    text = uiState.purchaseDate?.format(
                        DateTimeFormatter.ofPattern("dd/MM/yyyy")
                    ) ?: stringResource(R.string.addedit_choose_date),
                    color = Navy900,
                    modifier = Modifier.fillMaxWidth(),
                    textAlign = TextAlign.End
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            Text(
                text = stringResource(R.string.addedit_duration),
                fontSize = 14.sp,
                color = Navy900,
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.End
            )

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf(
                    WarrantyDuration.CUSTOM to R.string.addedit_custom,
                    WarrantyDuration.THREE_YEARS to R.string.addedit_three_years,
                    WarrantyDuration.TWO_YEARS to R.string.addedit_two_years,
                    WarrantyDuration.ONE_YEAR to R.string.addedit_one_year
                ).forEach { (duration, labelRes) ->

                    val selected =
                        uiState.warrantyDuration == duration

                    OutlinedButton(
                        onClick = {
                            onWarrantyDurationChange(duration)
                        },
                        modifier = Modifier.weight(1f),
                        contentPadding = PaddingValues(
                            horizontal = 2.dp,
                            vertical = 10.dp
                        ),
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor =
                                if (selected) Navy900 else Surface,
                            contentColor =
                                if (selected) Surface else Navy900
                        ),
                        border = BorderStroke(
                            1.dp,
                            if (selected) Navy900 else Neutral200
                        )
                    ) {
                        Text(
                            text = stringResource(labelRes),
                            fontSize = 12.sp,
                            maxLines = 1
                        )
                    }
                }
            }

            if (uiState.warrantyDuration == WarrantyDuration.CUSTOM) {
                Spacer(modifier = Modifier.height(12.dp))

                WarrantyTextField(
                    label = stringResource(R.string.addedit_months),
                    value = uiState.customMonths,
                    onValueChange = onCustomMonthsChange,
                    placeholder = stringResource(R.string.addedit_months_hint)
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(R.string.addedit_reminder),
                    fontSize = 14.sp,
                    color = Navy900
                )

                Spacer(modifier = Modifier.width(12.dp))

                Switch(
                    checked = uiState.reminderEnabled,
                    onCheckedChange = onReminderEnabledChange,
                    colors = SwitchDefaults.colors(
                        checkedTrackColor = Navy900
                    )
                )
            }

            uiState.errorRes?.let { errorRes ->
                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = stringResource(errorRes),
                    color = StatusExpired,
                    fontSize = 13.sp,
                    modifier = Modifier.fillMaxWidth(),
                    textAlign = TextAlign.End
                )
            }

            Spacer(modifier = Modifier.height(32.dp))

            Button(
                onClick = onSaveClick,
                enabled = !uiState.isSaving,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Navy900
                )
            ) {
                Text(
                    text = stringResource(
                        if (uiState.isSaving)
                            R.string.addedit_saving
                        else
                            R.string.addedit_save
                    ),
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = Surface
                )
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }

    if (showDatePicker) {
        DatePickerDialog(
            onDismissRequest = {
                showDatePicker = false
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        datePickerState.selectedDateMillis?.let {
                            onPurchaseDateChange(
                                Instant.ofEpochMilli(it)
                                    .atZone(ZoneOffset.UTC)
                                    .toLocalDate()
                            )
                        }

                        showDatePicker = false
                    }
                ) {
                    Text(stringResource(R.string.addedit_confirm))
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        showDatePicker = false
                    }
                ) {
                    Text(stringResource(R.string.addedit_cancel))
                }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }
}

@Composable
private fun WarrantyTextField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String
) {
    Column(
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(
            text = label,
            fontSize = 14.sp,
            color = Navy900,
            modifier = Modifier.fillMaxWidth(),
            textAlign = TextAlign.End
        )

        Spacer(modifier = Modifier.height(8.dp))

        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            placeholder = {
                Text(
                    text = placeholder,
                    color = Neutral500,
                    modifier = Modifier.fillMaxWidth(),
                    textAlign = TextAlign.End
                )
            },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            shape = RoundedCornerShape(10.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = Surface,
                unfocusedContainerColor = Surface,
                focusedBorderColor = Navy900,
                unfocusedBorderColor = Neutral200
            )
        )
    }
}