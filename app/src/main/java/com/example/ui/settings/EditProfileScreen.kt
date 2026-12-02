package com.example.ui.settings

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AddAPhoto
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteForever
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.domain.model.Gender
import com.example.ui.components.AppPhoto
import com.example.ui.components.ConfirmActionDialog
import com.example.ui.components.GradientPrimaryButton
import com.example.ui.components.OrbitLoadingView
import com.example.ui.theme.CardSurface
import com.example.ui.theme.DarkSurface
import com.example.ui.theme.DeepObsidian
import com.example.ui.theme.ElectricPurple
import com.example.ui.theme.ElevatedSurface
import com.example.ui.theme.SkipCrimson
import com.example.ui.theme.SoftLavender
import com.example.ui.theme.SubtleBorder
import com.example.ui.theme.VibrantOrange
import com.example.ui.theme.WarmSunset
import kotlin.math.roundToInt

@Composable
fun EditProfileScreen(
    viewModel: SettingsViewModel,
    onBack: () -> Unit,
    onAccountDeleted: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val user = uiState.user

    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            viewModel.addPickedPhoto(uri)
        }
    }

    LaunchedEffect(uiState.feedbackMessage) {
        val msg = uiState.feedbackMessage
        if (msg != null) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearFeedback()
        }
    }

    LaunchedEffect(uiState.signedOut) {
        if (uiState.signedOut) {
            viewModel.consumeSignedOut()
            onAccountDeleted()
        }
    }

    Scaffold(
        containerColor = DeepObsidian,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            Surface(
                color = DarkSurface,
                border = BorderStroke(0.5.dp, SubtleBorder)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(horizontal = 8.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("edit_profile_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = stringResource(R.string.reg_btn_back),
                            tint = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = stringResource(R.string.settings_edit_profile),
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    ) { innerPadding ->
        if (user == null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentAlignment = Alignment.Center
            ) {
                OrbitLoadingView()
            }
        } else {
            var name by remember(user.id) { mutableStateOf(user.name) }
            var city by remember(user.id) { mutableStateOf(user.city) }
            var bio by remember(user.id) { mutableStateOf(user.bio) }
            var age by remember(user.id) { mutableIntStateOf(user.age) }
            var gender by remember(user.id) { mutableStateOf(user.gender) }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .imePadding()
                    .navigationBarsPadding()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Photos 2-column section (up to 6 photos)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "صورك الشخصية (${user.photos.size}/6)",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    if (user.photos.size < 6) {
                        Text(
                            text = "+ إضافة",
                            style = MaterialTheme.typography.labelLarge,
                            color = VibrantOrange,
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .clickable {
                                    photoPicker.launch(
                                        PickVisualMediaRequest(
                                            ActivityResultContracts.PickVisualMedia.ImageOnly
                                        )
                                    )
                                }
                                .padding(horizontal = 10.dp, vertical = 6.dp)
                        )
                    }
                }

                // 2-column manual grid inside scrollable Column
                val slots: List<String?> = buildList {
                    addAll(user.photos)
                    if (user.photos.size < 6) add(null)
                }
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    slots.chunked(2).forEach { rowItems ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            rowItems.forEach { photoRef ->
                                if (photoRef != null) {
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .aspectRatio(0.86f)
                                            .clip(RoundedCornerShape(18.dp))
                                            .background(CardSurface)
                                    ) {
                                        AppPhoto(
                                            photoRef = photoRef,
                                            contentDescription = "صورة شخصية",
                                            modifier = Modifier.fillMaxSize()
                                        )
                                        IconButton(
                                            onClick = { viewModel.removePhoto(photoRef) },
                                            modifier = Modifier
                                                .align(Alignment.TopEnd)
                                                .padding(6.dp)
                                                .size(34.dp)
                                                .clip(CircleShape)
                                                .background(Color.Black.copy(alpha = 0.68f))
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.Close,
                                                contentDescription = "حذف الصورة",
                                                tint = Color.White,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                    }
                                } else {
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .aspectRatio(0.86f)
                                            .clip(RoundedCornerShape(18.dp))
                                            .border(
                                                1.5.dp,
                                                ElectricPurple.copy(alpha = 0.7f),
                                                RoundedCornerShape(18.dp)
                                            )
                                            .background(ElevatedSurface)
                                            .clickable {
                                                photoPicker.launch(
                                                    PickVisualMediaRequest(
                                                        ActivityResultContracts.PickVisualMedia.ImageOnly
                                                    )
                                                )
                                            }
                                            .testTag("edit_profile_add_photo_tile"),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                            Icon(
                                                imageVector = Icons.Rounded.AddAPhoto,
                                                contentDescription = stringResource(R.string.settings_add_photo),
                                                tint = WarmSunset,
                                                modifier = Modifier.size(32.dp)
                                            )
                                            Spacer(modifier = Modifier.height(8.dp))
                                            Text(
                                                text = stringResource(R.string.settings_add_photo),
                                                style = MaterialTheme.typography.labelMedium,
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                        }
                                    }
                                }
                            }
                            if (rowItems.size == 1) {
                                Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }

                // Name input
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it.take(30) },
                    label = { Text("الاسم") },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    colors = editFieldColors(),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("edit_profile_name_input")
                )

                // Gender toggle
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    val genders = listOf(
                        Gender.MALE to stringResource(R.string.gender_male),
                        Gender.FEMALE to stringResource(R.string.gender_female)
                    )
                    genders.forEach { (option, label) ->
                        val selected = gender == option
                        Surface(
                            onClick = { gender = option },
                            shape = RoundedCornerShape(14.dp),
                            color = if (selected) ElectricPurple else DarkSurface,
                            border = BorderStroke(
                                1.dp,
                                if (selected) VibrantOrange else SubtleBorder
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = if (selected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }

                // Age slider
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = DarkSurface),
                    border = BorderStroke(1.dp, SubtleBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("العمر", style = MaterialTheme.typography.titleSmall)
                            Text(
                                text = "$age سنة",
                                style = MaterialTheme.typography.titleSmall,
                                color = VibrantOrange,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Slider(
                            value = age.toFloat(),
                            onValueChange = { age = it.roundToInt() },
                            valueRange = 18f..75f,
                            colors = SliderDefaults.colors(
                                thumbColor = VibrantOrange,
                                activeTrackColor = ElectricPurple,
                                inactiveTrackColor = ElevatedSurface
                            )
                        )
                    }
                }

                // City input
                OutlinedTextField(
                    value = city,
                    onValueChange = { city = it.take(30) },
                    label = { Text("المدينة") },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    colors = editFieldColors(),
                    modifier = Modifier.fillMaxWidth()
                )

                // Bio input
                OutlinedTextField(
                    value = bio,
                    onValueChange = { bio = it.take(240) },
                    label = { Text("نبذة عني") },
                    minLines = 3,
                    maxLines = 5,
                    supportingText = { Text("${bio.length}/240") },
                    shape = RoundedCornerShape(16.dp),
                    colors = editFieldColors(),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("edit_profile_bio_input")
                )

                // Save CTA
                GradientPrimaryButton(
                    text = stringResource(R.string.settings_save),
                    onClick = {
                        viewModel.saveProfileEdits(
                            name = name,
                            age = age,
                            gender = gender,
                            bio = bio,
                            city = city,
                            photos = user.photos,
                            onSaved = onBack
                        )
                    },
                    testTag = "edit_profile_save_button",
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(6.dp))

                // Delete Account button
                OutlinedButton(
                    onClick = { viewModel.setDeleteAccountDialogVisible(true) },
                    shape = RoundedCornerShape(18.dp),
                    border = BorderStroke(1.2.dp, SkipCrimson.copy(alpha = 0.7f)),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = SkipCrimson),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 52.dp)
                        .testTag("delete_account_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.DeleteForever,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = stringResource(R.string.settings_delete_account),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))
            }
        }
    }

    if (uiState.showDeleteAccountDialog) {
        ConfirmActionDialog(
            title = stringResource(R.string.delete_account_dialog_title),
            message = stringResource(R.string.delete_account_dialog_message),
            confirmText = stringResource(R.string.action_confirm_delete),
            onDismiss = { viewModel.setDeleteAccountDialogVisible(false) },
            onConfirm = viewModel::confirmDeleteAccount
        )
    }
}

@Composable
private fun editFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = ElectricPurple,
    unfocusedBorderColor = SubtleBorder,
    focusedContainerColor = CardSurface,
    unfocusedContainerColor = DarkSurface,
    focusedLabelColor = SoftLavender,
    unfocusedLabelColor = MaterialTheme.colorScheme.onSurfaceVariant,
    cursorColor = VibrantOrange
)
