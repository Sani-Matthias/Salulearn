package com.example.ui.components

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.catalog.AppCatalog
import com.example.model.CategoryId
import com.example.model.ExperienceLevel
import com.example.ui.theme.DmSansFontFamily
import com.example.ui.theme.LocalSaluPalette
import com.example.ui.theme.SyneFontFamily
import com.example.ui.theme.White
import com.example.viewmodel.OnboardingMode

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CategorySwitcherSheet(
    currentCategoryId: CategoryId,
    onSelectCategory: (CategoryId) -> Unit,
    onDismiss: () -> Unit
) {
    val palette = LocalSaluPalette.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = palette.background,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = "Menü",
                style = MaterialTheme.typography.headlineSmall,
                color = palette.text,
                modifier = Modifier.padding(bottom = 6.dp)
            )
            AppCatalog.categories.forEach { cat ->
                val selected = cat.id == currentCategoryId
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(if (selected) Color(cat.tintHex) else palette.background)
                        .border(
                            width = 2.dp,
                            color = if (selected) Color(cat.colorHex) else palette.border,
                            shape = RoundedCornerShape(16.dp)
                        )
                        .clickable { onSelectCategory(cat.id) }
                        .padding(14.dp)
                        .testTag("category_item_${cat.id.routeKey}"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color(cat.tintHex)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(text = cat.icon, fontSize = 20.sp)
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = cat.label,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 15.sp,
                            color = palette.text
                        )
                        Text(
                            text = cat.description,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 12.sp,
                            color = palette.textMuted
                        )
                    }
                    Text(
                        text = "›",
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        color = palette.textMuted
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AuthModalSheet(
    onDismiss: () -> Unit,
    onLogin: (email: String) -> Unit,
    onGoogleSignIn: () -> Unit,
    onSwitchToRegister: () -> Unit
) {
    val palette = LocalSaluPalette.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var isResetMode by remember { mutableStateOf(false) }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var errorMsg by remember { mutableStateOf<String?>(null) }
    var successMsg by remember { mutableStateOf<String?>(null) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = palette.background,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = if (isResetMode) "Passwort zurücksetzen 🔑" else "Willkommen zurück! 👋",
                style = MaterialTheme.typography.headlineMedium,
                color = palette.text
            )
            Text(
                text = if (isResetMode) "Wir schicken dir einen Reset-Link" else "Melde dich an und lerne weiter",
                style = MaterialTheme.typography.bodyMedium,
                color = palette.textMuted
            )

            errorMsg?.let { msg ->
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(0xFFFFE5E5))
                        .padding(12.dp)
                ) {
                    Text(text = "⚠️ $msg", color = palette.primaryDark, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                }
            }
            successMsg?.let { msg ->
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(0xFFEAFFC4))
                        .padding(12.dp)
                ) {
                    Text(text = "✅ $msg", color = palette.successDark, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                }
            }

            Text(
                text = "E-MAIL",
                fontSize = 12.sp,
                fontWeight = FontWeight.Black,
                color = palette.text,
                letterSpacing = 0.6.sp
            )
            OutlinedTextField(
                value = email,
                onValueChange = { email = it },
                placeholder = { Text("deine@email.de") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = palette.info,
                    unfocusedBorderColor = palette.border,
                    focusedContainerColor = White,
                    unfocusedContainerColor = palette.surface
                ),
                modifier = Modifier.fillMaxWidth().testTag("auth_email_input")
            )

            if (!isResetMode) {
                Text(
                    text = "PASSWORT",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Black,
                    color = palette.text,
                    letterSpacing = 0.6.sp
                )
                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it },
                    placeholder = { Text("••••••••") },
                    singleLine = true,
                    visualTransformation = PasswordVisualTransformation(),
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = palette.info,
                        unfocusedBorderColor = palette.border,
                        focusedContainerColor = White,
                        unfocusedContainerColor = palette.surface
                    ),
                    modifier = Modifier.fillMaxWidth().testTag("auth_password_input")
                )
            }

            Spacer(modifier = Modifier.height(4.dp))

            SaluButton(
                text = if (isResetMode) "Link senden" else "Einloggen",
                onClick = {
                    errorMsg = null
                    successMsg = null
                    if (!email.contains("@") || email.isBlank()) {
                        errorMsg = "Bitte gib eine gültige E-Mail-Adresse ein."
                    } else if (!isResetMode && password.length < 6) {
                        errorMsg = "Passwort muss mindestens 6 Zeichen haben."
                    } else if (isResetMode) {
                        successMsg = "Reset-Link wurde gesendet!"
                    } else {
                        onLogin(email)
                    }
                },
                testTagName = "auth_submit_button"
            )

            if (!isResetMode) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    HorizontalDivider(modifier = Modifier.weight(1f), color = palette.border)
                    Text(text = "oder", color = palette.textMuted, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                    HorizontalDivider(modifier = Modifier.weight(1f), color = palette.border)
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .border(2.dp, palette.border, RoundedCornerShape(16.dp))
                        .background(White)
                        .clickable(onClick = onGoogleSignIn)
                        .padding(14.dp)
                        .testTag("google_signin_button"),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(text = "🌐", fontSize = 18.sp)
                    Spacer(modifier = Modifier.size(10.dp))
                    Text(
                        text = "Mit Google fortfahren",
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 16.sp,
                        color = palette.text
                    )
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            if (!isResetMode) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(text = "Noch kein Konto? ", color = palette.textMuted, fontWeight = FontWeight.SemiBold)
                    TextButton(onClick = onSwitchToRegister) {
                        Text(
                            text = "Registrieren",
                            color = palette.info,
                            fontWeight = FontWeight.Black
                        )
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center
                ) {
                    TextButton(onClick = { isResetMode = true; errorMsg = null; successMsg = null }) {
                        Text(
                            text = "Passwort vergessen?",
                            color = palette.info,
                            fontWeight = FontWeight.Black
                        )
                    }
                }
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center
                ) {
                    TextButton(onClick = { isResetMode = false; errorMsg = null; successMsg = null }) {
                        Text(
                            text = "← Zurück zum Login",
                            color = palette.info,
                            fontWeight = FontWeight.Black
                        )
                    }
                }
            }
        }
    }
}

private enum class WizardStep {
    ACCOUNT,
    EXPERIENCE,
    PATH,
    SOURCE
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OnboardingModalSheet(
    mode: OnboardingMode,
    onDismiss: (() -> Unit)?,
    onRegisterComplete: (email: String, displayName: String, experience: ExperienceLevel, source: String?) -> Unit,
    onCompleteExisting: (experience: ExperienceLevel, source: String?) -> Unit
) {
    val palette = LocalSaluPalette.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    val steps = remember(mode) {
        if (mode == OnboardingMode.REGISTER) {
            listOf(WizardStep.ACCOUNT, WizardStep.EXPERIENCE, WizardStep.PATH, WizardStep.SOURCE)
        } else {
            listOf(WizardStep.EXPERIENCE, WizardStep.PATH, WizardStep.SOURCE)
        }
    }

    var currentStep by remember(mode) { mutableStateOf(steps.first()) }
    var username by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var selectedExp by remember { mutableStateOf<ExperienceLevel?>(null) }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    val stepIdx = steps.indexOf(currentStep)

    ModalBottomSheet(
        onDismissRequest = { if (onDismiss != null && currentStep == WizardStep.ACCOUNT) onDismiss() },
        sheetState = sheetState,
        containerColor = palette.background,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Progress dots
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                steps.forEachIndexed { i, _ ->
                    val dotColor = when {
                        i == stepIdx -> palette.info
                        i < stepIdx -> palette.success
                        else -> palette.border
                    }
                    Box(
                        modifier = Modifier
                            .padding(horizontal = 4.dp)
                            .size(if (i == stepIdx) 10.dp else 8.dp)
                            .clip(CircleShape)
                            .background(dotColor)
                    )
                }
            }

            errorMsg?.let { msg ->
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(0xFFFFE5E5))
                        .padding(12.dp)
                ) {
                    Text(text = "⚠️ $msg", color = palette.primaryDark, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                }
            }

            when (currentStep) {
                WizardStep.ACCOUNT -> {
                    Text(text = "Konto erstellen 🎉", style = MaterialTheme.typography.headlineMedium, color = palette.text)
                    Text(text = "Starte deine Erste-Hilfe-Reise", style = MaterialTheme.typography.bodyMedium, color = palette.textMuted)

                    Text(text = "NUTZERNAME", fontSize = 12.sp, fontWeight = FontWeight.Black, color = palette.text)
                    OutlinedTextField(
                        value = username,
                        onValueChange = { username = it },
                        placeholder = { Text("Dein Nutzername") },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = palette.info,
                            unfocusedBorderColor = palette.border,
                            unfocusedContainerColor = palette.surface
                        ),
                        modifier = Modifier.fillMaxWidth().testTag("onboarding_username_input")
                    )

                    Text(text = "E-MAIL", fontSize = 12.sp, fontWeight = FontWeight.Black, color = palette.text)
                    OutlinedTextField(
                        value = email,
                        onValueChange = { email = it },
                        placeholder = { Text("deine@email.de") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                        shape = RoundedCornerShape(14.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = palette.info,
                            unfocusedBorderColor = palette.border,
                            unfocusedContainerColor = palette.surface
                        ),
                        modifier = Modifier.fillMaxWidth().testTag("onboarding_email_input")
                    )

                    Text(text = "PASSWORT", fontSize = 12.sp, fontWeight = FontWeight.Black, color = palette.text)
                    OutlinedTextField(
                        value = password,
                        onValueChange = { password = it },
                        placeholder = { Text("••••••••") },
                        singleLine = true,
                        visualTransformation = PasswordVisualTransformation(),
                        shape = RoundedCornerShape(14.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = palette.info,
                            unfocusedBorderColor = palette.border,
                            unfocusedContainerColor = palette.surface
                        ),
                        modifier = Modifier.fillMaxWidth().testTag("onboarding_password_input")
                    )

                    Spacer(modifier = Modifier.height(4.dp))
                    SaluButton(
                        text = "Weiter",
                        onClick = {
                            errorMsg = when {
                                username.isBlank() -> "Bitte gib einen Nutzernamen ein."
                                !email.contains("@") || email.isBlank() -> "Bitte gib eine gültige E-Mail ein."
                                password.length < 6 -> "Passwort muss mindestens 6 Zeichen haben."
                                else -> null
                            }
                            if (errorMsg == null) currentStep = WizardStep.EXPERIENCE
                        },
                        testTagName = "onboarding_account_next"
                    )
                }

                WizardStep.EXPERIENCE -> {
                    Text(text = "Deine Erfahrung 🩺", style = MaterialTheme.typography.headlineMedium, color = palette.text)
                    Text(text = "Damit wir den Kurs richtig für dich einstellen", style = MaterialTheme.typography.bodyMedium, color = palette.textMuted)

                    ExperienceLevel.entries.forEach { level ->
                        val selected = selectedExp == level
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .background(if (selected) Color(0xFFE5F7FE) else White)
                                .border(
                                    width = 3.dp,
                                    color = if (selected) palette.info else palette.border,
                                    shape = RoundedCornerShape(16.dp)
                                )
                                .clickable { selectedExp = level; errorMsg = null }
                                .padding(16.dp)
                                .testTag("onboarding_exp_${level.key}"),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Text(text = level.emoji, fontSize = 24.sp)
                            Column {
                                Text(text = level.label, fontWeight = FontWeight.ExtraBold, fontSize = 16.sp, color = palette.text)
                                Text(text = level.desc, fontWeight = FontWeight.SemiBold, fontSize = 13.sp, color = palette.textMuted)
                            }
                        }
                    }

                    SaluButton(
                        text = "Weiter",
                        enabled = selectedExp != null,
                        onClick = {
                            if (selectedExp != null) currentStep = WizardStep.PATH
                        },
                        testTagName = "onboarding_exp_next"
                    )
                }

                WizardStep.PATH -> {
                    Text(text = "Dein Lernpfad 🧭", style = MaterialTheme.typography.headlineMedium, color = palette.text)
                    Text(text = "Wie möchtest du lernen?", style = MaterialTheme.typography.bodyMedium, color = palette.textMuted)

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(16.dp))
                                .border(3.dp, palette.border, RoundedCornerShape(16.dp))
                                .background(White)
                                .clickable { currentStep = WizardStep.SOURCE }
                                .padding(horizontal = 12.dp, vertical = 20.dp)
                                .testTag("onboarding_path_standard"),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(text = "📘", fontSize = 28.sp)
                            Text(text = "Standard", fontWeight = FontWeight.ExtraBold, fontSize = 15.sp, color = palette.text)
                            Text(
                                text = "Der klassische Kurs",
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 12.sp,
                                color = palette.textMuted,
                                textAlign = TextAlign.Center
                            )
                        }

                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .alpha(0.6f)
                                .clip(RoundedCornerShape(16.dp))
                                .border(3.dp, palette.border, RoundedCornerShape(16.dp))
                                .background(palette.surface)
                                .padding(horizontal = 12.dp, vertical = 20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(text = "✨", fontSize = 28.sp)
                            Text(text = "Personalisiert", fontWeight = FontWeight.ExtraBold, fontSize = 15.sp, color = palette.text)
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(20.dp))
                                    .background(palette.surfaceDark)
                                    .padding(horizontal = 8.dp, vertical = 3.dp)
                            ) {
                                Text(
                                    text = "Demnächst",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = palette.textMuted
                                )
                            }
                        }
                    }
                }

                WizardStep.SOURCE -> {
                    Text(
                        text = "Woher kennst du SaluLearn? 👀",
                        fontFamily = SyneFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 24.sp,
                        color = palette.text
                    )
                    Text(
                        text = "Hilf uns zu verstehen, wie du zu uns gefunden hast",
                        fontFamily = DmSansFontFamily,
                        fontSize = 14.sp,
                        color = palette.textMuted
                    )

                    val finishWith: (String?) -> Unit = { source ->
                        val exp = selectedExp ?: ExperienceLevel.NONE
                        if (mode == OnboardingMode.REGISTER) {
                            onRegisterComplete(email, username, exp, source)
                        } else {
                            onCompleteExisting(exp, source)
                        }
                    }

                    val rows = AppCatalog.signupSources.chunked(2)
                    rows.forEach { pair ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            pair.forEach { opt ->
                                Row(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(16.dp))
                                        .border(2.dp, palette.border, RoundedCornerShape(16.dp))
                                        .background(White)
                                        .clickable { finishWith(opt.value) }
                                        .padding(horizontal = 12.dp, vertical = 14.dp)
                                        .testTag("onboarding_source_${opt.value}"),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text(text = opt.emoji, fontSize = 20.sp)
                                    Text(
                                        text = opt.label,
                                        fontFamily = DmSansFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.sp,
                                        color = palette.text
                                    )
                                }
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center
                    ) {
                        TextButton(onClick = { finishWith(null) }) {
                            Text(
                                text = "Überspringen",
                                fontFamily = DmSansFontFamily,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 14.sp,
                                color = palette.textMuted,
                                textDecoration = TextDecoration.Underline
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PushPermissionSheet(
    onResult: (granted: Boolean, isLater: Boolean) -> Unit
) {
    val palette = LocalSaluPalette.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        onResult(granted, false)
    }

    ModalBottomSheet(
        onDismissRequest = { onResult(false, true) },
        sheetState = sheetState,
        containerColor = palette.background,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp)
                .padding(bottom = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(text = "🔥", fontSize = 44.sp)
            Text(
                text = "Willst du deinen Streak schützen?",
                fontFamily = SyneFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 24.sp,
                color = palette.text,
                textAlign = TextAlign.Center
            )
            Text(
                text = "Wir erinnern dich einmal täglich, damit dein Streak nicht abreißt.",
                fontFamily = DmSansFontFamily,
                fontSize = 15.sp,
                color = palette.textMuted,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(6.dp))
            SaluButton(
                text = "Ja, erinnere mich",
                variant = SaluButtonVariant.SUCCESS,
                onClick = {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                        permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                    } else {
                        onResult(true, false)
                    }
                },
                testTagName = "push_permission_yes"
            )
            SaluButton(
                text = "Später",
                variant = SaluButtonVariant.GRAY,
                onClick = { onResult(false, true) },
                testTagName = "push_permission_later"
            )
        }
    }
}
