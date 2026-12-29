package ru.lapa.app

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

fun ImageView.showPetPhoto(pet: Pet) {
    val imageId = resources.getIdentifier(pet.image, "drawable", context.packageName)
    if (imageId != 0) setImageResource(imageId) else setImageDrawable(null)
    contentDescription = pet.name
}

// Один адаптер для каталога и избранного.
class PetAdapter(private val onClick: (Pet) -> Unit) : RecyclerView.Adapter<PetAdapter.Holder>() {
    private var pets: List<Pet> = emptyList()

    fun submit(items: List<Pet>) {
        pets = items
        notifyDataSetChanged()
    }

    class Holder(view: View) : RecyclerView.ViewHolder(view) {
        val photo: ImageView = view.findViewById(R.id.pet_image)
        val name: TextView = view.findViewById(R.id.pet_name)
        val meta: TextView = view.findViewById(R.id.pet_meta)
        val city: TextView = view.findViewById(R.id.pet_city)
    }

    override fun getItemCount() = pets.size

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): Holder =
        Holder(LayoutInflater.from(parent.context).inflate(R.layout.item_pet, parent, false))

    override fun onBindViewHolder(holder: Holder, position: Int) {
        val pet = pets[position]
        holder.photo.showPetPhoto(pet)
        holder.name.text = pet.name
        holder.meta.text = holder.itemView.context.getString(R.string.pet_summary, pet.age, pet.sex)
        holder.city.text = pet.city
        holder.itemView.setOnClickListener { onClick(pet) }
    }
}
