package com.example.ui.registration

import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AddAPhoto
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Female
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Male
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.RangeSlider
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.data.local.DatabaseSeeder
import com.example.domain.model.Gender
import com.example.domain.model.PreferredGender
import com.example.ui.components.AppPhoto
import com.example.ui.components.GradientPrimaryButton
import com.example.ui.components.OrbitLoadingView
import com.example.ui.theme.CardSurface
import com.example.ui.theme.DarkSurface
import com.example.ui.theme.DeepObsidian
import com.example.ui.theme.ElectricPurple
import com.example.ui.theme.ElevatedSurface
import com.example.ui.theme.SoftLavender
import com.example.ui.theme.SubtleBorder
import com.example.ui.theme.VibrantOrange
import com.example.ui.theme.WarmSunset
import kotlin.math.roundToInt

@Composable
fun RegistrationScreen(
    viewModel: RegistrationViewModel,
    onBackToAuth: () -> Unit,
    onRegistrationFinished: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(uiState.registrationComplete) {
        if (uiState.registrationComplete) {
            onRegistrationFinished()
        }
    }

    BackHandler {
        if (!viewModel.previousStep()) {
            onBackToAuth()
        }
    }

    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            viewModel.addPickedPhoto(uri)
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(
                        ElectricPurple.copy(alpha = 0.2f),
                        DeepObsidian,
                        DeepObsidian
                    )
                )
            )
            .systemBarsPadding()
            .imePadding()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 560.dp)
                .align(Alignment.Center)
                .padding(horizontal = 20.dp, vertical = 12.dp)
        ) {
            // Top bar with Back and Step counter
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                IconButton(
                    onClick = {
                        if (!viewModel.previousStep()) {
                            onBackToAuth()
                        }
                    },
                    modifier = Modifier.testTag("reg_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = stringResource(R.string.reg_btn_back),
                        tint = MaterialTheme.colorScheme.onBackground
                    )
                }

                Text(
                    text = "الخطوة ${uiState.step + 1} من ${uiState.totalSteps}",
                    style = MaterialTheme.typography.titleSmall,
                    color = SoftLavender
                )

                Spacer(modifier = Modifier.size(48.dp))
            }

            Spacer(modifier = Modifier.height(8.dp))

            LinearProgressIndicator(
                progress = { (uiState.step + 1).toFloat() / uiState.totalSteps.toFloat() },
                color = VibrantOrange,
                trackColor = ElevatedSurface,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(3.dp))
            )

            Spacer(modifier = Modifier.height(24.dp))

            // Animated Step Body
            Box(modifier = Modifier.weight(1f)) {
                AnimatedContent(
                    targetState = uiState.step,
                    transitionSpec = {
                        if (targetState > initialState) {
                            (slideInHorizontally { -it / 3 } + fadeIn()) togetherWith
                                (slideOutHorizontally { it / 3 } + fadeOut())
                        } else {
                            (slideInHorizontally { it / 3 } + fadeIn()) togetherWith
                                (slideOutHorizontally { -it / 3 } + fadeOut())
                        }
                    },
                    label = "registration_step_transition"
                ) { step ->
                    when (step) {
                        0 -> StepGender(
                            selected = uiState.gender,
                            onSelect = viewModel::selectGender
                        )
                        1 -> StepPreferredGender(
                            selected = uiState.preferredGender,
                            onSelect = viewModel::selectPreferredGender
                        )
                        2 -> StepAgeAndRange(
                            age = uiState.age,
                            prefMinAge = uiState.prefMinAge,
                            prefMaxAge = uiState.prefMaxAge,
                            maxDistanceKm = uiState.maxDistanceKm,
                            onAgeChange = viewModel::updateAge,
                            onAgeRangeChange = viewModel::updatePreferredAgeRange,
                            onDistanceChange = viewModel::updateMaxDistance
                        )
                        3 -> StepNameAndBio(
                            name = uiState.name,
                            city = uiState.city,
                            bio = uiState.bio,
                            nameError = uiState.nameError,
                            onNameChange = viewModel::updateName,
                            onCityChange = viewModel::updateCity,
                            onBioChange = viewModel::updateBio
                        )
                        4 -> StepPhotos(
                            photos = uiState.photos,
                            onPickPhoto = {
                                photoPicker.launch(
                                    PickVisualMediaRequest(
                                        ActivityResultContracts.PickVisualMedia.ImageOnly
                                    )
                                )
                            },
                            onAddPreset = viewModel::addPresetPhoto,
                            onRemovePhoto = viewModel::removePhoto
                        )
                        else -> StepReview(uiState = uiState)
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Bottom Navigation Buttons
            if (uiState.isSubmitting) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    OrbitLoadingView(size = 56.dp)
                }
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    if (uiState.step > 0) {
                        OutlinedButton(
                            onClick = { viewModel.previousStep() },
                            shape = RoundedCornerShape(18.dp),
                            border = BorderStroke(1.dp, SubtleBorder),
                            modifier = Modifier
                                .weight(0.4f)
                                .heightIn(min = 52.dp)
                        ) {
                            Text(
                                text = stringResource(R.string.reg_btn_back),
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }

                    val isFinal = uiState.step == uiState.totalSteps - 1
                    GradientPrimaryButton(
                        text = if (isFinal) {
                            stringResource(R.string.reg_btn_done)
                        } else {
                            stringResource(R.string.reg_btn_next)
                        },
                        onClick = {
                            if (isFinal) viewModel.completeRegistration() else viewModel.nextStep()
                        },
                        testTag = if (isFinal) "reg_done_button" else "reg_next_button",
                        modifier = Modifier.weight(if (uiState.step > 0) 0.6f else 1f)
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
        }
    }
}

@Composable
private fun StepGender(
    selected: Gender,
    onSelect: (Gender) -> Unit
) {
    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = stringResource(R.string.reg_step_gender_title),
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.onBackground,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "اختر الجنس الذي سيظهر في ملفك الشخصي",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(36.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            SelectableOptionCard(
                label = stringResource(R.string.gender_male),
                icon = Icons.Rounded.Male,
                selected = selected == Gender.MALE,
                onClick = { onSelect(Gender.MALE) },
                modifier = Modifier
                    .weight(1f)
                    .height(170.dp)
                    .testTag("gender_male_card")
            )
            SelectableOptionCard(
                label = stringResource(R.string.gender_female),
                icon = Icons.Rounded.Female,
                selected = selected == Gender.FEMALE,
                onClick = { onSelect(Gender.FEMALE) },
                modifier = Modifier
                    .weight(1f)
                    .height(170.dp)
                    .testTag("gender_female_card")
            )
        }
    }
}

@Composable
private fun StepPreferredGender(
    selected: PreferredGender,
    onSelect: (PreferredGender) -> Unit
) {
    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = stringResource(R.string.reg_step_pref_title),
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.onBackground,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "يمكنك تعديل هذا الخيار لاحقاً من تفضيلات البحث",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(28.dp))

        Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
            SelectableRowOptionCard(
                label = stringResource(R.string.pref_gender_male),
                icon = Icons.Rounded.Male,
                selected = selected == PreferredGender.MALE,
                onClick = { onSelect(PreferredGender.MALE) },
                testTag = "pref_male_card"
            )
            SelectableRowOptionCard(
                label = stringResource(R.string.pref_gender_female),
                icon = Icons.Rounded.Female,
                selected = selected == PreferredGender.FEMALE,
                onClick = { onSelect(PreferredGender.FEMALE) },
                testTag = "pref_female_card"
            )
            SelectableRowOptionCard(
                label = stringResource(R.string.pref_gender_everyone),
                icon = Icons.Rounded.Groups,
                selected = selected == PreferredGender.ALL,
                onClick = { onSelect(PreferredGender.ALL) },
                testTag = "pref_all_card"
            )
        }
    }
}

@Composable
private fun StepAgeAndRange(
    age: Int,
    prefMinAge: Int,
    prefMaxAge: Int,
    maxDistanceKm: Int,
    onAgeChange: (Int) -> Unit,
    onAgeRangeChange: (Int, Int) -> Unit,
    onDistanceChange: (Int) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = stringResource(R.string.reg_step_age_title),
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.onBackground,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(24.dp))

        // Age card
        Card(
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(containerColor = DarkSurface),
            border = BorderStroke(1.dp, SubtleBorder),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("عمرك الحالي", style = MaterialTheme.typography.titleMedium)
                    Text(
                        text = "$age سنة",
                        style = MaterialTheme.typography.headlineSmall,
                        color = VibrantOrange,
                        fontWeight = FontWeight.Bold
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                Slider(
                    value = age.toFloat(),
                    onValueChange = { onAgeChange(it.roundToInt()) },
                    valueRange = 18f..75f,
                    colors = SliderDefaults.colors(
                        thumbColor = VibrantOrange,
                        activeTrackColor = ElectricPurple,
                        inactiveTrackColor = ElevatedSurface
                    )
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Preferred Age Range card
        Card(
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(containerColor = DarkSurface),
            border = BorderStroke(1.dp, SubtleBorder),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        stringResource(R.string.settings_age_range),
                        style = MaterialTheme.typography.titleMedium
                    )
                    Text(
                        text = "$prefMinAge - $prefMaxAge",
                        style = MaterialTheme.typography.titleLarge,
                        color = SoftLavender,
                        fontWeight = FontWeight.Bold
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                RangeSlider(
                    value = prefMinAge.toFloat()..prefMaxAge.toFloat(),
                    onValueChange = { range ->
                        onAgeRangeChange(range.start.roundToInt(), range.endInclusive.roundToInt())
                    },
                    valueRange = 18f..80f,
                    colors = SliderDefaults.colors(
                        thumbColor = ElectricPurple,
                        activeTrackColor = VibrantOrange,
                        inactiveTrackColor = ElevatedSurface
                    )
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Distance card
        Card(
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(containerColor = DarkSurface),
            border = BorderStroke(1.dp, SubtleBorder),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        stringResource(R.string.settings_distance),
                        style = MaterialTheme.typography.titleMedium
                    )
                    Text(
                        text = "$maxDistanceKm كم",
                        style = MaterialTheme.typography.titleLarge,
                        color = WarmSunset,
                        fontWeight = FontWeight.Bold
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                Slider(
                    value = maxDistanceKm.toFloat(),
                    onValueChange = { onDistanceChange(it.roundToInt()) },
                    valueRange = 5f..100f,
                    colors = SliderDefaults.colors(
                        thumbColor = WarmSunset,
                        activeTrackColor = ElectricPurple,
                        inactiveTrackColor = ElevatedSurface
                    )
                )
            }
        }
    }
}

@Composable
private fun StepNameAndBio(
    name: String,
    city: String,
    bio: String,
    nameError: Boolean,
    onNameChange: (String) -> Unit,
    onCityChange: (String) -> Unit,
    onBioChange: (String) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = stringResource(R.string.reg_step_name_title),
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.onBackground,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "أضف اسمك ومدينتك ونبذة قصيرة تعرّف الآخرين بك",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(24.dp))

        OutlinedTextField(
            value = name,
            onValueChange = onNameChange,
            label = { Text("الاسم الأول") },
            singleLine = true,
            isError = nameError,
            supportingText = {
                Text(
                    text = if (nameError) "يرجى إدخال اسم من حرفين على الأقل" else "${name.length}/30"
                )
            },
            leadingIcon = {
                Icon(Icons.Rounded.Person, contentDescription = null, tint = SoftLavender)
            },
            shape = RoundedCornerShape(16.dp),
            colors = regFieldColors(),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("reg_name_input")
        )

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedTextField(
            value = city,
            onValueChange = onCityChange,
            label = { Text("المدينة") },
            singleLine = true,
            leadingIcon = {
                Icon(Icons.Rounded.LocationOn, contentDescription = null, tint = WarmSunset)
            },
            shape = RoundedCornerShape(16.dp),
            colors = regFieldColors(),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("reg_city_input")
        )

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedTextField(
            value = bio,
            onValueChange = onBioChange,
            label = { Text("نبذة عنك (اختياري)") },
            minLines = 3,
            maxLines = 5,
            supportingText = { Text("${bio.length}/240") },
            shape = RoundedCornerShape(16.dp),
            colors = regFieldColors(),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("reg_bio_input")
        )
    }
}

@Composable
private fun StepPhotos(
    photos: List<String>,
    onPickPhoto: () -> Unit,
    onAddPreset: (String) -> Unit,
    onRemovePhoto: (String) -> Unit
) {
    val presetGallery = listOf(
        DatabaseSeeder.DRAWABLE_OMAR,
        DatabaseSeeder.DRAWABLE_LAYLA,
        DatabaseSeeder.DRAWABLE_SARA,
        DatabaseSeeder.DRAWABLE_TARIQ
    )

    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = stringResource(R.string.reg_step_photos_title),
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.onBackground,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = "يمكنك إضافة حتى 6 صور (${photos.size}/6) من جهازك أو اختيار صورة جاهزة",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(16.dp))

        LazyVerticalGrid(
            columns = GridCells.Fixed(3),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
        ) {
            items(photos) { photoRef ->
                Box(
                    modifier = Modifier
                        .aspectRatio(0.8f)
                        .clip(RoundedCornerShape(16.dp))
                        .background(CardSurface)
                ) {
                    AppPhoto(
                        photoRef = photoRef,
                        contentDescription = "صورة شخصية",
                        modifier = Modifier.fillMaxSize()
                    )
                    IconButton(
                        onClick = { onRemovePhoto(photoRef) },
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(4.dp)
                            .size(32.dp)
                            .clip(CircleShape)
                            .background(Color.Black.copy(alpha = 0.65f))
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "حذف الصورة",
                            tint = Color.White,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }

            if (photos.size < 6) {
                item {
                    Box(
                        modifier = Modifier
                            .aspectRatio(0.8f)
                            .clip(RoundedCornerShape(16.dp))
                            .border(
                                width = 1.5.dp,
                                color = ElectricPurple.copy(alpha = 0.7f),
                                shape = RoundedCornerShape(16.dp)
                            )
                            .background(ElevatedSurface)
                            .clickable(onClick = onPickPhoto)
                            .testTag("reg_add_photo_tile"),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(
                                imageVector = Icons.Rounded.AddAPhoto,
                                contentDescription = stringResource(R.string.settings_add_photo),
                                tint = WarmSunset,
                                modifier = Modifier.size(28.dp)
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "من الجهاز",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))
        Text(
            text = "أو اختر صورة رمزية جاهزة:",
            style = MaterialTheme.typography.labelMedium,
            color = SoftLavender,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(8.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            presetGallery.forEach { preset ->
                val chosen = preset in photos
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .aspectRatio(1f)
                        .clip(RoundedCornerShape(14.dp))
                        .border(
                            width = if (chosen) 2.dp else 1.dp,
                            color = if (chosen) VibrantOrange else SubtleBorder,
                            shape = RoundedCornerShape(14.dp)
                        )
                        .clickable { onAddPreset(preset) }
                ) {
                    AppPhoto(
                        photoRef = preset,
                        contentDescription = "صورة جاهزة",
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }
        }
    }
}

@Composable
private fun StepReview(uiState: RegistrationUiState) {
    val genderText = if (uiState.gender == Gender.MALE) {
        stringResource(R.string.gender_male)
    } else {
        stringResource(R.string.gender_female)
    }
    val prefText = when (uiState.preferredGender) {
        PreferredGender.MALE -> stringResource(R.string.pref_gender_male)
        PreferredGender.FEMALE -> stringResource(R.string.pref_gender_female)
        PreferredGender.ALL -> stringResource(R.string.pref_gender_everyone)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = stringResource(R.string.reg_step_review_title),
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.onBackground,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(20.dp))

        Card(
            shape = RoundedCornerShape(26.dp),
            colors = CardDefaults.cardColors(containerColor = DarkSurface),
            border = BorderStroke(1.dp, SubtleBorder),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    AppPhoto(
                        photoRef = uiState.photos.firstOrNull().orEmpty(),
                        contentDescription = uiState.name,
                        modifier = Modifier
                            .size(76.dp)
                            .clip(CircleShape)
                    )
                    Spacer(modifier = Modifier.width(16.dp))
                    Column {
                        Text(
                            text = "${uiState.name.ifBlank { "مستخدم وصل" }}، ${uiState.age}",
                            style = MaterialTheme.typography.headlineSmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "${uiState.city} • $genderText",
                            style = MaterialTheme.typography.bodyMedium,
                            color = SoftLavender
                        )
                    }
                }

                Spacer(modifier = Modifier.height(18.dp))

                ReviewRow(label = "البريد الإلكتروني", value = uiState.email)
                ReviewRow(label = "التعرف على", value = prefText)
                ReviewRow(label = "نطاق العمر المفضل", value = "${uiState.prefMinAge} - ${uiState.prefMaxAge} سنة")
                ReviewRow(label = "المسافة", value = "حتى ${uiState.maxDistanceKm} كم")
                ReviewRow(label = "عدد الصور", value = "${uiState.photos.size} صور")
                if (uiState.bio.isNotBlank()) {
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = uiState.bio,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
private fun ReviewRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

@Composable
private fun SelectableOptionCard(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val borderBrush = if (selected) {
        Brush.linearGradient(listOf(ElectricPurple, VibrantOrange))
    } else {
        Brush.linearGradient(listOf(SubtleBorder, SubtleBorder))
    }
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(24.dp),
        color = if (selected) ElectricPurple.copy(alpha = 0.22f) else DarkSurface,
        border = BorderStroke(if (selected) 2.dp else 1.dp, borderBrush),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (selected) WarmSunset else SoftLavender,
                modifier = Modifier.size(46.dp)
            )
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
private fun SelectableRowOptionCard(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    onClick: () -> Unit,
    testTag: String
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(20.dp),
        color = if (selected) ElectricPurple.copy(alpha = 0.22f) else DarkSurface,
        border = BorderStroke(
            width = if (selected) 2.dp else 1.dp,
            color = if (selected) VibrantOrange else SubtleBorder
        ),
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 68.dp)
            .testTag(testTag)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = if (selected) WarmSunset else SoftLavender,
                    modifier = Modifier.size(28.dp)
                )
                Spacer(modifier = Modifier.width(14.dp))
                Text(
                    text = label,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
            if (selected) {
                Box(
                    modifier = Modifier
                        .size(26.dp)
                        .clip(CircleShape)
                        .background(VibrantOrange),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Check,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun regFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = ElectricPurple,
    unfocusedBorderColor = SubtleBorder,
    focusedContainerColor = CardSurface,
    unfocusedContainerColor = DarkSurface,
    focusedLabelColor = SoftLavender,
    unfocusedLabelColor = MaterialTheme.colorScheme.onSurfaceVariant,
    cursorColor = VibrantOrange
)
