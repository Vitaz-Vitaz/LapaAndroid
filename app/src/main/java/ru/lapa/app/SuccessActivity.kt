package ru.lapa.app

import android.widget.Button
import android.widget.TextView

class SuccessActivity : BaseActivity() {
    override val screenLayout = R.layout.screen_success

    override fun render(data: AppData) {
        val pet = selectedPet(data)
        if (pet == null) { showState(R.string.pet_missing); return }
        findViewById<TextView>(R.id.success_text).text = getString(R.string.success_subtitle, pet.shelter)
        findViewById<TextView>(R.id.success_pet).text =
            getString(R.string.pet_shelter, pet.name, pet.shelter) + "\n" + getString(R.string.status)
        findViewById<TextView>(R.id.step3).text = getString(R.string.step3, pet.name)
        findViewById<Button>(R.id.return_catalog).setOnClickListener {
            openRoot(CatalogActivity::class.java); finish()
        }
        findViewById<Button>(R.id.return_home).setOnClickListener {
            openRoot(HomeActivity::class.java); finish()
        }
    }
}
