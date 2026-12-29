package ru.lapa.app

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.RadioGroup
import android.widget.TextView
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView

class CatalogActivity : BaseActivity() {
    override val screenLayout = R.layout.screen_catalog
    override val selectedTab = R.id.nav_catalog
    private var allPets: List<Pet> = emptyList()
    private var query = ""
    private var filter = "all"
    private lateinit var adapter: PetAdapter

    override fun render(data: AppData) {
        allPets = data.pets
        // Открытие страницы избраного
        val favoritesButton = findViewById<Button>(R.id.catalog_favorites)
        val heart = androidx.core.content.ContextCompat.getDrawable(this, R.drawable.ic_favorite)
        val iconSize = resources.getDimensionPixelSize(R.dimen.icon_size)
        heart?.setBounds(0, 0, iconSize, iconSize)
        favoritesButton.setCompoundDrawablesRelative(heart, null, null, null)
        favoritesButton.compoundDrawablePadding = resources.getDimensionPixelSize(R.dimen.small_space)
        favoritesButton.setOnClickListener {
            openScreen(FavoritesActivity::class.java)
        }
        query = restored?.getString("query") ?: ""
        filter = restored?.getString("filter") ?: "all"
        adapter = PetAdapter { openScreen(PetActivity::class.java, it.id) }
        findViewById<RecyclerView>(R.id.pet_list).apply {
            layoutManager = GridLayoutManager(this@CatalogActivity, 2)
            adapter = this@CatalogActivity.adapter
        }
        val field = findViewById<EditText>(R.id.search_field)
        field.setText(query)
        field.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                query = s?.toString().orEmpty()
                refresh()
            }
            override fun afterTextChanged(s: Editable?) {}
        })
        val filters = findViewById<RadioGroup>(R.id.filter_group)
        filters.check(when (filter) {
            "dog" -> R.id.filter_dogs
            "cat" -> R.id.filter_cats
            else -> R.id.filter_all
        })
        filters.setOnCheckedChangeListener { _, checked ->
            filter = when (checked) {
                R.id.filter_dogs -> "dog"
                R.id.filter_cats -> "cat"
                else -> "all"
            }
            refresh()
        }
        refresh()
    }

    private fun refresh() {
        val q = query.trim()
        val filtered = allPets.filter { pet ->
            (filter == "all" || pet.category == filter) &&
                    listOf(pet.name, pet.breed, pet.shelter, pet.city).any { it.contains(q, ignoreCase = true) }
        }
        adapter.submit(filtered)
        findViewById<TextView>(R.id.catalog_count).text = getString(R.string.pet_count, filtered.size)
        findViewById<TextView>(R.id.list_empty).visibility = if (filtered.isEmpty()) View.VISIBLE else View.GONE
    }

    override fun onSaveInstanceState(outState: Bundle) {
        outState.putString("query", if (::adapter.isInitialized) query else restored?.getString("query") ?: "")
        outState.putString("filter", if (::adapter.isInitialized) filter else restored?.getString("filter") ?: "all")
        super.onSaveInstanceState(outState)
    }
}
