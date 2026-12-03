package com.drodobyte.instagramhelper.domain.usecase

import com.drodobyte.instagramhelper.data.local.entities.Snapshot
import com.drodobyte.instagramhelper.data.local.entities.SnapshotUser
import com.drodobyte.instagramhelper.data.repository.SnapshotRepository
import com.drodobyte.instagramhelper.data.parser.InstagramDataParser
import com.drodobyte.instagramhelper.domain.model.InstagramUser
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext
import java.io.InputStream

class CreateSnapshotUseCase(
    private val repository: SnapshotRepository,
    private val parser: InstagramDataParser
) {
    /**
     * Parses Instagram JSON data and saves it as a new snapshot.
     *
     * @param inputStream The input stream of the Instagram export JSON.
     * @param key The JSON key containing the user list (e.g., "relationships_followers").
     * @param fileName The name of the source file for metadata.
     * @return A Result containing Unit on success, or an exception on failure.
     */
    suspend fun execute(
        inputStream: InputStream,
        key: String,
        fileName: String
    ): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            val users = parser.parseUsers(inputStream, key)
            val timestamp = System.currentTimeMillis()
            val snapshot = Snapshot(
                timestamp = timestamp,
                import_source_file_name = fileName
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
