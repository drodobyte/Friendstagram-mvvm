package com.drodobyte.friendstagram.domain.usecase

import android.net.Uri
import com.drodobyte.friendstagram.data.external.ConnectionsVisitor
import com.drodobyte.friendstagram.data.parser.InstagramDataParser
import com.drodobyte.friendstagram.data.repository.InstagramRepository
import com.drodobyte.friendstagram.domain.model.Instagram
import com.drodobyte.friendstagram.domain.model.Instagram.User
import com.drodobyte.friendstagram.domain.model.Instagram.User.Snapshot
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class ImportUseCase(
    private val repo: InstagramRepository,
    private val visitor: ConnectionsVisitor,
    private val parser: InstagramDataParser,
) {

    suspend operator fun invoke(rootDir: Uri) =
        withContext(Dispatchers.IO) {
            runCatching {
                val user = repo.get().me ?: User.New

                buildList {
                    visitor.visit(rootDir) { s1, s2, _ ->
                        val r1 = parser.relationships(s1)
                        val r2 = parser.relationships(s2)
                        val followersNow = r1["followers"]!! + r2["followers"]!!
                        val followingNow = r1["followings"]!! + r2["followings"]!!

                        add(
                            Snapshot(
                                timestamp = System.currentTimeMillis(),
                                user = user.copy(
                                    followers = followersNow,
                                    following = followingNow
                                )
                            )
                        )
                    }
                }.let {
                    repo.replace(Instagram(it))
                }
            }
        }
}
