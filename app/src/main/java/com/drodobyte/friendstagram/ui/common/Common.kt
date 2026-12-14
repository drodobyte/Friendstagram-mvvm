package com.drodobyte.friendstagram.ui.common

import android.content.Intent
import android.net.Uri
import androidx.activity.ComponentActivity
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.RowScope
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.runtime.Composable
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

fun ComponentActivity.requestDirSelection(request: (dir: Uri) -> Unit) =
    registerForActivityResult(ActivityResultContracts.OpenDocumentTree()) { uri ->
        uri?.let {
            contentResolver.takePersistableUriPermission(
                it,
                Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION
            )
            request(it)
        }
    }

val Long.dateLong get() = format("MMM d, yyyy, h:mm a")
val Long.dateShort get() = format("MMM d, yyyy")
val Long.epochDay
    get() = LocalDate.ofInstant(Instant.ofEpochMilli(this), ZoneId.systemDefault()).toEpochDay()

private fun Long.format(pattern: String): String =
    SimpleDateFormat(pattern, Locale.getDefault()).format(Date(this))
