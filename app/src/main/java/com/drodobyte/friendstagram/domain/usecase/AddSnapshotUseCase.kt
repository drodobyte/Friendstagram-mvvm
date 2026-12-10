package com.drodobyte.friendstagram.domain.usecase

import com.drodobyte.friendstagram.data.parser.InstagramDataParser
import com.drodobyte.friendstagram.data.repository.InstagramRepository
import com.drodobyte.friendstagram.domain.model.Instagram
import com.drodobyte.friendstagram.domain.model.Instagram.User
import com.drodobyte.friendstagram.domain.model.Instagram.User.Timeline
import com.drodobyte.friendstagram.domain.model.Instagram.User.Timeline.Snapshot
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.InputStream

class AddSnapshotUseCase(
    private val repo: InstagramRepository,
    private val parser: InstagramDataParser,
) {
    /**
     * Parses Instagram JSON data and saves it as a new snapshot.
     *
     * @param stream1 JSON content .
     * @param stream2 JSON content .
     * @return A Result containing Unit on success, or an exception on failure.
     */
    suspend operator fun invoke(stream1: InputStream, stream2: InputStream) =
        withContext(Dispatchers.IO) {
            runCatching {
                val relationships1 = parser.relationships(stream1)
                val relationships2 = parser.relationships(stream2)
                val followersNow = relationships1["followers"]!! + relationships2["followers"]!!
                val followingNow = relationships1["followings"]!! + relationships2["followings"]!!

                val instagram = repo.get()
                val me = instagram.me ?: User.New

                val changed =
                    me.let { it.following != followingNow || it.followers != followersNow }

                if (changed) {
                    val newSnapshot = Snapshot(
                        timestamp = System.currentTimeMillis(),
                        user = me.copy(
                            followers = followersNow,
                            following = followingNow
                        )
                    )
                    repo.replace(
                        Instagram(
                            Timeline(
                                buildList {
                                    add(newSnapshot)
                                    addAll(instagram.timeline.snapshots)
                                }
                            )
                        ))
                }
            }
        }
}
