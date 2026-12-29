package ru.lapa.app

import android.view.View
import android.widget.Button
import android.widget.TextView
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView

class FavoritesActivity : BaseActivity() {
    override val screenLayout = R.layout.screen_favorites
    private var pets: List<Pet> = emptyList()
    private lateinit var adapter: PetAdapter

    override fun render(data: AppData) {
        pets = data.pets
        adapter = PetAdapter { openScreen(PetActivity::class.java, it.id) }
        findViewById<RecyclerView>(R.id.pet_list).apply {
            layoutManager = GridLayoutManager(this@FavoritesActivity, 2)
            adapter = this@FavoritesActivity.adapter
        }
        findViewById<Button>(R.id.back).setOnClickListener { finish() }
        findViewById<Button>(R.id.find_more).setOnClickListener { openRoot(CatalogActivity::class.java) }
        refresh()
    }

    override fun onResume() {
        super.onResume()
        if (::adapter.isInitialized) refresh()
    }

    private fun refresh() {
        val ids = LocalStore.favorites(this)
        val items = pets.filter { it.id in ids }
        adapter.submit(items)
        findViewById<TextView>(R.id.list_empty).visibility = if (items.isEmpty()) View.VISIBLE else View.GONE
    }
}
