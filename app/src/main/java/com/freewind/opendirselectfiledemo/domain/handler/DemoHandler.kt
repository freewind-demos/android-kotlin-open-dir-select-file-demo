package com.freewind.opendirselectfiledemo.domain.handler

import android.content.Intent
import android.net.Uri
import com.freewind.opendirselectfiledemo.domain.store.DemoStore
import com.freewind.opendirselectfiledemo.infra.system.DocumentSystemApi

class DemoHandler(
    private val store: DemoStore,
    private val systemApi: DocumentSystemApi,
) {
    fun createPickFileIntent(): Intent = systemApi.buildOpenFileIntent()

    fun onFilePicked(uri: Uri?) {
        if (uri == null) {
            store.setStatus("未选择文件")
            return
        }

        val selectedFile = systemApi.readSelectedFile(uri)
        if (selectedFile == null) {
            store.setStatus("读取文件信息失败")
            return
        }

        store.setSelectedFile(selectedFile)
    }

    fun createOpenDirectoryIntent(): Intent? {
        val selectedFile = store.state.value.selectedFile ?: run {
            store.setStatus("先选文件")
            return null
        }

        return systemApi.buildOpenDirectoryIntent(selectedFile)
    }

    fun onOpenDirectoryLaunched() {
        store.setStatus(
            "已请求系统文件选择器打开目标目录。\n" +
                "若系统支持，会尽量直接落到目标文件；若不支持，至少会落到所在目录。",
        )
    }
}
