package com.example.gpstraker.main_screen.settings.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.example.gpstraker.custom_ui.CustomDropDownMenu
import com.example.gpstraker.main_screen.settings.data.ColorPickerData
import com.example.gpstraker.utils.PRIORITY
import com.google.android.gms.location.Priority

@Composable
fun SettingsScreen(
    viewModel: SettingsViewModel = hiltViewModel()
) {

    val optionsUpdateTime = listOf("3000", "5000", "10000")
    val optionsPriority = listOf(
        "PRIORITY_HIGH_ACCURACY",
        "PRIORITY_LOW_POWER",
        "PRIORITY_PASSIVE",
        "PRIORITY_BALANCED_POWER_ACCURACY",
    )
    val optionsTrackLineWidth = listOf("5", "10", "15")
    val optionsTrackLineColor = listOf(
        ColorPickerData(color = Color.Blue),
        ColorPickerData(color = Color.Red),
        ColorPickerData(color = Color.Green),
        ColorPickerData(color = Color.Magenta),
    )

    val selectedUpdateTime = remember {
        mutableStateOf(viewModel.getLocationUpdateInterval())
    }

    val selectedPriority = remember {
        mutableStateOf(viewModel.getPriority())
    }

    val selectedTrackWidth = remember {
        mutableStateOf(viewModel.getTrackLineWidth())
    }

    val colorListState = remember {
        mutableStateOf(optionsTrackLineColor.map { colorPickerData ->
            colorPickerData.copy(
                isChecked =
                    colorPickerData.color.value.toString() == viewModel.getTrackColor()
            )
        })
    }

    Column(
        Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(
            text = "Location update time",
            fontWeight = FontWeight.Bold,
            fontSize = 16.sp,
            color = Color.Black,
        )
        CustomDropDownMenu(
            options = optionsUpdateTime,
            selectedOption = selectedUpdateTime.value
        ) { selectedOption ->
            selectedUpdateTime.value = selectedOption
            viewModel.saveLocationUpdateInterval(selectedOption)
        }
        Spacer(modifier = Modifier.height(10.dp))

        Text(
            text = "Priority",
            fontWeight = FontWeight.Bold,
            fontSize = 16.sp,
            color = Color.Black,
        )
        CustomDropDownMenu(
            options = optionsPriority,
            selectedOption = selectedPriority.value
        ) { selectedOption ->
            selectedPriority.value = selectedOption
            viewModel.savePriority(selectedOption)
        }
        Spacer(modifier = Modifier.height(10.dp))

        Text(
            text = "Track line width",
            fontWeight = FontWeight.Bold,
            fontSize = 16.sp,
            color = Color.Black,
        )
        CustomDropDownMenu(
            options = optionsTrackLineWidth,
            selectedOption = selectedTrackWidth.value,
        ) { selectedOption ->
            selectedTrackWidth.value = selectedOption
            viewModel.saveTrackLineWidth(selectedOption)
        }
        Spacer(modifier = Modifier.height(10.dp))

        Text(
            text = "Track line color",
            fontWeight = FontWeight.Bold,
            fontSize = 16.sp,
            color = Color.Black,
        )
        Spacer(modifier = Modifier.height(16.dp))

        LazyRow(
            modifier = Modifier.fillMaxWidth()
        ) {
            items(colorListState.value) { colorPickerData ->
                ColorPickerItem(colorPickerData) {
                    viewModel.saveColor(colorPickerData.color)
                    colorListState.value = colorListState.value.map {
                        it.copy(
                            isChecked = it.color == colorPickerData.color
                        )
                    }
                }
                Spacer(modifier = Modifier.width(10.dp))

            }
        }
    }
}