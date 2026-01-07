package com.disciplin.app.ui.onboarding

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * Splash Screen with animated logo
 */
@Composable
fun SplashScreen(
    onComplete: () -> Unit
) {
    LaunchedEffect(Unit) {
        delay(2000)
        onComplete()
    }
    
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.primary),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                "🎯",
                fontSize = 80.sp
            )
            Spacer(modifier = Modifier.height(24.dp))
            Text(
                "Discipline",
                style = MaterialTheme.typography.headlineLarge,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                "Focus. Achieve. Grow.",
                style = MaterialTheme.typography.bodyLarge,
                color = Color.White.copy(alpha = 0.8f)
            )
        }
    }
}

/**
 * Onboarding slides
 */
@OptIn(ExperimentalMaterial3Api::class, androidx.compose.foundation.ExperimentalFoundationApi::class)
@Composable
fun OnboardingSlides(
    onComplete: () -> Unit,
    onSkip: () -> Unit
) {
    val pages = listOf(
        OnboardingSlide(
            emoji = "📱",
            title = "Block Distractions",
            description = "Block apps, Shorts, and Reels that steal your focus. Stay in control of your screen time."
        ),
        OnboardingSlide(
            emoji = "⏱️",
            title = "Focus Sessions",
            description = "Start timed focus sessions with customizable profiles. Build discipline one session at a time."
        ),
        OnboardingSlide(
            emoji = "📊",
            title = "Track Progress",
            description = "See your screen time reduction, focus streaks, and achievements. Celebrate your wins!"
        ),
        OnboardingSlide(
            emoji = "👥",
            title = "Focus Together",
            description = "Join focus rooms with friends. Stay accountable and motivated together."
        ),
        OnboardingSlide(
            emoji = "🔒",
            title = "Privacy First",
            description = "All your data stays on your device. We process everything locally—no cloud, no tracking."
        )
    )
    
    val pagerState = rememberPagerState(pageCount = { pages.size })
    val scope = rememberCoroutineScope()
    
    Scaffold { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            // Skip button
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.End
            ) {
                TextButton(onClick = onSkip) {
                    Text("Skip")
                }
            }
            
            // Pager
            HorizontalPager(
                state = pagerState,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) { page ->
                OnboardingPageContent(pages[page])
            }
            
            // Indicators
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.Center
            ) {
                repeat(pages.size) { index ->
                    val selected = pagerState.currentPage == index
                    Box(
                        modifier = Modifier
                            .padding(4.dp)
                            .size(if (selected) 10.dp else 8.dp)
                            .background(
                                if (selected) MaterialTheme.colorScheme.primary
                                else MaterialTheme.colorScheme.outline,
                                shape = MaterialTheme.shapes.small
                            )
                    )
                }
            }
            
            // Navigation buttons
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                if (pagerState.currentPage > 0) {
                    OutlinedButton(
                        onClick = {
                            scope.launch {
                                pagerState.animateScrollToPage(pagerState.currentPage - 1)
                            }
                        }
                    ) {
                        Text("Back")
                    }
                } else {
                    Spacer(modifier = Modifier.width(1.dp))
                }
                
                Button(
                    onClick = {
                        if (pagerState.currentPage < pages.size - 1) {
                            scope.launch {
                                pagerState.animateScrollToPage(pagerState.currentPage + 1)
                            }
                        } else {
                            onComplete()
                        }
                    }
                ) {
                    Text(
                        if (pagerState.currentPage < pages.size - 1) "Next" 
                        else "Get Started"
                    )
                }
            }
        }
    }
}

@Composable
private fun OnboardingPageContent(page: OnboardingSlide) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(page.emoji, fontSize = 80.sp)
        
        Spacer(modifier = Modifier.height(32.dp))
        
        Text(
            page.title,
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center
        )
        
        Spacer(modifier = Modifier.height(16.dp))
        
        Text(
            page.description,
            style = MaterialTheme.typography.bodyLarge,
            textAlign = TextAlign.Center,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

private data class OnboardingSlide(
    val emoji: String,
    val title: String,
    val description: String
)

/**
 * Strict Mode Setup Screen
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StrictModeSetupScreen(
    onComplete: () -> Unit
) {
    var selectedLevel by remember { mutableStateOf(1) }
    var pin by remember { mutableStateOf("") }
    var showPinSetup by remember { mutableStateOf(false) }
    
    val levels = listOf(
        "Normal" to "Apps are blocked but you can exit anytime",
        "Strict" to "Must wait 30 seconds or enter PIN to exit",
        "Hardcore" to "Cannot exit session early, no exceptions",
        "Lockdown" to "Device restricted to allowed apps only"
    )
    
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val strictModeManager = remember { com.disciplin.app.data.StrictModeManager(context) }
    
    // PIN Setup Dialog
    if (showPinSetup) {
        var pinInput by remember { mutableStateOf("") }
        var confirmPin by remember { mutableStateOf("") }
        var isConfirmStep by remember { mutableStateOf(false) }
        var error by remember { mutableStateOf<String?>(null) }
        
        AlertDialog(
            onDismissRequest = { 
                showPinSetup = false 
                pinInput = ""
                confirmPin = ""
                isConfirmStep = false
                error = null
            },
            title = { 
                Text(if (isConfirmStep) "Confirm PIN" else "Set Emergency PIN") 
            },
            text = {
                Column {
                    Text(
                        if (isConfirmStep) "Enter your PIN again to confirm"
                        else "Enter a 4-digit PIN for emergency exit",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    OutlinedTextField(
                        value = if (isConfirmStep) confirmPin else pinInput,
                        onValueChange = { value ->
                            if (value.length <= 4 && value.all { it.isDigit() }) {
                                if (isConfirmStep) confirmPin = value else pinInput = value
                                error = null
                            }
                        },
                        label = { Text("PIN") },
                        placeholder = { Text("••••") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                        visualTransformation = PasswordVisualTransformation(),
                        isError = error != null,
                        supportingText = error?.let { { Text(it, color = MaterialTheme.colorScheme.error) } },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        if (isConfirmStep) {
                            if (confirmPin == pinInput) {
                                scope.launch {
                                    strictModeManager.setPin(pinInput)
                                    pin = pinInput
                                    showPinSetup = false
                                    pinInput = ""
                                    confirmPin = ""
                                    isConfirmStep = false
                                }
                            } else {
                                error = "PINs don't match"
                                confirmPin = ""
                            }
                        } else {
                            if (pinInput.length == 4) {
                                isConfirmStep = true
                            } else {
                                error = "PIN must be 4 digits"
                            }
                        }
                    },
                    enabled = (if (isConfirmStep) confirmPin else pinInput).length == 4
                ) {
                    Text(if (isConfirmStep) "Save" else "Next")
                }
            },
            dismissButton = {
                TextButton(onClick = { 
                    if (isConfirmStep) {
                        isConfirmStep = false
                        confirmPin = ""
                        error = null
                    } else {
                        showPinSetup = false
                        pinInput = ""
                    }
                }) {
                    Text(if (isConfirmStep) "Back" else "Cancel")
                }
            }
        )
    }
    
    Scaffold(
        topBar = {
            TopAppBar(title = { Text("Choose Your Mode") })
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(24.dp)
        ) {
            Text(
                "How strict should blocking be?",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
            
            Spacer(modifier = Modifier.height(8.dp))
            
            Text(
                "You can change this later in settings",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            
            Spacer(modifier = Modifier.height(24.dp))
            
            levels.forEachIndexed { index, (name, description) ->
                Card(
                    onClick = { selectedLevel = index },
                    colors = CardDefaults.cardColors(
                        containerColor = if (selectedLevel == index)
                            MaterialTheme.colorScheme.primaryContainer
                        else MaterialTheme.colorScheme.surface
                    ),
                    modifier = Modifier.padding(vertical = 8.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(
                            selected = selectedLevel == index,
                            onClick = { selectedLevel = index }
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(name, fontWeight = FontWeight.Bold)
                            Text(
                                description,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
            
            if (selectedLevel >= 1) {
                Spacer(modifier = Modifier.height(24.dp))
                
                OutlinedCard(
                    onClick = { showPinSetup = true }
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.Lock, null)
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Set Emergency PIN", fontWeight = FontWeight.Bold)
                            Text(
                                if (pin.isEmpty()) "Recommended for strict modes"
                                else "PIN set: ****",
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                        Icon(Icons.Default.ChevronRight, null)
                    }
                }
            }
            
            Spacer(modifier = Modifier.weight(1f))
            
            Button(
                onClick = onComplete,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Continue")
            }
        }
    }
}





