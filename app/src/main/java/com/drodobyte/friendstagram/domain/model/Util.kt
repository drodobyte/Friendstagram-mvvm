package com.drodobyte.friendstagram.domain.model

internal fun User.isEqual(other: Any?): Boolean {
    if (this === other) return true
    if (other !is User) return false

    if (id != other.id) return false
    if (name != other.name) return false

    return true
}

internal val User.hashCode : Int
    get() {
        var result = id.hashCode()
        result = 31 * result + name.hashCode()
        return result
    }
