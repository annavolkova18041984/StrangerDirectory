package com.example.strangerdirectory

data class Comment(
    val id: String = "",
    val userId: String = "",
    val userName: String = "Агент",
    val userAvatar: String = "",
    val text: String = "",
    val timestamp: Long = 0L
)

internal fun mergeComments(local: List<Comment>, remote: List<Comment>): List<Comment> {
    val localIds = local.mapTo(mutableSetOf()) { it.id }

    // В старых версиях локальная и облачная копии получали разные ID.
    val legacyKeys = local.filter { it.id.startsWith("local_") }
        .mapTo(mutableSetOf()) { it.legacyKey() }
    val remoteOnly = remote.filterNot { comment ->
        comment.id in localIds || legacyKeys.remove(comment.legacyKey())
    }

    return (local + remoteOnly).sortedByDescending { it.timestamp }
}

private data class LegacyCommentKey(val userId: String, val text: String, val timestamp: Long)

private fun Comment.legacyKey() = LegacyCommentKey(userId, text, timestamp)
