package com.drodobyte.instagramhelper.domain.usecase

import android.content.Context
import android.net.Uri
import com.drodobyte.instagramhelper.data.local.entities.Snapshot
import com.drodobyte.instagramhelper.data.local.entities.SnapshotUser
import com.drodobyte.instagramhelper.data.parser.InstagramDataParser
import com.drodobyte.instagramhelper.data.repository.SnapshotRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class CreateSnapshotUseCase(
    private val repository: SnapshotRepository,
    private val parser: InstagramDataParser,
    private val context: Context
) {
    /**
     * Parses Instagram JSON data and saves it as a new snapshot.
     *
     * @param uri The Uri of the Instagram export JSON.
     * @return A Result containing Unit on success, or an exception on failure.
     */
    suspend operator fun invoke(uri: Uri) = withContext(Dispatchers.IO) {
        try {
            val inputStream = context.contentResolver.openInputStream(uri)!!
            val users = parser.parseUsers(inputStream, "relationships_followers")
            val timestamp = System.currentTimeMillis()
            val snapshot = Snapshot(
                timestamp = timestamp,
                import_source_file_name = uri.path!!
            )

            // Note: In a real implementation, we'd need to ensure the snapshot_id
            // is correctly assigned to SnapshotUser. For now, we follow the
            // existing repository contract.
            val snapshotUsers = users.map {
                SnapshotUser(
                    snapshot_id = 0, // This will be updated by the repository implementation or Room
                    user_handle = it.username,
                    user_id = it.userId
                )
            }

            repository.saveSnapshot(snapshot, snapshotUsers)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
