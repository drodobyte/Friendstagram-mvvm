package com.drodobyte.friendstagram.ui.common

import android.content.Context
import android.net.Uri
import androidx.compose.foundation.layout.RowScope
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.runtime.Composable
import java.io.InputStream
import java.text.SimpleDateFormat
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TopAppBar(
    title: @Composable () -> Unit,
    navigationIcon: @Composable (() -> Unit)? = null,
    actions: @Composable RowScope.() -> Unit = {}
) {
    androidx.compose.material3.TopAppBar(
        title = title,
        navigationIcon = navigationIcon!!,
        actions = actions
    )
}

fun <T> Context.openInputStreams(uri1: Uri, uri2: Uri, opened: (InputStream?, InputStream?) -> T) =
    opened(
        runCatching { contentResolver.openInputStream(uri1) }.getOrNull(),
        runCatching { contentResolver.openInputStream(uri2) }.getOrNull()
    )

val Long.dateLong get() = format("MMM d, yyyy, h:mm a")
val Long.dateShort get() = format("MMM d, yyyy")
val Long.epochDay
    get() = LocalDate.ofInstant(Instant.ofEpochMilli(this), ZoneId.systemDefault()).toEpochDay()

private fun Long.format(pattern: String): String =
    SimpleDateFormat(pattern, Locale.getDefault()).format(Date(this))
