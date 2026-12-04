package com.drodobyte.instagramhelper.domain.model

data class Timeline(val snapshots: Snapshots) {

    data class Snapshot(val timestamp: Long, val user: InstagramUser)

    typealias Snapshots = List<Snapshot>
}
