package ru.lapa.app

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.io.IOException

// Вызывается только в фоновом потоке. Имитирует ответ сервера.
object MockRepository {
    fun load(context: Context): AppData {
        Thread.sleep(context.resources.getInteger(R.integer.mock_delay_ms).toLong())
        val raw = context.assets.open("data.json").bufferedReader().use { it.readText() }
        val json = JSONObject(raw)
        if (json.optBoolean("forceError")) throw IOException("Mock error")

        val pets = objects(json.optJSONArray("pets")).map {
            Pet(
                it.getString("id"), it.getString("name"), it.getString("category"),
                it.getString("species"), it.getString("breed"), it.getString("age"),
                it.getString("sex"), it.getString("size"), it.getString("city"),
                it.getString("image"), it.getString("description"), it.getString("character"),
                it.getString("health"), it.getString("shelter"), it.getString("address")
            )
        }
        val profile = json.optJSONObject("profile")?.let {
            UserProfile(it.getString("name"), it.getString("email"), it.getString("phone"), it.getString("city"))
        }
        val tasks = objects(json.optJSONArray("tasks")).map {
            VolunteerTask(it.getString("id"), it.getString("title"), it.getString("meta"))
        }
        val shelters = objects(json.optJSONArray("shelters")).map {
            Shelter(it.getString("title"), it.getString("meta"))
        }
        return AppData(pets, profile, tasks, shelters)
    }

    private fun objects(array: JSONArray?): List<JSONObject> {
        if (array == null) return emptyList()
        return (0 until array.length()).map { array.getJSONObject(it) }
    }
}
