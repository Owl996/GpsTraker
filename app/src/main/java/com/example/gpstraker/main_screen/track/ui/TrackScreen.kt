package com.example.gpstraker.main_screen.track.ui

import androidx.compose.foundation.layout.Box
import com.example.gpstraker.main_screen.track.ui.TrackViewModel
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.example.gpstraker.R
import com.example.gpstraker.custom_ui.DialogType
import com.example.gpstraker.custom_ui.TrackDialog
import com.example.gpstraker.main_screen.track.data.TrackData

@Composable
fun TrackScreen(
    viewModel: TrackViewModel = hiltViewModel(),
    onTrackClick:(TrackData) -> Unit
) {
    val trackList = viewModel.trackList.collectAsState(initial = emptyList())
    val showDialog = remember {
        mutableStateOf(false)
    }

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center,
    ){
        LazyColumn(
            Modifier
                .fillMaxSize()
                .padding(8.dp)
        ) {
            items(trackList.value){ trackItem ->
                TrackItemUi(
                    trackItem,
                    onDeleteClick = {
                        showDialog.value = true
                        viewModel.trackToDelete = trackItem
                    },
                    onItemClick = {
                        onTrackClick(trackItem)
                    }
                )
                Spacer(modifier = Modifier.height(5.dp))
            }
        }
        if (trackList.value.isEmpty()){
            Text(
                text = stringResource(R.string.empty_track_list)
            )
        }
        TrackDialog(
            title = stringResource(R.string.delete_dialog_title),
            showDialog = showDialog.value,
            dialogType = DialogType.DELETE,
            onDismiss = {showDialog.value = false},
            onConfirm = {
                viewModel.deleteTrack()
                showDialog.value = false
            }
        )
    }

}