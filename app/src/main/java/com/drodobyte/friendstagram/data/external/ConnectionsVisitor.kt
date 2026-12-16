package com.drodobyte.friendstagram.data.external

import android.content.Context
import android.net.Uri
import androidx.documentfile.provider.DocumentFile
import java.io.InputStream
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Date
import java.util.Locale

class ConnectionsVisitor(private val context: Context) {

    /**
     * Scans a user-selected directory (via SAF) and its subdirectories.
     */
    suspend fun visit(
        rootUri: Uri,
        dateBasedOnDirName: Boolean = true,
        collect: suspend (followers: InputStream, following: InputStream, date: Long) -> Unit
    ) =
        (DocumentFile.fromTreeUri(context, rootUri)?.let { doc ->
            buildList {
                visit(
                    doc = doc,
                    target = setOf("followers_1.json", "following.json"),
                    result = this
                )
            }.groupBy { it.getLocalDate(dateBasedOnDirName) }
        } ?: emptyMap()
            ).entries.forEach { (date, uris) ->
                uris.windowed(2, 2).forEach {
                    collect(
                        it[0].stream,
                        it[1].stream,
                        date.atStartOfDay().atZone(ZoneId.of("UTC")).toInstant().toEpochMilli()
                    )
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

    private fun DocumentFile.getLocalDate(dateBasedOnDirName: Boolean) = runCatching {
        if (dateBasedOnDirName) {
            var doc = this
            while (!(doc.name ?: "").startsWith("meta-") && parentFile != null) {
                doc = doc.parentFile!!
            }
            LocalDate.parse(
                doc.name?.replace("meta-", "") ?: "",
                DateTimeFormatter.ofPattern("uuuu-MMM-dd-hh-mm-ss", Locale.ENGLISH)
            )
        } else
            Date(lastModified())
                .toInstant()
                .atZone(ZoneId.systemDefault())
                .toLocalDate()
    }.getOrDefault(LocalDate.now())

    private val DocumentFile.stream get() = context.contentResolver.openInputStream(uri)!!
}
