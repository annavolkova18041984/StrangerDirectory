package com.example.strangerdirectory

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

object LocalDataManager {
    private const val PREFS_NAME = "stranger_directory_prefs"
    private const val KEY_FAVORITES = "local_favorites"
    private const val KEY_COMMENTS = "local_comments"
    private const val KEY_USER_NAME = "local_user_name"
    private const val KEY_USER_AVATAR = "local_user_avatar"
    private const val KEY_MUSIC_ENABLED = "music_enabled"
    private const val KEY_BEST_QUIZ_SCORE = "best_quiz_score"

    fun isMusicEnabled(context: Context): Boolean =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getBoolean(KEY_MUSIC_ENABLED, true)

    fun setMusicEnabled(context: Context, enabled: Boolean) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit().putBoolean(KEY_MUSIC_ENABLED, enabled).apply()
    }

    fun getBestQuizScore(context: Context): Int? =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getInt(KEY_BEST_QUIZ_SCORE, -1).takeIf { it >= 0 }

    fun recordQuizScore(context: Context, score: Int): Int {
        val best = getBestQuizScore(context)
        if (best != null && score <= best) return best

        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit().putInt(KEY_BEST_QUIZ_SCORE, score).apply()
        return score
    }

    fun isFavorite(context: Context, entityId: Int): Boolean {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val set = prefs.getStringSet(KEY_FAVORITES, emptySet()) ?: emptySet()
        return set.contains(entityId.toString())
    }

    fun setFavorite(context: Context, entityId: Int, isFav: Boolean) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val set = prefs.getStringSet(KEY_FAVORITES, emptySet())?.toMutableSet() ?: mutableSetOf()
        if (isFav) {
            set.add(entityId.toString())
        } else {
            set.remove(entityId.toString())
        }
        prefs.edit().putStringSet(KEY_FAVORITES, set).apply()
    }

    fun getFavoriteIds(context: Context): Set<Int> {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val set = prefs.getStringSet(KEY_FAVORITES, emptySet()) ?: emptySet()
        return set.mapNotNull { it.toIntOrNull() }.toSet()
    }

    fun getComments(context: Context, entityId: Int): List<Comment> {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val jsonStr = prefs.getString("${KEY_COMMENTS}_$entityId", "[]") ?: "[]"
        val list = mutableListOf<Comment>()
        try {
            val array = JSONArray(jsonStr)
            for (i in 0 until array.length()) {
                val obj = array.getJSONObject(i)
                list.add(
                    Comment(
                        id = obj.optString("id"),
                        userId = obj.optString("userId"),
                        userName = obj.optString("userName", "Агент"),
                        userAvatar = obj.optString("userAvatar", ""),
                        text = obj.optString("text", ""),
                        timestamp = obj.optLong("timestamp", 0L)
                    )
                )
            }
        } catch (_: Exception) {}
        return list
    }

    fun addComment(context: Context, entityId: Int, comment: Comment) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val current = getComments(context, entityId).toMutableList()
        current.removeAll { it.id == comment.id }
        current.add(0, comment)
        val array = JSONArray()
        for (c in current) {
            val obj = JSONObject().apply {
                put("id", c.id)
                put("userId", c.userId)
                put("userName", c.userName)
                put("userAvatar", c.userAvatar)
                put("text", c.text)
                put("timestamp", c.timestamp)
            }
            array.put(obj)
        }
        prefs.edit().putString("${KEY_COMMENTS}_$entityId", array.toString()).apply()
    }

    fun saveProfile(context: Context, name: String, avatar: String) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit()
            .putString(KEY_USER_NAME, name)
            .putString(KEY_USER_AVATAR, avatar)
            .apply()
    }

    fun getProfileName(context: Context, fallback: String): String {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        return prefs.getString(KEY_USER_NAME, null)?.takeIf { it.isNotBlank() } ?: fallback
    }

    fun getProfileAvatar(context: Context): String {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        return prefs.getString(KEY_USER_AVATAR, "") ?: ""
    }
}
