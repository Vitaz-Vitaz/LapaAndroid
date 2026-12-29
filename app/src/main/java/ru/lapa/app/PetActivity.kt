package ru.lapa.app

import android.content.ActivityNotFoundException
import android.content.Intent
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast

class PetActivity : BaseActivity() {
    override val screenLayout = R.layout.screen_pet

    override fun render(data: AppData) {
        val pet = selectedPet(data)
        if (pet == null) { showState(R.string.pet_missing); return }
        findViewById<ImageView>(R.id.detail_image).showPetPhoto(pet)
        findViewById<TextView>(R.id.detail_name).text = pet.name
        findViewById<TextView>(R.id.detail_meta).text = getString(R.string.pet_meta, pet.species, pet.age, pet.size)
        findViewById<TextView>(R.id.detail_tags).text = getString(R.string.pet_summary, pet.sex, pet.city)
        findViewById<TextView>(R.id.detail_description).text = pet.description
        findViewById<TextView>(R.id.detail_character).text = pet.character
        findViewById<TextView>(R.id.detail_health).text = pet.health
        findViewById<TextView>(R.id.detail_shelter).text = getString(R.string.pet_shelter, pet.shelter, pet.address)
        findViewById<Button>(R.id.back).setOnClickListener { finish() }
        val favorite = findViewById<Button>(R.id.toggle_favorite)
        val icon = androidx.core.content.ContextCompat.getDrawable(this, R.drawable.ic_favorite)
        val size = resources.getDimensionPixelSize(R.dimen.icon_size)
        icon?.setBounds(0, 0, size, size)
        favorite.setCompoundDrawablesRelative(icon, null, null, null)
        fun update() {
            favorite.setText(if (pet.id in LocalStore.favorites(this)) R.string.remove_favorite else R.string.add_favorite)
        }
        update()
        favorite.setOnClickListener { LocalStore.toggleFavorite(this, pet.id); update() }
        findViewById<Button>(R.id.share).setOnClickListener { sharePet(pet) }
        findViewById<Button>(R.id.request).setOnClickListener { openScreen(RequestActivity::class.java, pet.id) }
    }

    private fun sharePet(pet: Pet) {
        val text = getString(
            R.string.share_pet,
            pet.name, pet.species, pet.breed, pet.age, pet.city, pet.shelter, pet.address
        )
        val send = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, text)
        }
        try {
            startActivity(Intent.createChooser(send, getString(R.string.share)))
        } catch (_: ActivityNotFoundException) {
            Toast.makeText(this, R.string.share_unavailable, Toast.LENGTH_SHORT).show()
        }
    }
}
