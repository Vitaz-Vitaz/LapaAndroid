package ru.lapa.app

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.FrameLayout
import android.widget.ProgressBar
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.bottomnavigation.BottomNavigationView

// Общие загрузка, ошибка, повтор и нижнее меню для всех восьми экранов.
abstract class BaseActivity : AppCompatActivity() {
    protected abstract val screenLayout: Int
    protected open val selectedTab: Int = 0
    protected var restored: Bundle? = null
    private var worker: Thread? = null

    private lateinit var container: FrameLayout
    private lateinit var state: View
    private lateinit var progress: ProgressBar
    private lateinit var message: TextView
    private lateinit var retry: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        restored = savedInstanceState
        setContentView(R.layout.activity_base)
        container = findViewById(R.id.screen_content)
        state = findViewById(R.id.state_panel)
        progress = findViewById(R.id.progress)
        message = findViewById(R.id.state_text)
        retry = findViewById(R.id.retry)
        setupNavigation()
        retry.setOnClickListener { loadData() }
        loadData()
    }

    private fun setupNavigation() {
        val nav = findViewById<BottomNavigationView>(R.id.bottom_nav)
        if (selectedTab == 0) {
            nav.visibility = View.GONE
            return
        }
        nav.selectedItemId = selectedTab
        nav.setOnItemSelectedListener { item ->
            if (item.itemId == selectedTab) return@setOnItemSelectedListener true
            val target = when (item.itemId) {
                R.id.nav_home -> HomeActivity::class.java
                R.id.nav_catalog -> CatalogActivity::class.java
                R.id.nav_help -> HelpActivity::class.java
                R.id.nav_profile -> ProfileActivity::class.java
                else -> return@setOnItemSelectedListener false
            }
            openRoot(target)
            false
        }
    }

    private fun loadData() {
        worker?.interrupt()
        state.visibility = View.VISIBLE
        container.visibility = View.GONE
        progress.visibility = View.VISIBLE
        message.setText(R.string.loading)
        retry.visibility = View.GONE

        // Thread.sleep находится на отдельном потоке, UI не блокируется.
        worker = Thread {
            try {
                val data = MockRepository.load(applicationContext)
                if (Thread.currentThread().isInterrupted) return@Thread
                runOnUiThread {
                    if (isDestroyed || isFinishing) return@runOnUiThread
                    container.removeAllViews()
                    layoutInflater.inflate(screenLayout, container, true)
                    state.visibility = View.GONE
                    container.visibility = View.VISIBLE
                    render(data)
                }
            } catch (_: InterruptedException) {
                // Activity закрыта или пересоздана после поворота.
            } catch (_: Exception) {
                runOnUiThread {
                    if (!isDestroyed && !isFinishing) showState(R.string.load_error, true)
                }
            }
        }.also { it.start() }
    }

    protected abstract fun render(data: AppData)

    protected fun showState(textId: Int, canRetry: Boolean = false) {
        container.visibility = View.GONE
        state.visibility = View.VISIBLE
        progress.visibility = View.GONE
        message.setText(textId)
        retry.visibility = if (canRetry) View.VISIBLE else View.GONE
    }

    protected fun openScreen(target: Class<out AppCompatActivity>, petId: String? = null) {
        val extras = Bundle()
        if (petId != null) extras.putString(KEY_PET_ID, petId)
        startActivity(Intent(this, target).putExtras(extras))
    }

    protected fun openRoot(target: Class<out AppCompatActivity>) {
        startActivity(Intent(this, target).addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP))
    }

    protected fun selectedPet(data: AppData): Pet? {
        val id = intent.extras?.getString(KEY_PET_ID)
        return data.pets.find { it.id == id }
    }

    override fun onDestroy() {
        worker?.interrupt()
        super.onDestroy()
    }

    companion object {
        const val KEY_PET_ID = "pet_id"
    }
}
