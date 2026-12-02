package com.example.ui.settings

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.RangeSlider
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.domain.model.PreferredGender
import com.example.domain.model.SearchPreferences
import com.example.ui.components.GradientPrimaryButton
import com.example.ui.theme.DarkSurface
import com.example.ui.theme.ElectricPurple
import com.example.ui.theme.ElevatedSurface
import com.example.ui.theme.SoftLavender
import com.example.ui.theme.SubtleBorder
import com.example.ui.theme.VibrantOrange
import com.example.ui.theme.WarmSunset
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PreferencesBottomSheet(
    currentPreferences: SearchPreferences,
    onDismiss: () -> Unit,
    onSave: (SearchPreferences) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var minAge by remember(currentPreferences) { mutableIntStateOf(currentPreferences.minAge) }
    var maxAge by remember(currentPreferences) { mutableIntStateOf(currentPreferences.maxAge) }
    var preferredGender by remember(currentPreferences) {
        mutableStateOf(currentPreferences.preferredGender)
    }
    var maxDistance by remember(currentPreferences) {
        mutableIntStateOf(currentPreferences.maxDistanceKm)
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = DarkSurface,
        dragHandle = null
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 22.dp, vertical = 22.dp)
        ) {
            Text(
                text = stringResource(R.string.settings_preferences),
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onSurface,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(22.dp))

            // Preferred Gender selector
            Text(
                text = stringResource(R.string.settings_show_me),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                val genderOptions = listOf(
                    PreferredGender.MALE to stringResource(R.string.pref_gender_male),
                    PreferredGender.FEMALE to stringResource(R.string.pref_gender_female),
                    PreferredGender.ALL to stringResource(R.string.pref_gender_everyone)
                )
                genderOptions.forEach { (option, label) ->
                    val selected = preferredGender == option
                    Surface(
                        onClick = { preferredGender = option },
                        shape = RoundedCornerShape(14.dp),
                        color = if (selected) ElectricPurple else ElevatedSurface,
                        border = BorderStroke(
                            1.dp,
                            if (selected) VibrantOrange else SubtleBorder
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("sheet_pref_${option.code.lowercase()}")
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center,
                            modifier = Modifier.padding(vertical = 10.dp)
                        ) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelLarge,
                                color = if (selected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(22.dp))

            // Age range slider
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(R.string.settings_age_range),
                    style = MaterialTheme.typography.titleMedium
                )
                Text(
                    text = "$minAge - $maxAge سنة",
                    style = MaterialTheme.typography.titleMedium,
                    color = SoftLavender,
                    fontWeight = FontWeight.Bold
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            RangeSlider(
                value = minAge.toFloat()..maxAge.toFloat(),
                onValueChange = { range ->
                    minAge = range.start.roundToInt()
                    maxAge = range.endInclusive.roundToInt()
                },
                valueRange = 18f..80f,
                colors = SliderDefaults.colors(
                    thumbColor = ElectricPurple,
                    activeTrackColor = VibrantOrange,
                    inactiveTrackColor = ElevatedSurface
                )
            )

            Spacer(modifier = Modifier.height(18.dp))

            // Distance slider
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(R.string.settings_distance),
                    style = MaterialTheme.typography.titleMedium
                )
                Text(
                    text = "$maxDistance كم",
                    style = MaterialTheme.typography.titleMedium,
                    color = WarmSunset,
                    fontWeight = FontWeight.Bold
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            Slider(
                value = maxDistance.toFloat(),
                onValueChange = { maxDistance = it.roundToInt() },
                valueRange = 5f..100f,
                colors = SliderDefaults.colors(
                    thumbColor = WarmSunset,
                    activeTrackColor = ElectricPurple,
                    inactiveTrackColor = ElevatedSurface
                )
            )

            Spacer(modifier = Modifier.height(24.dp))

            GradientPrimaryButton(
                text = stringResource(R.string.settings_save),
                onClick = {
                    onSave(
                        SearchPreferences(
                            minAge = minAge,
                            maxAge = maxAge,
                            preferredGender = preferredGender,
                            maxDistanceKm = maxDistance
                        )
                    )
                },
                testTag = "save_preferences_button",
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}
