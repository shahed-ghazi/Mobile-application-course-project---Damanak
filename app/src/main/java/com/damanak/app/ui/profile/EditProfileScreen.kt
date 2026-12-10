package com.damanak.app.ui.profile

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.damanak.app.R
import com.damanak.app.ui.theme.Background
import com.damanak.app.ui.theme.Brown
import com.damanak.app.ui.theme.HeroBackground
import com.damanak.app.ui.theme.Navy900
import com.damanak.app.ui.theme.Neutral300
import com.damanak.app.ui.theme.StatusExpired
import com.damanak.app.ui.theme.Surface

@Composable
fun EditProfileScreen(
    uiState: EditProfileUiState,
    onNameChange: (String) -> Unit = {},
    onEmailChange: (String) -> Unit = {},
    onBack: () -> Unit = {},
    onSave: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Background)
    ) {
        // Header
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(95.dp)
                .background(
                    Navy900,
                    RoundedCornerShape(
                        bottomStart = 24.dp,
                        bottomEnd = 24.dp
                    )
                )
        ) {
            Column(
                modifier = Modifier.align(Alignment.Center),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = stringResource(R.string.profile_edit_title),
                    fontSize = 21.sp,
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )

                Spacer(Modifier.height(5.dp))

                Text(
                    text = stringResource(R.string.edit_profile_subtitle),
                    fontSize = 11.sp,
                    color = Color.LightGray
                )
            }

            Text(
                text = "→",
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .clickable { onBack() }
                    .padding(20.dp),
                color = Color.White,
                fontSize = 25.sp
            )
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(Modifier.height(25.dp))

            // Profile avatar
            Box(
                modifier = Modifier
                    .size(82.dp)
                    .background(Brown, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = uiState.name.firstOrNull()?.toString()
                        ?: stringResource(R.string.profile_default_initial),
                    color = Color.White,
                    fontSize = 35.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(Modifier.height(9.dp))

            Text(
                text = stringResource(R.string.edit_profile_change_photo),
                fontSize = 12.sp,
                color = Brown
            )

            Spacer(Modifier.height(28.dp))

            InputLabel(stringResource(R.string.auth_label_fullname))

            Spacer(Modifier.height(8.dp))

            OutlinedTextField(
                value = uiState.name,
                onValueChange = onNameChange,
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                textStyle = TextStyle(
                    textAlign = TextAlign.Right,
                    fontSize = 14.sp
                ),
                shape = RoundedCornerShape(14.dp),
                colors = fieldColors()
            )

            Spacer(Modifier.height(22.dp))

            InputLabel(stringResource(R.string.auth_label_email))

            Spacer(Modifier.height(8.dp))

            OutlinedTextField(
                value = uiState.email,
                onValueChange = onEmailChange,
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                textStyle = TextStyle(
                    textAlign = TextAlign.Right,
                    fontSize = 14.sp
                ),
                shape = RoundedCornerShape(14.dp),
                colors = fieldColors()
            )

            if (uiState.error != null) {
                Spacer(Modifier.height(8.dp))
                Text(
                    text = uiState.error,
                    color = StatusExpired,
                    fontSize = 12.sp,
                    modifier = Modifier.fillMaxWidth(),
                    textAlign = TextAlign.Right
                )
            }

            Spacer(Modifier.height(24.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        HeroBackground,
                        RoundedCornerShape(13.dp)
                    )
                    .padding(16.dp)
            ) {
                Text(
                    text = stringResource(R.string.edit_profile_email_notice),
                    color = Brown,
                    fontSize = 12.sp,
                    textAlign = TextAlign.Right,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        Button(
            onClick = onSave,
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    start = 20.dp,
                    end = 20.dp,
                    bottom = 22.dp
                )
                .height(50.dp),
            shape = RoundedCornerShape(30.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = Navy900
            )
        ) {
            Text(
                text = stringResource(R.string.edit_profile_save_changes),
                color = Color.White,
                fontSize = 14.sp
            )
        }
    }
}

@Composable
private fun InputLabel(text: String) {
    Text(
        text = text,
        modifier = Modifier.fillMaxWidth(),
        textAlign = TextAlign.Right,
        fontSize = 12.sp,
        color = Navy900
    )
}

@Composable
private fun fieldColors() =
    OutlinedTextFieldDefaults.colors(
        focusedContainerColor = Surface,
        unfocusedContainerColor = Surface,
        focusedBorderColor = Brown,
        unfocusedBorderColor = Neutral300
    )
