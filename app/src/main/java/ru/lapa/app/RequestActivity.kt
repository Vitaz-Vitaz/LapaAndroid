package ru.lapa.app

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast

class RequestActivity : BaseActivity() {
    override val screenLayout = R.layout.screen_request
    private var name: EditText? = null
    private var phone: EditText? = null
    private var comment: EditText? = null

    override fun render(data: AppData) {
        val pet = selectedPet(data)
        if (pet == null) { showState(R.string.pet_missing); return }
        findViewById<TextView>(R.id.request_pet).text = getString(R.string.pet_shelter, pet.name, pet.shelter)
        val nameField = findViewById<EditText>(R.id.name_input)
        val phoneField = findViewById<EditText>(R.id.phone_input)
        val commentField = findViewById<EditText>(R.id.comment_input)
        name = nameField
        phone = phoneField
        comment = commentField
        nameField.setText(restored?.getString("name") ?: data.profile?.name.orEmpty())
        phoneField.setText(restored?.getString("phone") ?: data.profile?.phone.orEmpty())
        commentField.setText(restored?.getString("comment").orEmpty())
        findViewById<Button>(R.id.back).setOnClickListener { finish() }
        findViewById<Button>(R.id.send_request).setOnClickListener {
            val digits = phoneField.text.toString().filter { it.isDigit() }
            when {
                nameField.text.toString().isBlank() -> {
                    nameField.error = getString(R.string.name_error)
                    nameField.requestFocus()
                }
                digits.length != 11 || digits.firstOrNull() !in listOf('7', '8') -> {
                    phoneField.error = getString(R.string.phone_error)
                    phoneField.requestFocus()
                }
                else -> {
                    // Учебный мок: реальная заявка не отправляется.
                    Toast.makeText(this, R.string.task_confirm, Toast.LENGTH_SHORT).show()
                    openScreen(SuccessActivity::class.java, pet.id)
                    finish()
                }
            }
        }
    }

    override fun onSaveInstanceState(outState: Bundle) {
        // Если поворот случился в процессе загрузки, сохраняем прежний Bundle.
        val currentName = name?.text?.toString() ?: restored?.getString("name")
        val currentPhone = phone?.text?.toString() ?: restored?.getString("phone")
        if (currentName != null) outState.putString("name", currentName)
        if (currentPhone != null) outState.putString("phone", currentPhone)
        outState.putString("comment", comment?.text?.toString() ?: restored?.getString("comment").orEmpty())
        super.onSaveInstanceState(outState)
    }
}
