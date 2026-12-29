package ru.lapa.app

import android.view.View
import android.widget.Button
import android.widget.ImageView

class HomeActivity : BaseActivity() {
    override val screenLayout = R.layout.screen_home
    override val selectedTab = R.id.nav_home

    override fun render(data: AppData) {
        val hero = findViewById<ImageView>(R.id.hero_photo)
        val pet = data.pets.firstOrNull()
        if (pet == null) hero.visibility = View.GONE else hero.showPetPhoto(pet)
        findViewById<Button>(R.id.find_pet).setOnClickListener { openRoot(CatalogActivity::class.java) }
        findViewById<Button>(R.id.open_help).setOnClickListener { openRoot(HelpActivity::class.java) }
        findViewById<Button>(R.id.open_favorites).setOnClickListener { openScreen(FavoritesActivity::class.java) }
    }
}
