package ru.lapa.app

import android.content.Context

// Самое простое локальное хранилище: два набора идентификаторов.
object LocalStore {
    private const val PREFS = "lapa"
    private const val FAVORITES = "favorites"
    private const val TASKS = "volunteer_tasks"

    private fun getSet(context: Context, key: String): Set<String> =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .getStringSet(key, emptySet())?.toSet() ?: emptySet()

    private fun toggle(context: Context, key: String, id: String) {
        val ids = getSet(context, key).toMutableSet()
        if (!ids.add(id)) ids.remove(id)
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit().putStringSet(key, ids).apply()
    }

    fun favorites(context: Context): Set<String> = getSet(context, FAVORITES)
    fun toggleFavorite(context: Context, id: String) = toggle(context, FAVORITES, id)
    fun signedTasks(context: Context): Set<String> = getSet(context, TASKS)
    fun toggleTask(context: Context, id: String) = toggle(context, TASKS, id)
}
