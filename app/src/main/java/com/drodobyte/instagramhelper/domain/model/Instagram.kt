package com.drodobyte.instagramhelper.domain.model

data class Instagram(val timeline: Timeline) {
    val me get() = latest
    val latest get() = timeline.snapshots.maxBy { it.timestamp }
}
