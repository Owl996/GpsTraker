package com.example.gpstraker.main_screen.bottom_nav_bar.ui

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import com.example.gpstraker.main_screen.bottom_nav_bar.data.BottomMenuItem

@Composable
fun BottomMenu(
    selectedItemTitle: String,
    onItemClick: (String) -> Unit
) {

    val items = listOf(
        BottomMenuItem.Home,
        BottomMenuItem.Track,
        BottomMenuItem.Settings,
    )

    NavigationBar(modifier = Modifier.fillMaxWidth()) {

        items.forEach { item ->

            NavigationBarItem(
                selected = selectedItemTitle == item.title,
                onClick = {
                    onItemClick(item.title)
                },
                icon = {
                    Icon(
                        painter = painterResource(item.iconId),
                        contentDescription = null
                    )
                },
                label = {
                    Text(item.title)
                }
            )
        }

    }
}
