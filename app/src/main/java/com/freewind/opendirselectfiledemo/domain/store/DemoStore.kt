package com.freewind.opendirselectfiledemo.domain.store

import com.freewind.opendirselectfiledemo.domain.models.SelectedFile
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class DemoState(
    val selectedFile: SelectedFile? = null,
    val statusText: String = "先点“选择文件”",
)

class DemoStore {
    private val mutableState = MutableStateFlow(DemoState())

    val state: StateFlow<DemoState> = mutableState.asStateFlow()

    fun setSelectedFile(selectedFile: SelectedFile) {
        mutableState.update {
            it.copy(
                selectedFile = selectedFile,
                statusText = buildString {
                    append("已选文件：")
                    append(selectedFile.displayName)
                    selectedFile.parentDirectoryName?.let { parentName ->
                        append("\n所在目录：")
                        append(parentName)
                    }
                },
            )
        }
    }

    fun setStatus(statusText: String) {
        mutableState.update { it.copy(statusText = statusText) }
    }
}
