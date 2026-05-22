package com.example.gpstraker.main_screen.settings.ui

import android.graphics.drawable.Icon
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.example.gpstraker.R
import com.example.gpstraker.main_screen.settings.data.ColorPickerData


@Composable
fun ColorPickerItem(
    colorPickerData: ColorPickerData,
    onColorSelected: () -> Unit
) {

    Box(
        modifier = Modifier
            .size(48.dp)
            .clip(CircleShape)
            .clickable {
                onColorSelected()
            }
            .background(colorPickerData.color)
            .padding(10.dp),
        contentAlignment = Alignment.Center,
    ) {
        if (colorPickerData.isChecked) {
           androidx.compose.material3.Icon(
               painter = painterResource(R.drawable.ic_selected),
               tint = Color.White,
               contentDescription = null,

           )
        }
    }
}