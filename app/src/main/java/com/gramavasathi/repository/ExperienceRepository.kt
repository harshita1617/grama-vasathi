package com.gramavasathi.repository

import android.util.Log
import com.google.firebase.firestore.FirebaseFirestore
import com.gramavasathi.model.Experience
import kotlinx.coroutines.tasks.await

/**
 * Repository for Experience operations against Firebase Firestore.
 */
class ExperienceRepository {

    private val db = FirebaseFirestore.getInstance()
    private val collection = db.collection("experiences")

    suspend fun getAllExperiences(): List<Experience> {
        return try {
            val snapshot = collection.get().await()
            snapshot.documents.mapNotNull { doc ->
                doc.toObject(Experience::class.java)?.copy(id = doc.id)
            }
        } catch (e: Exception) {
            Log.e("ExperienceRepo", "Error fetching experiences", e)
            emptyList()
        }
    }

    suspend fun getByState(state: String): List<Experience> {
        return try {
            val snapshot = collection.whereEqualTo("state", state).get().await()
            snapshot.documents.mapNotNull { doc ->
                doc.toObject(Experience::class.java)?.copy(id = doc.id)
            }
        } catch (e: Exception) {
            Log.e("ExperienceRepo", "Error filtering experiences", e)
            emptyList()
        }
    }

    suspend fun seedIfEmpty() {
        try {
            val existing = collection.get().await()
            if (existing.size() >= 18) return

            Log.d("ExperienceRepo", "Seeding experiences...")
            getSampleExperiences().forEach { collection.add(it.toMap()).await() }
        } catch (e: Exception) {
            Log.e("ExperienceRepo", "Error seeding experiences", e)
        }
    }

    private fun getSampleExperiences(): List<Experience> = listOf(
        // Karnataka
        Experience(title = "Coffee Plantation Tour", location = "Coorg", state = "Karnataka",
            description = "Walk through lush arabica coffee estates with a 3rd-generation planter. Learn the journey from bean to cup and taste freshly brewed filter coffee.",
            hostName = "Ravi Gowda", durationHours = 3, pricePerPerson = 400.0, category = "Farm Tour",
            imageUrl = "https://images.unsplash.com/photo-1524813686514-a57563d77965?w=800", rating = 4.8),
        Experience(title = "Stone Chariot Heritage Walk", location = "Hampi", state = "Karnataka",
            description = "Explore the UNESCO World Heritage ruins with a local historian. Visit the Vittala Temple, Queen's Bath, and ancient marketplaces.",
            hostName = "Venkatesh M", durationHours = 4, pricePerPerson = 500.0, category = "Heritage Walk",
            imageUrl = "https://images.unsplash.com/photo-1590050751436-f3a0e9a8b8f7?w=800", rating = 4.9),
        Experience(title = "Mysore Silk Weaving Demo", location = "Mysuru", state = "Karnataka",
            description = "Witness the intricate process of weaving pure Mysore silk. See the looms in action and learn about natural dyeing techniques.",
            hostName = "Nandini R", durationHours = 2, pricePerPerson = 350.0, category = "Art & Craft",
            imageUrl = "https://images.unsplash.com/photo-1582510003544-4d00b7f74220?w=800", rating = 4.7),

        // Tamil Nadu
        Experience(title = "Kolam Art Workshop", location = "Thanjavur", state = "Tamil Nadu",
            description = "Learn the ancient art of kolam (rangoli) from a master artist. Create intricate rice powder designs on the floor using traditional patterns.",
            hostName = "Meenakshi Devi", durationHours = 2, pricePerPerson = 300.0, category = "Art & Craft",
            imageUrl = "https://images.unsplash.com/photo-1582510003544-4d00b7f74220?w=800", rating = 4.7),
        Experience(title = "Chettinad Cooking Class", location = "Karaikudi", state = "Tamil Nadu",
            description = "Cook authentic Chettinad dishes — pepper chicken, kuzhi paniyaram, and filter coffee — in a 100-year-old kitchen with grandmother's recipes.",
            hostName = "Lakshmi Achi", durationHours = 3, pricePerPerson = 600.0, category = "Cooking",
            imageUrl = "https://images.unsplash.com/photo-1570168007204-dfb528c6958f?w=800", rating = 4.9),
        Experience(title = "Temple Architecture Walk", location = "Madurai", state = "Tamil Nadu",
            description = "A deep dive into the Dravidian architecture of the Meenakshi Amman Temple with a certified guide.",
            hostName = "Karthik P", durationHours = 4, pricePerPerson = 450.0, category = "Heritage Walk",
            imageUrl = "https://images.unsplash.com/photo-1590050751436-f3a0e9a8b8f7?w=800", rating = 4.8),

        // Kerala
        Experience(title = "Backwater Canoe Ride", location = "Alleppey", state = "Kerala",
            description = "Glide through narrow canals in a traditional country canoe. See village life along the backwaters — toddy tapping, coir making, and fish farms.",
            hostName = "Thomas Kurien", durationHours = 2, pricePerPerson = 350.0, category = "Boat Tour",
            imageUrl = "https://images.unsplash.com/photo-1518709268805-4e9042af9f23?w=800", rating = 4.8),
        Experience(title = "Kerala Sadhya Cooking", location = "Wayanad", state = "Kerala",
            description = "Cook a full 28-dish Kerala sadhya on banana leaves. From avial to payasam — learn to balance all 6 rasas (tastes) in one meal.",
            hostName = "Ammini Teacher", durationHours = 4, pricePerPerson = 700.0, category = "Cooking",
            imageUrl = "https://images.unsplash.com/photo-1506905925346-21bda4d32df4?w=800", rating = 5.0),
        Experience(title = "Kathakali Makeup Session", location = "Kochi", state = "Kerala",
            description = "Watch the elaborate process of Kathakali makeup preparation before a performance. Understand the meaning behind the colors.",
            hostName = "Namboodiri", durationHours = 1, pricePerPerson = 250.0, category = "Art & Craft",
            imageUrl = "https://images.unsplash.com/photo-1524813686514-a57563d77965?w=800", rating = 4.9),

        // Rajasthan
        Experience(title = "Desert Stargazing Night", location = "Jaisalmer", state = "Rajasthan",
            description = "Ride camels to a remote dune, enjoy Rajasthani folk music by bonfire, then stargaze with a telescope. See the Milky Way like never before.",
            hostName = "Bhati Singh", durationHours = 5, pricePerPerson = 800.0, category = "Adventure",
            imageUrl = "https://images.unsplash.com/photo-1590050751436-f3a0e9a8b8f7?w=800", rating = 4.9),
        Experience(title = "Blue Pottery Workshop", location = "Udaipur", state = "Rajasthan",
            description = "Craft your own Jaipur blue pottery piece under a master artisan. Learn the Mughal-era technique using quartz, not clay.",
            hostName = "Gopal Saini", durationHours = 3, pricePerPerson = 450.0, category = "Art & Craft",
            imageUrl = "https://images.unsplash.com/photo-1582510003544-4d00b7f74220?w=800", rating = 4.6),
        Experience(title = "Rajput Weaponry Tour", location = "Jodhpur", state = "Rajasthan",
            description = "Explore the extensive armory of Mehrangarh Fort with a historian specializing in medieval Rajput warfare.",
            hostName = "Vikram Rathore", durationHours = 2, pricePerPerson = 500.0, category = "Heritage Walk",
            imageUrl = "https://images.unsplash.com/photo-1590050751436-f3a0e9a8b8f7?w=800", rating = 4.8),

        // Himachal Pradesh
        Experience(title = "Himalayan Sunrise Trek", location = "Jibhi", state = "Himachal Pradesh",
            description = "Trek through pine and deodar forests to a secret cliff viewpoint. Watch the sunrise paint the snow-capped Himalayan peaks golden.",
            hostName = "Tikam Thakur", durationHours = 4, pricePerPerson = 500.0, category = "Adventure",
            imageUrl = "https://images.unsplash.com/photo-1587381420270-2f96da09e597?w=800", rating = 4.8),
        Experience(title = "Spiti Monastery Visit", location = "Kaza", state = "Himachal Pradesh",
            description = "Visit the 1000-year-old Key Monastery with a local monk. Learn about Buddhist philosophy, prayer wheels, and thangka painting.",
            hostName = "Tenzin Dorje", durationHours = 3, pricePerPerson = 400.0, category = "Heritage Walk",
            imageUrl = "https://images.unsplash.com/photo-1506905925346-21bda4d32df4?w=800", rating = 4.9),
        Experience(title = "Apple Orchard Harvesting", location = "Manali", state = "Himachal Pradesh",
            description = "Spend a morning in a traditional apple orchard. Help pick ripe apples, learn about grafting, and taste fresh cider.",
            hostName = "Rajesh Sharma", durationHours = 3, pricePerPerson = 300.0, category = "Farm Tour",
            imageUrl = "https://images.unsplash.com/photo-1570168007204-dfb528c6958f?w=800", rating = 4.7),

        // West Bengal
        Experience(title = "Baul Music Evening", location = "Bolpur", state = "West Bengal",
            description = "Experience the mystical Baul folk music tradition near Shantiniketan. Local Baul singers perform with ektara and dotara by the river.",
            hostName = "Paban Das Baul", durationHours = 2, pricePerPerson = 250.0, category = "Music & Culture",
            imageUrl = "https://images.unsplash.com/photo-1524813686514-a57563d77965?w=800", rating = 4.7),
        Experience(title = "Sundarbans Boat Safari", location = "Gosaba", state = "West Bengal",
            description = "Cruise through mangrove channels of the world's largest delta. Spot Royal Bengal Tigers, crocodiles, and rare Irrawaddy dolphins.",
            hostName = "Halder Da", durationHours = 5, pricePerPerson = 900.0, category = "Adventure",
            imageUrl = "https://images.unsplash.com/photo-1518709268805-4e9042af9f23?w=800", rating = 4.8),
        Experience(title = "Terracotta Crafts Session", location = "Bishnupur", state = "West Bengal",
            description = "Shape your own Bankura horse in a traditional terracotta workshop. Discover the history behind Bengal's famous burnt clay art.",
            hostName = "Biren Pal", durationHours = 3, pricePerPerson = 350.0, category = "Art & Craft",
            imageUrl = "https://images.unsplash.com/photo-1582510003544-4d00b7f74220?w=800", rating = 4.9)
    )
}
