package com.freewind.opendirselectfiledemo

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import android.util.Log
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.freewind.opendirselectfiledemo.domain.handler.DemoHandler
import com.freewind.opendirselectfiledemo.domain.store.DemoState
import com.freewind.opendirselectfiledemo.domain.store.DemoStore
import com.freewind.opendirselectfiledemo.infra.system.AndroidDocumentSystemApi

class MainActivity : ComponentActivity() {
    companion object {
        private const val TAG = "OpenDirSelectDemo"
    }
    private val store = DemoStore()
    private val handler by lazy {
        DemoHandler(
            store = store,
            systemApi = AndroidDocumentSystemApi(contextProvider = { this }),
        )
    }

    private val pickFileLauncher =
        registerForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
            Log.d(TAG, "pickFile result uri=$uri")
            handler.onFilePicked(uri)
        }

    private val openDirectoryLauncher =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            val state by store.state.collectAsState()

            Surface(
                modifier = Modifier.fillMaxSize(),
                color = MaterialTheme.colorScheme.background,
            ) {
                DemoScreen(
                    state = state,
                    onPickFile = {
                        Log.d(TAG, "launch OpenDocument")
                        pickFileLauncher.launch(arrayOf("*/*"))
                    },
                    onOpenDirectory = {
                        val intent = handler.createOpenDirectoryIntent() ?: return@DemoScreen
                        Log.d(TAG, "launch openDirectory intent=$intent")
                        handler.onOpenDirectoryLaunched()
                        openDirectoryLauncher.launch(intent)
                    },
                )
            }
        }
    }
}

@Composable
private fun DemoScreen(
    state: DemoState,
    onPickFile: () -> Unit,
    onOpenDirectory: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
    ) {
        Text(
            text = "文件定位 Demo",
            style = MaterialTheme.typography.headlineMedium,
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = state.statusText,
            style = MaterialTheme.typography.bodyLarge,
        )
        Spacer(modifier = Modifier.height(24.dp))
        Button(
            onClick = onPickFile,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text("选择文件")
        }
        Spacer(modifier = Modifier.height(12.dp))
        Button(
            onClick = onOpenDirectory,
            modifier = Modifier.fillMaxWidth(),
            enabled = state.selectedFile != null,
        ) {
            Text("打开目录并定位文件，并选择文件")
        }
    }
}
