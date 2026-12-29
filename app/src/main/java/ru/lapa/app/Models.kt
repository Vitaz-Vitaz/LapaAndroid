package ru.lapa.app

data class Pet(
    val id: String,
    val name: String,
    val category: String,
    val species: String,
    val breed: String,
    val age: String,
    val sex: String,
    val size: String,
    val city: String,
    val image: String,
    val description: String,
    val character: String,
    val health: String,
    val shelter: String,
    val address: String
)

data class UserProfile(val name: String, val email: String, val phone: String, val city: String)
data class VolunteerTask(val id: String, val title: String, val meta: String)
data class Shelter(val title: String, val meta: String)

data class AppData(
    val pets: List<Pet>,
    val profile: UserProfile?,
    val tasks: List<VolunteerTask>,
    val shelters: List<Shelter>
)
