package com.shoppy.kmp.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Snackbar
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import com.shoppy.kmp.ui.components.ControlBar
import com.shoppy.kmp.ui.components.Orb
import com.shoppy.kmp.ui.components.OrbState
import com.shoppy.kmp.ui.components.PixelCanvas
import com.shoppy.kmp.ui.components.ProductsCarousel
import com.shoppy.kmp.ui.components.ResponseText
import com.shoppy.kmp.ui.components.UserTranscriptText
import com.shoppy.kmp.viewmodel.ShoppyViewModel

@Composable
fun ShoppyAssistantScreen(
    isDarkMode: Boolean,
    onThemeToggle: () -> Unit,
    viewModel: ShoppyViewModel = viewModel()
) {
    val context = LocalContext.current
    val uiState by viewModel.uiState.collectAsState()

    var hasAudioPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.RECORD_AUDIO
            ) == PackageManager.PERMISSION_GRANTED
        )
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        hasAudioPermission = isGranted
        if (isGranted) {
            viewModel.startConversation(context)
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Animated pixel background
        PixelCanvas(
            vadScore = uiState.vadScore,
            isActive = uiState.isConversationActive
        )

        // Main content
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Theme toggle
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                contentAlignment = Alignment.TopEnd
            ) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.7f))
                        .clickable(
                            indication = null,
                            interactionSource = remember { MutableInteractionSource() }
                        ) { onThemeToggle() },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (isDarkMode) Icons.Default.LightMode else Icons.Default.DarkMode,
                        contentDescription = if (isDarkMode) "Switch to light mode" else "Switch to dark mode",
                        tint = MaterialTheme.colorScheme.onSurface
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // AI Response text with typewriter effect
            ResponseText(
                text = uiState.agentResponse,
                isTyping = uiState.orbState == OrbState.SPEAKING,
                modifier = Modifier.padding(horizontal = 16.dp)
            )

            Spacer(modifier = Modifier.height(16.dp))

            // User transcript
            UserTranscriptText(
                text = uiState.userTranscript,
                modifier = Modifier.padding(horizontal = 16.dp)
            )

            Spacer(modifier = Modifier.weight(0.3f))

            // Voice Orb
            Column(
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Orb(
                    state = uiState.orbState,
                    vadScore = uiState.vadScore,
                    onClick = {
                        if (!uiState.isConversationActive) {
                            if (hasAudioPermission) {
                                viewModel.startConversation(context)
                            } else {
                                permissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                            }
                        }
                    }
                )

                Spacer(modifier = Modifier.height(12.dp))

                // Status text
                Text(
                    text = when (uiState.orbState) {
                        OrbState.IDLE -> "Tap to start"
                        OrbState.CONNECTING -> "Connecting..."
                        OrbState.LISTENING -> "Listening..."
                        OrbState.SPEAKING -> "Speaking..."
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f)
                )
            }

            Spacer(modifier = Modifier.weight(0.2f))

            // Products Carousel
            if (uiState.products.isNotEmpty()) {
                ProductsCarousel(
                    products = uiState.products,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(280.dp)
                )

                Spacer(modifier = Modifier.height(16.dp))
            }

            Spacer(modifier = Modifier.weight(0.1f))

            // Control Bar
            ControlBar(
                isMuted = uiState.isMuted,
                isConversationActive = uiState.isConversationActive,
                onMuteToggle = { viewModel.toggleMute() },
                onEndConversation = { viewModel.endConversation() }
            )

            Spacer(modifier = Modifier.height(24.dp))
        }

        // Error Snackbar
        uiState.error?.let { error ->
            Snackbar(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(16.dp),
                action = {
                    TextButton(onClick = { viewModel.clearError() }) {
                        Text("Dismiss")
                    }
                },
                containerColor = MaterialTheme.colorScheme.error,
                contentColor = MaterialTheme.colorScheme.onError
            ) {
                Text(text = error)
            }
        }
    }
}
