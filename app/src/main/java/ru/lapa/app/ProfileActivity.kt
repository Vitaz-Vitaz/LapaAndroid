package ru.lapa.app

import android.widget.Button
import android.widget.TextView

class ProfileActivity : BaseActivity() {
    override val screenLayout = R.layout.screen_profile
    override val selectedTab = R.id.nav_profile

    override fun render(data: AppData) {
        val user = data.profile
        if (user == null) { showState(R.string.empty); return }
        findViewById<TextView>(R.id.profile_name).text = user.name
        findViewById<TextView>(R.id.profile_email).text = user.email
        findViewById<TextView>(R.id.profile_phone).text = user.phone
        findViewById<TextView>(R.id.profile_city).text = user.city
        findViewById<Button>(R.id.profile_favorites).setOnClickListener { openScreen(FavoritesActivity::class.java) }
    }
}
