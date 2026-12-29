package ru.lapa.app

import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.LinearLayout
import android.widget.RadioGroup
import android.widget.TextView
import android.widget.Toast

class HelpActivity : BaseActivity() {
    override val screenLayout = R.layout.screen_help
    override val selectedTab = R.id.nav_help
    private var data: AppData? = null
    private var sheltersSelected = false

    override fun render(data: AppData) {
        this.data = data
        sheltersSelected = restored?.getBoolean("shelters") ?: false
        val tabs = findViewById<RadioGroup>(R.id.help_tabs)
        tabs.check(if (sheltersSelected) R.id.shelters_tab else R.id.tasks_tab)
        tabs.setOnCheckedChangeListener { _, checked ->
            sheltersSelected = checked == R.id.shelters_tab
            refresh()
        }
        refresh()
    }

    private fun refresh() {
        val loaded = data ?: return
        val items = findViewById<LinearLayout>(R.id.help_items)
        items.removeAllViews()
        findViewById<TextView>(R.id.help_heading).setText(if (sheltersSelected) R.string.near_shelters else R.string.active_tasks)
        if (sheltersSelected) {
            loaded.shelters.forEach { shelter ->
                addItem(items, shelter.title, shelter.meta, null)
            }
        } else {
            loaded.tasks.forEach { task ->
                addItem(items, task.title, task.meta, task.id)
            }
        }
        if (items.childCount == 0) {
            items.addView(TextView(this).apply {
                setText(R.string.empty)
                setTextAppearance(R.style.LapaBody)
            })
        }
    }

    private fun addItem(parent: LinearLayout, title: String, meta: String, taskId: String?) {
        val row = layoutInflater.inflate(R.layout.item_help, parent, false)
        row.findViewById<TextView>(R.id.help_item_title).text = title
        row.findViewById<TextView>(R.id.help_item_meta).text = meta
        val button = row.findViewById<Button>(R.id.help_item_action)
        if (taskId == null) button.visibility = View.GONE
        else {
            button.setText(if (taskId in LocalStore.signedTasks(this)) R.string.cancel_sign_up else R.string.sign_up)
            button.setOnClickListener {
                LocalStore.toggleTask(this, taskId)
                if (taskId in LocalStore.signedTasks(this)) Toast.makeText(this, R.string.signed_up, Toast.LENGTH_SHORT).show()
                refresh()
            }
        }
        parent.addView(row)
    }

    override fun onSaveInstanceState(outState: Bundle) {
        outState.putBoolean("shelters", if (data == null) restored?.getBoolean("shelters") ?: false else sheltersSelected)
        super.onSaveInstanceState(outState)
    }
}
