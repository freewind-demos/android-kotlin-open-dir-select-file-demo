package com.freewind.opendirselectfiledemo.infra.system

import android.content.Intent
import android.content.Context
import android.net.Uri
import android.os.Build
import android.provider.DocumentsContract
import androidx.documentfile.provider.DocumentFile
import com.freewind.opendirselectfiledemo.domain.models.SelectedFile

interface DocumentSystemApi {
    fun buildOpenFileIntent(): Intent

    fun readSelectedFile(uri: Uri): SelectedFile?

    fun buildOpenDirectoryIntent(selectedFile: SelectedFile): Intent?
}

class AndroidDocumentSystemApi(
    private val contextProvider: () -> Context,
) : DocumentSystemApi {
    override fun buildOpenFileIntent(): Intent =
        Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
            addCategory(Intent.CATEGORY_OPENABLE)
            type = "*/*"
            putExtra(DocumentsContract.EXTRA_PROMPT, "选择文件")
        }

    override fun readSelectedFile(uri: Uri): SelectedFile? {
        val context = contextProvider()
        val documentFile = DocumentFile.fromSingleUri(context, uri) ?: return null
        val parentTreeUri = buildParentTreeUri(uri)
        val parentDirectoryName = parentTreeUri?.let { treeUri ->
            DocumentFile.fromTreeUri(context, treeUri)?.name
        }

        return SelectedFile(
            uriString = uri.toString(),
            displayName = documentFile.name ?: "未命名文件",
            parentTreeUriString = parentTreeUri?.toString(),
            parentDirectoryName = parentDirectoryName,
        )
    }

    override fun buildOpenDirectoryIntent(selectedFile: SelectedFile): Intent? {
        val sourceUri = Uri.parse(selectedFile.uriString)
        val parentTreeUri = selectedFile.parentTreeUriString?.let(Uri::parse) ?: buildParentTreeUri(sourceUri)
        val documentUri = buildDocumentUriForLaunch(sourceUri, parentTreeUri)

        return Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
            addCategory(Intent.CATEGORY_OPENABLE)
            type = "*/*"
            putExtra(DocumentsContract.EXTRA_PROMPT, "已尽量定位到目标文件")
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O && documentUri != null) {
                putExtra(DocumentsContract.EXTRA_INITIAL_URI, documentUri)
            }
        }
    }

    private fun buildDocumentUriForLaunch(sourceUri: Uri, parentTreeUri: Uri?): Uri? {
        val documentId = runCatching { DocumentsContract.getDocumentId(sourceUri) }.getOrNull()
        if (documentId != null && parentTreeUri != null) {
            return runCatching {
                DocumentsContract.buildDocumentUriUsingTree(parentTreeUri, documentId)
            }.getOrElse {
                sourceUri
            }
        }

        return sourceUri.takeIf { documentId != null } ?: parentTreeUri
    }

    private fun buildParentTreeUri(sourceUri: Uri): Uri? {
        val documentId = runCatching { DocumentsContract.getDocumentId(sourceUri) }.getOrNull() ?: return null
        val lastSlashIndex = documentId.lastIndexOf('/')
        if (lastSlashIndex <= 0) return null

        val parentDocumentId = documentId.substring(0, lastSlashIndex)
        return DocumentsContract.buildTreeDocumentUri(sourceUri.authority, parentDocumentId)
    }
}
