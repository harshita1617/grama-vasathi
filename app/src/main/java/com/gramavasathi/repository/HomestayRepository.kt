package com.gramavasathi.repository

import android.util.Log
import com.google.firebase.firestore.FirebaseFirestore
import com.gramavasathi.model.Homestay
import kotlinx.coroutines.tasks.await

/**
 * Repository for Homestay CRUD operations against Firebase Firestore.
 * Seeds 18 sample homestays across 6 Indian states on first run.
 */
class HomestayRepository {

    private val db = FirebaseFirestore.getInstance()
    private val collection = db.collection("homestays")

    /** Fetch all homestays from Firestore. */
    suspend fun getAllHomestays(): List<Homestay> {
        return try {
            val snapshot = collection.orderBy("createdAt").get().await()
            snapshot.documents.mapNotNull { doc ->
                doc.toObject(Homestay::class.java)?.copy(id = doc.id)
            }
        } catch (e: Exception) {
            Log.e("HomestayRepo", "Error fetching homestays", e)
            emptyList()
        }
    }

    /** Fetch a single homestay by ID. */
    suspend fun getHomestayById(id: String): Homestay? {
        return try {
            val doc = collection.document(id).get().await()
            doc.toObject(Homestay::class.java)?.copy(id = doc.id)
        } catch (e: Exception) {
            Log.e("HomestayRepo", "Error fetching homestay $id", e)
            null
        }
    }

    /** Add a new homestay to Firestore. Returns the document ID. */
    suspend fun addHomestay(homestay: Homestay): String {
        return try {
            val docRef = collection.add(homestay.toMap()).await()
            docRef.id
        } catch (e: Exception) {
            Log.e("HomestayRepo", "Error adding homestay", e)
            ""
        }
    }

    /** Filter homestays by activity tag. */
    suspend fun filterByActivity(activity: String): List<Homestay> {
        return try {
            val snapshot = collection.whereArrayContains("activities", activity).get().await()
            snapshot.documents.mapNotNull { doc ->
                doc.toObject(Homestay::class.java)?.copy(id = doc.id)
            }
        } catch (e: Exception) {
            Log.e("HomestayRepo", "Error filtering by activity", e)
            emptyList()
        }
    }

    /** Filter homestays by state/location. */
    suspend fun filterByState(state: String): List<Homestay> {
        return try {
            val snapshot = collection.whereEqualTo("state", state).get().await()
            snapshot.documents.mapNotNull { doc ->
                doc.toObject(Homestay::class.java)?.copy(id = doc.id)
            }
        } catch (e: Exception) {
            Log.e("HomestayRepo", "Error filtering by state", e)
            emptyList()
        }
    }

    /**
     * Seed Firestore with 18 sample homestays across 6 Indian states.
     * Only seeds if the collection is empty.
     */
    suspend fun seedIfEmpty() {
        try {
            val existing = collection.get().await()
            if (existing.size() >= 10) return

            Log.d("HomestayRepo", "Seeding Firestore with sample homestays...")
            val homestays = getSampleHomestays()
            homestays.forEach { homestay ->
                collection.add(homestay.toMap()).await()
            }
            Log.d("HomestayRepo", "Seeded ${homestays.size} homestays")
        } catch (e: Exception) {
            Log.e("HomestayRepo", "Error seeding data", e)
        }
    }

    private fun getSampleHomestays(): List<Homestay> = listOf(
        // ── Karnataka ────────────────────────────────────────────
        Homestay(name = "Annapurna Village Stay", location = "Coorg", state = "Karnataka",
            description = "A serene homestay nestled among coffee plantations in the Western Ghats. Wake up to bird songs and enjoy freshly brewed filter coffee from the estate.",
            activities = listOf("Coffee Picking", "Nature Walk", "Cooking", "Bird Watching"),
            imageUrl = "https://images.unsplash.com/photo-1524813686514-a57563d77965?w=800",
            readinessScore = 88, pricePerNight = 800.0),
        Homestay(name = "Hampi Heritage Cottage", location = "Hampi", state = "Karnataka",
            description = "Stay near the ancient Vijayanagara ruins. Explore boulder-strewn landscapes and 15th-century temples on bicycle.",
            activities = listOf("Temple Visit", "Cycling", "Photography", "Stargazing"),
            imageUrl = "https://images.unsplash.com/photo-1590050751436-f3a0e9a8b8f7?w=800",
            readinessScore = 82, pricePerNight = 650.0),
        Homestay(name = "Chikmagalur Coffee Retreat", location = "Chikmagalur", state = "Karnataka",
            description = "Perched at 3,400 ft in the birthplace of Indian coffee. Trek Mullayanagiri peak and taste single-origin arabica.",
            activities = listOf("Coffee Picking", "Trekking", "Nature Walk", "Yoga"),
            imageUrl = "https://images.unsplash.com/photo-1506905925346-21bda4d32df4?w=800",
            readinessScore = 91, pricePerNight = 950.0),

        // ── Tamil Nadu ───────────────────────────────────────────
        Homestay(name = "Lakshmi's Heritage Home", location = "Thanjavur", state = "Tamil Nadu",
            description = "Experience a traditional Tamil agraharam house near the Big Temple. Learn kolam art and enjoy authentic Thanjavur meals served on banana leaves.",
            activities = listOf("Kolam Art", "Temple Visit", "Cooking", "Weaving"),
            imageUrl = "https://images.unsplash.com/photo-1582510003544-4d00b7f74220?w=800",
            readinessScore = 92, pricePerNight = 600.0),
        Homestay(name = "Chettinad Palace Stay", location = "Karaikudi", state = "Tamil Nadu",
            description = "Live in a 100-year-old Chettinad mansion with Athangudi tile floors and Burma teak pillars. Famous for spicy Chettinad cuisine.",
            activities = listOf("Cooking", "Pottery", "Temple Visit", "Photography"),
            imageUrl = "https://images.unsplash.com/photo-1570168007204-dfb528c6958f?w=800",
            readinessScore = 87, pricePerNight = 1100.0),
        Homestay(name = "Nilgiri Mountain Hut", location = "Ooty", state = "Tamil Nadu",
            description = "A cozy cottage surrounded by tea gardens in the Queen of Hill Stations. Ride the heritage Nilgiri Mountain Railway.",
            activities = listOf("Nature Walk", "Bird Watching", "Cooking", "Photography"),
            imageUrl = "https://images.unsplash.com/photo-1587381420270-2f96da09e597?w=800",
            readinessScore = 85, pricePerNight = 900.0),

        // ── Kerala ───────────────────────────────────────────────
        Homestay(name = "Green Valley Farmstay", location = "Wayanad", state = "Kerala",
            description = "Stay amidst lush paddy fields and spice gardens in God's Own Country. Learn to cook authentic Kerala sadhya on banana leaves.",
            activities = listOf("Farming", "Cooking", "Yoga", "Nature Walk"),
            imageUrl = "https://images.unsplash.com/photo-1506905925346-21bda4d32df4?w=800",
            readinessScore = 95, pricePerNight = 1000.0),
        Homestay(name = "Alleppey Houseboat Home", location = "Alleppey", state = "Kerala",
            description = "A traditional Kerala home by the backwaters. Watch kettuvallam boats drift past while sipping toddy and eating karimeen fry.",
            activities = listOf("Boat Ride", "Fishing", "Cooking", "Bird Watching"),
            imageUrl = "https://images.unsplash.com/photo-1518709268805-4e9042af9f23?w=800",
            readinessScore = 90, pricePerNight = 1200.0),
        Homestay(name = "Munnar Tea Estate Lodge", location = "Munnar", state = "Kerala",
            description = "Wake up to rolling carpets of green tea estates. Visit a tea museum and trek to Anamudi Peak, the highest in South India.",
            activities = listOf("Trekking", "Nature Walk", "Bird Watching", "Photography"),
            imageUrl = "https://images.unsplash.com/photo-1524813686514-a57563d77965?w=800",
            readinessScore = 93, pricePerNight = 1100.0),

        // ── Rajasthan ────────────────────────────────────────────
        Homestay(name = "Rajput Haveli Stay", location = "Mandawa", state = "Rajasthan",
            description = "Live like royalty in a 200-year-old painted haveli in the Shekhawati region. Marvel at frescoes depicting mythology and daily life.",
            activities = listOf("Folk Music", "Pottery", "Camel Ride", "Stargazing"),
            imageUrl = "https://images.unsplash.com/photo-1570168007204-dfb528c6958f?w=800",
            readinessScore = 80, pricePerNight = 1200.0),
        Homestay(name = "Desert Safari Camp", location = "Jaisalmer", state = "Rajasthan",
            description = "A luxury desert camp at the edge of the Thar Desert. Sleep under a billion stars after a camel safari through golden sand dunes.",
            activities = listOf("Camel Ride", "Folk Music", "Stargazing", "Photography"),
            imageUrl = "https://images.unsplash.com/photo-1590050751436-f3a0e9a8b8f7?w=800",
            readinessScore = 86, pricePerNight = 1500.0),
        Homestay(name = "Udaipur Lake Villa", location = "Udaipur", state = "Rajasthan",
            description = "A charming villa overlooking Lake Pichola. Watch the sunset paint the City Palace golden while sipping masala chai.",
            activities = listOf("Boat Ride", "Pottery", "Folk Music", "Cooking"),
            imageUrl = "https://images.unsplash.com/photo-1582510003544-4d00b7f74220?w=800",
            readinessScore = 89, pricePerNight = 1300.0),

        // ── Himachal Pradesh ─────────────────────────────────────
        Homestay(name = "Himalayan Hearth", location = "Jibhi", state = "Himachal Pradesh",
            description = "A cozy wooden cottage in a hidden valley with pine forests, waterfalls, and bonfires under Himalayan stars.",
            activities = listOf("Trekking", "Bonfire", "Nature Walk", "Cooking"),
            imageUrl = "https://images.unsplash.com/photo-1587381420270-2f96da09e597?w=800",
            readinessScore = 85, pricePerNight = 900.0),
        Homestay(name = "Spiti Valley Homestay", location = "Kaza", state = "Himachal Pradesh",
            description = "A traditional mud-brick home at 12,500 ft in the cold desert. Visit ancient monasteries and see the Milky Way like never before.",
            activities = listOf("Trekking", "Stargazing", "Photography", "Yoga"),
            imageUrl = "https://images.unsplash.com/photo-1506905925346-21bda4d32df4?w=800",
            readinessScore = 78, pricePerNight = 700.0),
        Homestay(name = "Manali Orchard Cottage", location = "Manali", state = "Himachal Pradesh",
            description = "A Himachali cottage surrounded by apple orchards in the Kullu Valley. River rafting on the Beas and paragliding in Solang Valley.",
            activities = listOf("Trekking", "Farming", "Nature Walk", "Bonfire"),
            imageUrl = "https://images.unsplash.com/photo-1518709268805-4e9042af9f23?w=800",
            readinessScore = 88, pricePerNight = 1000.0),

        // ── West Bengal ──────────────────────────────────────────
        Homestay(name = "Sundarbans Eco Lodge", location = "Gosaba", state = "West Bengal",
            description = "An eco-friendly lodge at the edge of the mangrove forest. Spot Royal Bengal Tigers on boat safaris through tidal waterways.",
            activities = listOf("Boat Ride", "Bird Watching", "Fishing", "Nature Walk"),
            imageUrl = "https://images.unsplash.com/photo-1518709268805-4e9042af9f23?w=800",
            readinessScore = 78, pricePerNight = 700.0),
        Homestay(name = "Shantiniketan Art Village", location = "Bolpur", state = "West Bengal",
            description = "Stay near Tagore's Visva-Bharati University. Immerse in Baul music, Kantha embroidery, and Bengal's rich cultural heritage.",
            activities = listOf("Folk Music", "Weaving", "Pottery", "Cycling"),
            imageUrl = "https://images.unsplash.com/photo-1524813686514-a57563d77965?w=800",
            readinessScore = 84, pricePerNight = 550.0),
        Homestay(name = "Darjeeling Tea Bungalow", location = "Darjeeling", state = "West Bengal",
            description = "A colonial-era tea bungalow with views of Kanchenjunga. Ride the UNESCO Toy Train and taste the world's finest Darjeeling tea.",
            activities = listOf("Nature Walk", "Bird Watching", "Photography", "Cooking"),
            imageUrl = "https://images.unsplash.com/photo-1587381420270-2f96da09e597?w=800",
            readinessScore = 90, pricePerNight = 1000.0)
    )
}
