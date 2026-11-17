package kz.kbtu.tableview.presentation.preview

import kz.kbtu.tableview.domain.model.Venue
import kz.kbtu.tableview.domain.model.VenueCategory

/** Sample venues used ONLY by @Preview functions and unit tests. The app itself loads data from the API (api/venues.json). */
object SampleData {
    val venues: List<Venue> = listOf(
        Venue(
            id = 1, latitude = 43.242, longitude = 76.904, name = "Silk Road Kitchen", category = VenueCategory.RESTAURANT,
            description = "Modern Central Asian cuisine: slow-cooked lamb, hand-pulled noodles and a long tea menu in a calm, wooden interior.",
            address = "Abay Ave 150, Almaty", rating = 4.7, priceFrom = 6500, tables = 18,
            openHour = 12, closeHour = 23, tags = listOf("Kazakh", "Family", "Tea"),
        ),
        Venue(
            id = 2, latitude = 43.2398, longitude = 76.956, name = "Nomad Grill", category = VenueCategory.RESTAURANT,
            description = "Charcoal grill with big sharing platters. Loud, friendly and perfect for a group dinner.",
            address = "Dostyk Ave 89, Almaty", rating = 4.5, priceFrom = 7800, tables = 24,
            openHour = 12, closeHour = 24, tags = listOf("Grill", "Groups"),
        ),
        Venue(
            id = 3, latitude = 43.2515, longitude = 76.939, name = "Apple Garden Bistro", category = VenueCategory.RESTAURANT,
            description = "Light seasonal dishes, fresh pastries and a quiet courtyard under old apple trees.",
            address = "Zheltoksan St 45, Almaty", rating = 4.6, priceFrom = 5200, tables = 14,
            openHour = 9, closeHour = 22, tags = listOf("Brunch", "Terrace", "Vegetarian"),
        ),
        Venue(
            id = 4, latitude = 43.244, longitude = 76.945, name = "Zhetysu Steakhouse", category = VenueCategory.RESTAURANT,
            description = "Dry-aged beef from local farms, a serious wine list and attentive service for special evenings.",
            address = "Furmanov St 220, Almaty", rating = 4.8, priceFrom = 14500, tables = 12,
            openHour = 17, closeHour = 24, tags = listOf("Steak", "Date night", "Wine"),
        ),
        Venue(
            id = 5, latitude = 43.218, longitude = 76.93, name = "Alatau Terrace", category = VenueCategory.RESTAURANT,
            description = "Rooftop restaurant with a view of the mountains. Book a window table at sunset.",
            address = "Al-Farabi Ave 77, Almaty", rating = 4.4, priceFrom = 9800, tables = 16,
            openHour = 12, closeHour = 24, tags = listOf("View", "Cocktails", "Terrace"),
        ),
        Venue(
            id = 6, latitude = 43.256, longitude = 76.948, name = "Baursak & Co", category = VenueCategory.RESTAURANT,
            description = "Cozy all-day cafe with the softest baursaks in town and a very long breakfast menu.",
            address = "Panfilov St 98, Almaty", rating = 4.3, priceFrom = 3600, tables = 10,
            openHour = 8, closeHour = 21, tags = listOf("Breakfast", "Budget", "Cafe"),
        ),
        Venue(
            id = 7, latitude = 43.275, longitude = 76.942, name = "Green Cue Billiards", category = VenueCategory.BILLIARDS,
            description = "Twelve Russian pyramid and pool tables, bright lighting and a bar with snacks. Beginners welcome.",
            address = "Seifullin Ave 410, Almaty", rating = 4.6, priceFrom = 4000, tables = 12,
            openHour = 12, closeHour = 24, tags = listOf("Pool", "Pyramid", "Bar"),
        ),
        Venue(
            id = 8, latitude = 43.248, longitude = 76.925, name = "Corner Pocket Club", category = VenueCategory.BILLIARDS,
            description = "Quiet club for serious players: tournament-grade tables and a coaching corner on weekday evenings.",
            address = "Tole Bi St 59, Almaty", rating = 4.8, priceFrom = 5500, tables = 8,
            openHour = 14, closeHour = 24, tags = listOf("Tournaments", "Coaching"),
        ),
        Venue(
            id = 9, latitude = 43.237, longitude = 76.916, name = "Kok-Tobe Pool Lounge", category = VenueCategory.BILLIARDS,
            description = "Lounge-style hall with sofas, cocktails and four pool tables. Great for a relaxed evening with friends.",
            address = "Satpayev St 30, Almaty", rating = 4.2, priceFrom = 4500, tables = 4,
            openHour = 16, closeHour = 24, tags = listOf("Lounge", "Cocktails", "Friends"),
        ),
        Venue(
            id = 10, latitude = 43.208, longitude = 76.895, name = "Eight Ball Lounge", category = VenueCategory.BILLIARDS,
            description = "Late-night pool hall with a jukebox, student discounts and a friendly crowd.",
            address = "Rozybakiev St 247, Almaty", rating = 4.1, priceFrom = 3000, tables = 10,
            openHour = 12, closeHour = 24, tags = listOf("Students", "Budget", "Pool"),
        ),
        Venue(
            id = 11, latitude = 43.253, longitude = 76.957, name = "Snooker House Almaty", category = VenueCategory.BILLIARDS,
            description = "The only full-size snooker tables in the city. Booking by the hour, equipment included.",
            address = "Nauryzbay Batyr St 18, Almaty", rating = 4.7, priceFrom = 6000, tables = 3,
            openHour = 15, closeHour = 24, tags = listOf("Snooker", "Premium"),
        ),
        Venue(
            id = 12, latitude = 43.25, longitude = 76.933, name = "Chalk & Cue", category = VenueCategory.BILLIARDS,
            description = "Neighbourhood billiard bar with craft beer, board games and weekly league nights.",
            address = "Gogol St 111, Almaty", rating = 4.4, priceFrom = 3800, tables = 6,
            openHour = 13, closeHour = 24, tags = listOf("League", "Craft beer", "Board games"),
        ),
    )
}
