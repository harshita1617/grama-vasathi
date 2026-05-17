package com.gramavasathi.repository

import android.util.Log
import com.google.firebase.firestore.FirebaseFirestore
import com.gramavasathi.model.LocalService
import kotlinx.coroutines.tasks.await

/**
 * Repository for LocalService operations against Firebase Firestore.
 */
class ServiceRepository {

    private val db = FirebaseFirestore.getInstance()
    private val collection = db.collection("services")

    suspend fun getAllServices(): List<LocalService> {
        return try {
            val snapshot = collection.get().await()
            snapshot.documents.mapNotNull { doc ->
                doc.toObject(LocalService::class.java)?.copy(id = doc.id)
            }
        } catch (e: Exception) {
            Log.e("ServiceRepo", "Error fetching services", e)
            emptyList()
        }
    }

    suspend fun getByState(state: String): List<LocalService> {
        return try {
            val snapshot = collection.whereEqualTo("state", state).get().await()
            snapshot.documents.mapNotNull { doc ->
                doc.toObject(LocalService::class.java)?.copy(id = doc.id)
            }
        } catch (e: Exception) {
            Log.e("ServiceRepo", "Error filtering services", e)
            emptyList()
        }
    }

    suspend fun seedIfEmpty() {
        try {
            val existing = collection.get().await()
            if (existing.size() >= 18) return

            Log.d("ServiceRepo", "Seeding services...")
            getSampleServices().forEach { collection.add(it.toMap()).await() }
        } catch (e: Exception) {
            Log.e("ServiceRepo", "Error seeding services", e)
        }
    }

    private fun getSampleServices(): List<LocalService> = listOf(
        // Karnataka
        LocalService(title = "Village Walking Guide", location = "Coorg", state = "Karnataka",
            description = "Local guide fluent in English, Hindi & Kannada. Knows every trail, waterfall and coffee estate in the region.",
            providerName = "Suresh Kumar", category = "Guide", priceRange = "₹500–800/day", contactInfo = "+91 98xxx12345"),
        LocalService(title = "Jeep Safari Service", location = "Hampi", state = "Karnataka",
            description = "Open-top jeep tours covering all major ruins and hidden gems of Hampi. Sunset point tour available.",
            providerName = "Krishna Tours", category = "Transport", priceRange = "₹1500–2500/trip", contactInfo = "+91 94xxx67890"),
        LocalService(title = "Local Organic Food Delivery", location = "Mysuru", state = "Karnataka",
            description = "Hot meals prepared using organic, locally-sourced ingredients. Delivery directly to your homestay.",
            providerName = "Green Leaf Kitchen", category = "Food", priceRange = "₹200–400/meal", contactInfo = "+91 91xxx22334"),

        // Tamil Nadu
        LocalService(title = "Traditional Meal Catering", location = "Thanjavur", state = "Tamil Nadu",
            description = "Authentic South Indian meals served on banana leaves. Veg and non-veg options. Min 4 persons.",
            providerName = "Annapoorna Catering", category = "Food", priceRange = "₹200–400/person", contactInfo = "+91 96xxx11223"),
        LocalService(title = "Temple Pooja Arrangement", location = "Karaikudi", state = "Tamil Nadu",
            description = "Arrange special pooja at local temples. Includes flowers, prasadam, and priest services.",
            providerName = "Senthil Gurukal", category = "Religious", priceRange = "₹300–1000", contactInfo = "+91 97xxx44556"),
        LocalService(title = "Classical Dance Performance", location = "Madurai", state = "Tamil Nadu",
            description = "Book a private Bharatanatyam performance at your homestay. Great for cultural evenings.",
            providerName = "Natya Kalalayam", category = "Entertainment", priceRange = "₹3000–5000/show", contactInfo = "+91 99xxx88776"),

        // Kerala
        LocalService(title = "Ayurveda Massage & Wellness", location = "Wayanad", state = "Kerala",
            description = "Traditional Kerala Ayurvedic massage therapy. Panchakarma, Abhyangam, and herbal steam bath.",
            providerName = "Vaidya Wellness", category = "Wellness", priceRange = "₹800–2000/session", contactInfo = "+91 95xxx77889"),
        LocalService(title = "Houseboat Charter", location = "Alleppey", state = "Kerala",
            description = "Private kettuvallam houseboat for backwater cruise. Includes chef, pilot, and all meals.",
            providerName = "Kerala Backwaters Co.", category = "Transport", priceRange = "₹5000–8000/day", contactInfo = "+91 98xxx99001"),
        LocalService(title = "Spice Farm Guide", location = "Kochi", state = "Kerala",
            description = "Expert guide to walk you through local spice plantations. Learn about cardamom, pepper, and cinnamon.",
            providerName = "Rajan Pillai", category = "Guide", priceRange = "₹400–600/tour", contactInfo = "+91 93xxx55443"),

        // Rajasthan
        LocalService(title = "Camel Cart Village Tour", location = "Jaisalmer", state = "Rajasthan",
            description = "Traditional camel cart ride through desert villages. Visit local artisans, potters, and weavers.",
            providerName = "Desert Riders", category = "Transport", priceRange = "₹800–1200/trip", contactInfo = "+91 94xxx22334"),
        LocalService(title = "Rajasthani Folk Band", location = "Udaipur", state = "Rajasthan",
            description = "Book a live folk music performance with traditional instruments — sarangi, dholak, and morchang.",
            providerName = "Manganiyar Troupe", category = "Entertainment", priceRange = "₹2000–5000/show", contactInfo = "+91 93xxx55667"),
        LocalService(title = "Fort Audio Guide Service", location = "Jodhpur", state = "Rajasthan",
            description = "Rent multi-language audio guides and headsets for detailed historical tours of local forts.",
            providerName = "Heritage Audio", category = "Guide", priceRange = "₹200–300/device", contactInfo = "+91 92xxx11223"),

        // Himachal Pradesh
        LocalService(title = "Mountain Trek Guide", location = "Manali", state = "Himachal Pradesh",
            description = "Certified mountain guide for day treks and multi-day hikes. First aid trained. Covers Solang, Hamta, and Beas Kund.",
            providerName = "Himalayan Guides", category = "Guide", priceRange = "₹1000–2000/day", contactInfo = "+91 92xxx88990"),
        LocalService(title = "Local Dhaba Meal Service", location = "Kaza", state = "Himachal Pradesh",
            description = "Homestyle Himachali food delivered to your homestay. Siddu, thukpa, momos, and butter tea.",
            providerName = "Spiti Kitchen", category = "Food", priceRange = "₹150–300/meal", contactInfo = "+91 91xxx11223"),
        LocalService(title = "Snow Gear Rental", location = "Jibhi", state = "Himachal Pradesh",
            description = "Rent warm clothing, snow boots, and trekking poles. Delivery to your homestay available.",
            providerName = "Peak Rentals", category = "Transport", priceRange = "₹300–800/day", contactInfo = "+91 90xxx99887"),

        // West Bengal
        LocalService(title = "Cycle Rickshaw Heritage Tour", location = "Bolpur", state = "West Bengal",
            description = "Explore Shantiniketan's art hub by cycle rickshaw. Visit Kala Bhavana, Tagore's Ashram, and Sonajhuri forest.",
            providerName = "Bapi Da", category = "Transport", priceRange = "₹300–500/tour", contactInfo = "+91 90xxx44556"),
        LocalService(title = "Bengali Home Chef", location = "Darjeeling", state = "West Bengal",
            description = "A local chef cooks authentic Bengali dishes at your homestay. Specialities: hilsa curry, kosha mangsho, rosogolla.",
            providerName = "Ruma Didi", category = "Food", priceRange = "₹400–700/meal", contactInfo = "+91 97xxx77889"),
        LocalService(title = "Folk Dance Troupe", location = "Bishnupur", state = "West Bengal",
            description = "Arrange a traditional Chhau or Santhali dance performance at your homestay for cultural immersion.",
            providerName = "Rarh Cultural Group", category = "Entertainment", priceRange = "₹2500–4000/show", contactInfo = "+91 98xxx55443")
    )
}
