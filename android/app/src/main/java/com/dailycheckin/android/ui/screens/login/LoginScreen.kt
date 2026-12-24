package com.dailycheckin.android.ui.screens.login

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.dailycheckin.android.BuildConfig
import com.dailycheckin.android.ui.theme.BrandIndigo
import com.dailycheckin.android.util.formatAppVersionLabel
import com.dailycheckin.android.ui.theme.CoolSilver
import com.dailycheckin.android.ui.theme.CrispSnow
import com.dailycheckin.android.ui.theme.DangerGlassBg
import com.dailycheckin.android.ui.theme.DangerGlassBorder
import com.dailycheckin.android.ui.theme.DeepSlateCanvas
import com.dailycheckin.android.ui.theme.IndigoBright
import com.dailycheckin.android.ui.theme.MidnightSurface
import com.dailycheckin.android.ui.theme.MutedSlate
import com.dailycheckin.android.ui.theme.PureWhite
import com.dailycheckin.android.ui.theme.Rose
import com.dailycheckin.android.ui.theme.SkyCta
import com.dailycheckin.android.ui.theme.SurfaceContainer
import com.dailycheckin.android.ui.theme.SurfaceElevated

@Composable
fun LoginScreen(
    viewModel: LoginViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        ColorOverlayIndigo(),
                        DeepSlateCanvas,
                        DeepSlateCanvas
                    )
                )
            )
            .systemBarsPadding()
            .imePadding()
            .padding(horizontal = 20.dp),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 420.dp)
                .verticalScroll(rememberScrollState()),
            shape = RoundedCornerShape(20.dp),
            color = MidnightSurface.copy(alpha = 0.85f),
            border = BorderStroke(1.dp, SurfaceContainer)
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Brand Icon Mark (Indigo-to-Sky gradient square with Layers icon)
                Box(
                    modifier = Modifier
                        .size(52.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(
                            Brush.linearGradient(
                                colors = listOf(IndigoBright, SkyCta)
                            )
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.Layers,
                        contentDescription = "DailyCheckIn logo",
                        tint = PureWhite,
                        modifier = Modifier.size(28.dp)
                    )
                }

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = "DailyCheckIn",
                        style = MaterialTheme.typography.headlineLarge,
                        color = CrispSnow
                    )
                    Text(
                        text = "Sign in to access your daily execution board",
                        style = MaterialTheme.typography.labelMedium,
                        color = MutedSlate,
                        textAlign = TextAlign.Center
                    )
                }

                if (state.errorMessage != null) {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        color = DangerGlassBg,
                        border = BorderStroke(1.dp, DangerGlassBorder)
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Filled.ErrorOutline,
                                contentDescription = "Error",
                                tint = Rose,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = state.errorMessage.orEmpty(),
                                style = MaterialTheme.typography.labelMedium,
                                color = CrispSnow
                            )
                        }
                    }
                }

                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedTextField(
                        value = state.email,
                        onValueChange = viewModel::onEmailChanged,
                        label = { Text("Email") },
                        placeholder = { Text("demo@dailycheckin.com", color = MutedSlate) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Email,
                            imeAction = ImeAction.Next
                        ),
                        colors = darkInputColors()
                    )

                    OutlinedTextField(
                        value = state.password,
                        onValueChange = viewModel::onPasswordChanged,
                        label = { Text("Password") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        visualTransformation = if (state.isPasswordVisible) {
                            VisualTransformation.None
                        } else {
                            PasswordVisualTransformation()
                        },
                        trailingIcon = {
                            IconButton(onClick = viewModel::onTogglePasswordVisibility) {
                                Icon(
                                    imageVector = if (state.isPasswordVisible) {
                                        Icons.Filled.VisibilityOff
                                    } else {
                                        Icons.Filled.Visibility
                                    },
                                    contentDescription = if (state.isPasswordVisible) {
                                        "Hide password"
                                    } else {
                                        "Show password"
                                    },
                                    tint = MutedSlate
                                )
                            }
                        },
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Password,
                            imeAction = ImeAction.Done
                        ),
                        keyboardActions = KeyboardActions(onDone = { viewModel.signIn() }),
                        colors = darkInputColors()
                    )
                }

                Button(
                    onClick = viewModel::signIn,
                    enabled = !state.isSubmitting,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = BrandIndigo,
                        contentColor = PureWhite
                    )
                ) {
                    if (state.isSubmitting) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            strokeWidth = 2.dp,
                            color = PureWhite
                        )
                    } else {
                        Text(
                            text = "Sign In",
                            style = MaterialTheme.typography.titleSmall
                        )
                    }
                }

                if (BuildConfig.SHOW_DEMO_BUTTON) {
                    Spacer(modifier = Modifier.height(2.dp))
                    OutlinedButton(
                        onClick = viewModel::fillDemoCredentials,
                        enabled = !state.isSubmitting,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, SurfaceElevated),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = SurfaceContainer.copy(alpha = 0.6f),
                            contentColor = CoolSilver
                        )
                    ) {
                        Text(
                            text = "Use Demo Account",
                            style = MaterialTheme.typography.labelMedium
                        )
                    }
                }

                Text(
                    text = formatAppVersionLabel(),
                    style = MaterialTheme.typography.labelMedium,
                    color = MutedSlate,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp)
                )
            }
        }
    }
}

@Composable
private fun ColorOverlayIndigo() = IndigoBright.copy(alpha = 0.16f)

@Composable
private fun darkInputColors() = OutlinedTextFieldDefaults.colors(
    focusedContainerColor = DeepSlateCanvas.copy(alpha = 0.85f),
    unfocusedContainerColor = DeepSlateCanvas.copy(alpha = 0.85f),
    focusedBorderColor = IndigoBright,
    unfocusedBorderColor = SurfaceContainer,
    focusedTextColor = CrispSnow,
    unfocusedTextColor = CrispSnow,
    focusedLabelColor = CoolSilver,
    unfocusedLabelColor = MutedSlate,
    cursorColor = IndigoBright
)
