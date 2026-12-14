package com.drodobyte.friendstagram.data.external

import android.content.Context
import android.net.Uri
import androidx.documentfile.provider.DocumentFile
import java.io.InputStream
import java.time.LocalDate
import java.time.ZoneId

class ConnectionsVisitor(private val context: Context) {

    /**
     * Scans a user-selected directory (via SAF) and its subdirectories.
     */
    suspend fun visit(
        rootUri: Uri,
        collect: suspend (followers: InputStream, following: InputStream, date: LocalDate) -> Unit
    ) =
        (DocumentFile.fromTreeUri(context, rootUri)?.let { doc ->
            buildList {
                visit(
                    doc = doc,
                    target = setOf("followers_1.json", "following.json"),
                    result = this
                )
            }.groupBy { it.localDate }
        } ?: emptyMap()
            ).entries.forEach { (date, uris) ->
                uris.windowed(2, 2).forEach {
                    collect(it[0].stream, it[1].stream, date)
                }
            }


    private fun visit(
        doc: DocumentFile,
        target: Set<String>,
        result: MutableList<DocumentFile>
    ) {
        if (doc.isFile && doc.name in target)
            result.add(doc)

        if (doc.isDirectory)
            doc.listFiles().forEach {
                visit(it, target, result)
            }
    }

    private val DocumentFile.localDate
        get() = runCatching {
            java.util.Date(lastModified())
                .toInstant()
                .atZone(ZoneId.systemDefault())
                .toLocalDate()
        }.getOrDefault(LocalDate.now())

    private val DocumentFile.stream get() = context.contentResolver.openInputStream(uri)!!
}
