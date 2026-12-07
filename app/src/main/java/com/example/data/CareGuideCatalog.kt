package com.example.data

data class CareGuideArticle(
    val id: String,
    val title: String,
    val category: String,
    val readTimeMinutes: Int,
    val summary: String,
    val contentSections: List<Pair<String, String>>,
    val safetyNote: String,
    val referenceSource: String
)

object CareGuideCatalog {

    val categories = listOf(
        "All",
        "Dog care",
        "Cat care",
        "Bird care",
        "Rabbit care",
        "Fish care",
        "Small pet care",
        "Grooming basics",
        "Hygiene",
        "Feeding basics",
        "Pet safety",
        "Travel preparation",
        "New pet owner guide"
    )

    val articles: List<CareGuideArticle> = listOf(
        CareGuideArticle(
            id = "dog_care_essentials",
            title = "Canine Daily Wellness, Exercise & Enrichment",
            category = "Dog care",
            readTimeMinutes = 5,
            summary = "Structured daily routines, physical activity guidelines by breed energy level, and mental stimulation for domestic dogs.",
            contentSections = listOf(
                "Predictable Daily Routines" to "Dogs thrive on consistent schedules for feeding, outdoor elimination walks, play, and rest. Predictable timings reduce household anxiety and support digestive regularity.",
                "Exercise & Sniff Walks" to "Beyond brisk walking, allow dedicated 'decompression walks' where your dog can explore scents safely on a leash. Olfactory engagement provides calm mental fatigue.",
                "Preventive Dental & Paw Care" to "Inspect paw pads weekly for burrs or cracks, and maintain regular tooth brushing using exclusively canine-formulated enzymatic toothpaste (never human toothpaste containing xylitol or fluoride)."
            ),
            safetyNote = "If your dog displays sudden lethargy, bloated abdomen, repeated unproductive retching, or difficulty breathing, seek emergency veterinary attention immediately.",
            referenceSource = "General Canine Husbandry & AAHA Preventive Care Guidelines"
        ),
        CareGuideArticle(
            id = "cat_care_environment",
            title = "Indoor Feline Enrichment, Litter Box & Hydration",
            category = "Cat care",
            readTimeMinutes = 5,
            summary = "Optimizing vertical territory, litter box placement rules, and encouraging healthy water intake for indoor cats.",
            contentSections = listOf(
                "The N+1 Litter Box Rule" to "Provide one litter box per cat, plus one additional box, placed in quiet, accessible locations away from food and water bowls. Scoop daily to prevent litter aversion.",
                "Hydration & Moisture" to "Domestic cats naturally have a low thirst drive. Place multiple wide ceramic or stainless-steel water bowls or running fountains across rooms, separate from feeding stations.",
                "Vertical Space & Scratching" to "Install sturdy scratching posts (sisal rope or cardboard) and elevated perches near windows so cats can observe their environment and express natural claw-marking behavior."
            ),
            safetyNote = "Straining in the litter box, vocalizing while attempting to urinate, or hiding for prolonged periods can indicate a life-threatening urinary obstruction. Contact an emergency veterinarian immediately.",
            referenceSource = "AAFP & ISFM Feline Environmental Needs Guidelines"
        ),
        CareGuideArticle(
            id = "bird_care_husbandry",
            title = "Avian Cage Environment, Air Quality & Foraging",
            category = "Bird care",
            readTimeMinutes = 4,
            summary = "Safe perch varieties, respiratory hazards to avoid in the home, and foraging enrichment for companion birds.",
            contentSections = listOf(
                "Perch Diversity & Foot Health" to "Provide natural wood branches of varying diameters rather than uniform dowel perches to prevent pressure sores (bumblefoot) and exercise foot tendons.",
                "Critical Respiratory Safety" to "Avian respiratory systems are extraordinarily sensitive. Never use non-stick cookware (PTFE/Teflon), aerosol sprays, scented candles, or harsh fumes near pet birds.",
                "Sleep & Photoperiod" to "Most companion birds require 10 to 12 hours of uninterrupted darkness and quiet sleep each night using a breathable cage cover."
            ),
            safetyNote = "A bird sitting fluffed on the bottom of the cage, tail-bobbing while breathing, or refusing food requires urgent avian veterinary evaluation.",
            referenceSource = "Association of Avian Veterinarians (AAV) Basic Care Standards"
        ),
        CareGuideArticle(
            id = "rabbit_care_hay_housing",
            title = "Rabbit GI Health, Unlimited Hay & Bunny-Proofing",
            category = "Rabbit care",
            readTimeMinutes = 5,
            summary = "Why grass hay forms 80%+ of a rabbit's diet, spacious exercise pens, and protecting household electrical cords.",
            contentSections = listOf(
                "Fiber & Continuous Digestion" to "Adult rabbits require unlimited fresh grass hay (such as Timothy, Orchard, or Meadow hay) available 24/7 to keep their gastrointestinal tract moving and wear down continuously growing teeth.",
                "Safe Exercise & Flooring" to "Provide non-slip flooring (woven cotton rugs or mats) and roomy exercise pens rather than small wire-bottom cages, which cause hock sores.",
                "Cord & Plant Proofing" to "Cover all low electrical cables with split-loom tubing and keep toxic houseplants out of reach."
            ),
            safetyNote = "If a rabbit stops eating or stops producing fecal pellets for 8–12 hours, treat it as a potential GI stasis emergency and contact a rabbit-savvy exotic veterinarian immediately.",
            referenceSource = "House Rabbit Society & Exotic Companion Mammal Husbandry"
        ),
        CareGuideArticle(
            id = "fish_care_nitrogen_cycle",
            title = "Aquarium Nitrogen Cycle, Water Testing & Filtration",
            category = "Fish care",
            readTimeMinutes = 6,
            summary = "Understanding ammonia, nitrite, and nitrate levels, temperature stability, and partial water changes.",
            contentSections = listOf(
                "The Nitrogen Cycle" to "Beneficial bacteria in your filter media convert toxic fish waste (ammonia) into nitrite, and then into less harmful nitrate. Always cycle an aquarium before introducing fish.",
                "Partial Water Changes" to "Perform regular 15%–25% water changes weekly or biweekly using a gravel siphon, and always treat tap water with a dechlorinator to neutralize chlorine and chloramines.",
                "Filter Media Preservation" to "Rinse mechanical filter sponges gently in removed tank water rather than chlorinated tap water so beneficial bacterial colonies survive."
            ),
            safetyNote = "Fish gasping at the water surface, clamped fins, or rapid ammonia spikes require immediate water parameter testing and oxygenated conditioned water changes.",
            referenceSource = "Freshwater Aquarium Water Quality & Husbandry Reference"
        ),
        CareGuideArticle(
            id = "small_pet_care_rodents",
            title = "Guinea Pigs & Hamsters: Bedding, Vitamin C & Dental Care",
            category = "Small pet care",
            readTimeMinutes = 4,
            summary = "Essential daily Vitamin C for guinea pigs, deep burrowing substrate for hamsters, and safe chew materials.",
            contentSections = listOf(
                "Guinea Pig Vitamin C Requirement" to "Like humans, guinea pigs cannot synthesize Vitamin C. Provide fresh bell peppers, leafy greens, and stabilized guinea-pig pellets daily alongside unlimited grass hay.",
                "Dust-Free Bedding" to "Use paper-based bedding, aspen shavings, or fleece liners. Avoid aromatic cedar or unkiln-dried pine shavings, which emit phenols irritating to small airways.",
                "Wheel & Burrowing Safety" to "Hamsters need solid-surface running wheels (never wire mesh rungs) large enough that their backs remain completely straight while running."
            ),
            safetyNote = "Drooling, wet fur around the chin, or sudden weight loss often points to dental malocclusion requiring veterinary examination.",
            referenceSource = "Small Mammal Preventive Husbandry Guide"
        ),
        CareGuideArticle(
            id = "grooming_basics_coat_nails",
            title = "Stress-Free Coat Brushing, Nail Trimming & Ear Checks",
            category = "Grooming basics",
            readTimeMinutes = 4,
            summary = "Positive reinforcement handling, avoiding the nail quick, and choosing the right brush for your pet's coat.",
            contentSections = listOf(
                "Gradual Desensitization" to "Pair paw handling and brush strokes with high-value treats. Trim just one or two nail tips per session if your pet is nervous.",
                "Protecting the Nail Quick" to "In light-colored nails, stop several millimeters before the pink blood vessel (the quick). For dark nails, shave tiny increments off the curved tip and keep styptic powder on hand.",
                "Bathing Frequency" to "Over-bathing strips natural skin oils. Use lukewarm water and species-specific pH-balanced pet shampoo."
            ),
            safetyNote = "Never insert cotton swabs deep into a pet's ear canal. Redness, dark discharge, or head shaking should be evaluated by a veterinarian.",
            referenceSource = "Companion Animal Grooming & Fear-Free Handling Principles"
        ),
        CareGuideArticle(
            id = "hygiene_sanitation",
            title = "Household Pet Hygiene, Bowls, Toys & Bedding Sanitation",
            category = "Hygiene",
            readTimeMinutes = 3,
            summary = "Keeping feeding stations biofilm-free, washing pet bedding, and choosing pet-safe household cleaners.",
            contentSections = listOf(
                "Daily Food & Water Bowl Washing" to "Wash food and water bowls daily with hot soapy water to remove bacterial biofilm. Stainless steel and glazed ceramic resist scratches that harbor bacteria.",
                "Pet-Safe Disinfectants" to "Avoid concentrated phenols, bleach, or quaternary ammonium compounds on surfaces where pets walk and lick their paws. Rinse cleaned floors thoroughly with plain water.",
                "Bedding & Toy Rotation" to "Launder washable blankets weekly in fragrance-free detergent and inspect plush or rubber toys for loose pieces that could be swallowed."
            ),
            safetyNote = "Keep all cleaning chemicals locked away and allow cleaned floors to dry completely before letting pets walk on them.",
            referenceSource = "CDC Healthy Pets, Healthy People Sanitation Guidelines"
        ),
        CareGuideArticle(
            id = "feeding_basics_nutrition",
            title = "Reading Pet Food Labels, Portion Control & Hydration",
            category = "Feeding basics",
            readTimeMinutes = 5,
            summary = "Understanding life-stage nutritional adequacy statements, measuring portions accurately, and safe transitions.",
            contentSections = listOf(
                "Gradual Diet Transitions" to "When switching foods, transition over 7 to 10 days by gradually increasing the proportion of new food (25%, 50%, 75%, 100%) to prevent digestive upset.",
                "Weighing Portions" to "Using a digital kitchen gram scale is significantly more accurate than volume scoops for maintaining an ideal body condition score.",
                "Treat Allowance (10% Rule)" to "Keep training treats and table extras under 10% of your pet's total daily caloric intake so complete nutritional balance is preserved."
            ),
            safetyNote = "Always follow feeding instructions from your veterinarian or food manufacturer. Never place a cat on a crash starvation diet, as rapid weight loss can trigger hepatic lipidosis.",
            referenceSource = "WSAVA Global Nutrition Committee Guidelines"
        ),
        CareGuideArticle(
            id = "pet_safety_toxins_first_aid",
            title = "Common Household Toxins, Poison Prevention & Emergency Prep",
            category = "Pet safety",
            readTimeMinutes = 6,
            summary = "Foods, plants, and human medications that are hazardous to pets, plus building a home pet first-aid kit.",
            contentSections = listOf(
                "Dangerous Human Foods" to "Keep chocolate, xylitol (birch sugar in gum/peanut butter), grapes, raisins, onions, garlic, macadamia nuts, alcohol, and raw yeast dough strictly out of reach.",
                "Toxic Plants & Lilies" to "True lilies (Lilium and Hemerocallis species) cause fatal kidney failure in cats—even a few grains of pollen or vase water can be lethal. Sago palms are highly toxic to dogs.",
                "Never Give Human Pain Relievers" to "Ibuprofen, naproxen, and acetaminophen are severely toxic to dogs and cats. Only administer medications explicitly prescribed for your pet by a veterinarian."
            ),
            safetyNote = "If you suspect toxin ingestion, do not induce vomiting unless explicitly instructed by a veterinarian or animal poison control center. Call your vet immediately.",
            referenceSource = "ASPCA Animal Poison Control & Veterinary Toxicology Reference"
        ),
        CareGuideArticle(
            id = "travel_preparation_checklist",
            title = "Safe Car Travel, Carrier Acclimation & Travel Documents",
            category = "Travel preparation",
            readTimeMinutes = 4,
            summary = "Crash-tested restraint systems, keeping microchip and vaccination certificates accessible, and heat safety.",
            contentSections = listOf(
                "Carrier & Harness Restraint" to "Secure pets in a well-ventilated, crash-tested travel carrier or seat-belt harness in the back seat. Unrestrained pets risk severe injury during sudden braking.",
                "Document Readiness" to "Store digital and printed copies of rabies/vaccination certificates, microchip numbers, and your destination emergency vet clinic's phone number in Petora's Document Vault.",
                "Vehicle Temperature Danger" to "Never leave any pet unattended in a parked car. Even on mild 70°F (21°C) days with windows cracked, interior vehicle temperatures rise to fatal levels within minutes."
            ),
            safetyNote = "Heavy panting, bright red gums, drooling, and uncoordinated movement are signs of heatstroke—move to cool shade, apply cool (not ice-cold) water to paws, and rush to a vet.",
            referenceSource = "AVMA Pet Travel & Vehicle Heat Safety Guidelines"
        ),
        CareGuideArticle(
            id = "new_pet_owner_333_rule",
            title = "Welcoming a New Pet: The 3-3-3 Decompression Rule",
            category = "New pet owner guide",
            readTimeMinutes = 5,
            summary = "Setting up a calm sanctuary space, scheduling your first wellness exam, and understanding adjustment milestones.",
            contentSections = listOf(
                "The First 3 Days (Decompression)" to "Newly adopted pets often feel overwhelmed. Provide a quiet room, predictable meals, and gentle space without forcing interactions or hosting loud visitors.",
                "The First 3 Weeks (Settling In)" to "Your pet begins learning household routines, meal times, and boundaries. Start gentle positive-reinforcement training and consistent bathroom or care schedules.",
                "The First 3 Months (Trust & Bonding)" to "Full comfort and security develop over roughly three months. Establish your baseline wellness exam, microchip registration, and preventive vaccination schedule with your local veterinarian."
            ),
            safetyNote = "Schedule a comprehensive baseline physical exam with a licensed veterinarian within the first week of bringing any new pet home.",
            referenceSource = "Shelter Medicine & Companion Animal Adoption Transition Standards"
        )
    )
}
