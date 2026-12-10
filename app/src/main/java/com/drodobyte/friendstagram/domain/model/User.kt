package com.drodobyte.friendstagram.domain.model

open class User(
    open val id: Id,
    open val name: String,
) {
    override fun equals(other: Any?) = isEqual(other)
    override fun hashCode() = hashCode
}
