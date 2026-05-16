package com.freewind.opendirselectfiledemo.domain.models

data class SelectedFile(
    val uriString: String,
    val displayName: String,
    val parentTreeUriString: String?,
    val parentDirectoryName: String?,
)
