package com.gramavasathi.model

/**
 * Represents a single item in the host training checklist (FR-GV-01).
 */
data class ChecklistItem(
    val id: String,
    val category: String,
    val title: String,
    val description: String,
    val isCompleted: Boolean = false
)

/**
 * Predefined checklist items organized by category.
 * Used by ChecklistViewModel to calculate readiness score (FR-GV-02).
 */
object ChecklistData {

    fun getDefaultItems(): List<ChecklistItem> = listOf(
        // Hygiene
        ChecklistItem("h1", "Hygiene", "Clean Drinking Water", "Provide safe and filtered drinking water for guests"),
        ChecklistItem("h2", "Hygiene", "Clean Toilets", "Maintain clean and functional toilet facilities"),
        ChecklistItem("h3", "Hygiene", "Clean Bedding", "Provide fresh and clean bed sheets and pillows"),
        ChecklistItem("h4", "Hygiene", "Handwash Stations", "Set up handwash areas with soap near dining and toilets"),

        // Safety
        ChecklistItem("s1", "Safety", "First Aid Kit", "Keep a basic first aid kit accessible for emergencies"),
        ChecklistItem("s2", "Safety", "Emergency Contacts", "Display local emergency contacts (hospital, police)"),
        ChecklistItem("s3", "Safety", "Fire Extinguisher", "Have a fire extinguisher in an accessible location"),
        ChecklistItem("s4", "Safety", "Well-Lit Pathways", "Ensure pathways and common areas are well-lit at night"),

        // Facilities
        ChecklistItem("f1", "Facilities", "Separate Guest Room", "Provide a dedicated room for guests with privacy"),
        ChecklistItem("f2", "Facilities", "Fan or Ventilation", "Ensure proper ventilation or fan in guest rooms"),
        ChecklistItem("f3", "Facilities", "Power Backup", "Have backup power (inverter/generator) for essentials"),
        ChecklistItem("f4", "Facilities", "Mosquito Nets", "Provide mosquito nets or repellent for guest comfort"),

        // Hospitality
        ChecklistItem("hp1", "Hospitality", "Welcome Kit", "Prepare a small welcome kit (towel, water, snacks)"),
        ChecklistItem("hp2", "Hospitality", "Local Food", "Offer authentic local meals to guests"),
        ChecklistItem("hp3", "Hospitality", "Activity Info", "Provide information about local activities and sightseeing"),
        ChecklistItem("hp4", "Hospitality", "Language Support", "Arrange basic language support if guests speak differently")
    )
}
