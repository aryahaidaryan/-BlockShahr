package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.screens.BlockShahrRoot
import com.example.ui.viewmodel.BlockShahrViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val blockShahrViewModel: BlockShahrViewModel = viewModel()
            BlockShahrRoot(viewModel = blockShahrViewModel)
        }
    }
}
