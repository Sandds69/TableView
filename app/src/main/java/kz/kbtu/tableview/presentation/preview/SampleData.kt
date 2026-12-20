package kz.kbtu.tableview.presentation.preview

import kz.kbtu.tableview.domain.model.MenuItem
import kz.kbtu.tableview.domain.model.Venue
import kz.kbtu.tableview.domain.model.VenueCategory

/** Sample venues used by @Preview functions and in fallback/offline mode. */
object SampleData {
    val venues: List<Venue> = listOf(
        Venue(
            id = 100,
            latitude = 43.238,
            longitude = 76.945,
            name = "TableView Demo Restaurant",
            category = VenueCategory.RESTAURANT,
            description = "Exclusive venue in Almaty featuring an interactive 2D floor plan with 8 bookable tables, authentic Central Asian & European dishes, and premium billiard tables.",
            address = "Kabanbay Batyr St 85, Almaty",
            rating = 4.9,
            priceFrom = 8500,
            tables = 8,
            openHour = 10,
            closeHour = 23,
            tags = listOf("Floor Plan", "Interactive", "Demo", "Almaty"),
            hasFloorPlan = true,
            phone = "+7 (727) 355-1285",
            email = "info@tableview-demo.kz",
            galleryPhotos = listOf("hall_main", "terrace_view", "vip_room"),
            menuItems = listOf(
                MenuItem("m1", "Beshbarmak Special", "Traditional horse meat and tender dough with savory onion broth", 6800, "Mains"),
                MenuItem("m2", "Ribeye Steak Almaty", "Dry-aged local beef served with grilled vegetables and pepper sauce", 9500, "Mains"),
                MenuItem("m3", "Baursak Basket", "Golden fluffy baursaks served with kaymak cream and honey", 1800, "Appetizers"),
                MenuItem("m4", "Apple Crumble Almaty", "Baked local apples with cinnamon, crumble crust, and vanilla ice cream", 2400, "Desserts"),
                MenuItem("m5", "Tashkent Mountain Tea", "Black tea infused with mint, lemon, and dried berries", 1600, "Beverages"),
            ),
        ),
        Venue(
            id = 1, latitude = 43.242, longitude = 76.904, name = "Silk Road Kitchen", category = VenueCategory.RESTAURANT,
            description = "Modern Central Asian cuisine: slow-cooked lamb, hand-pulled noodles and a long tea menu in a calm, wooden interior.",
            address = "Abay Ave 150, Almaty", rating = 4.7, priceFrom = 6500, tables = 18,
            openHour = 12, closeHour = 23, tags = listOf("Kazakh", "Family", "Tea"),
            phone = "+7 (727) 220-4321",
        ),
        Venue(
            id = 2, latitude = 43.2398, longitude = 76.956, name = "Nomad Grill", category = VenueCategory.RESTAURANT,
            description = "Charcoal grill with big sharing platters. Loud, friendly and perfect for a group dinner.",
            address = "Dostyk Ave 89, Almaty", rating = 4.5, priceFrom = 7800, tables = 24,
            openHour = 12, closeHour = 24, tags = listOf("Grill", "Groups"),
            phone = "+7 (727) 234-8900",
        ),
        Venue(
            id = 3, latitude = 43.2515, longitude = 76.939, name = "Apple Garden Bistro", category = VenueCategory.RESTAURANT,
            description = "Light seasonal dishes, fresh pastries and a quiet courtyard under old apple trees.",
            address = "Zheltoksan St 45, Almaty", rating = 4.6, priceFrom = 5200, tables = 14,
            openHour = 9, closeHour = 22, tags = listOf("Brunch", "Terrace", "Vegetarian"),
            phone = "+7 (727) 255-4545",
        ),
        Venue(
            id = 4, latitude = 43.244, longitude = 76.945, name = "Zhetysu Steakhouse", category = VenueCategory.RESTAURANT,
            description = "Dry-aged beef from local farms, a serious wine list and attentive service for special evenings.",
            address = "Furmanov St 220, Almaty", rating = 4.8, priceFrom = 14500, tables = 12,
            openHour = 17, closeHour = 24, tags = listOf("Steak", "Date night", "Wine"),
            phone = "+7 (727) 272-2200",
        ),
        Venue(
            id = 5, latitude = 43.218, longitude = 76.93, name = "Alatau Terrace", category = VenueCategory.RESTAURANT,
            description = "Rooftop restaurant with a view of the mountains. Book a window table at sunset.",
            address = "Al-Farabi Ave 77, Almaty", rating = 4.4, priceFrom = 9800, tables = 16,
            openHour = 12, closeHour = 24, tags = listOf("View", "Cocktails", "Terrace"),
            phone = "+7 (727) 299-7700",
        ),
        Venue(
            id = 6, latitude = 43.256, longitude = 76.948, name = "Baursak & Co", category = VenueCategory.RESTAURANT,
            description = "Cozy all-day cafe with the softest baursaks in town and a very long breakfast menu.",
            address = "Panfilov St 98, Almaty", rating = 4.3, priceFrom = 3600, tables = 10,
            openHour = 8, closeHour = 21, tags = listOf("Breakfast", "Budget", "Cafe"),
            phone = "+7 (727) 261-0098",
        ),
        Venue(
            id = 7, latitude = 43.275, longitude = 76.942, name = "Green Cue Billiards", category = VenueCategory.BILLIARDS,
            description = "Twelve Russian pyramid and pool tables, bright lighting and a bar with snacks. Beginners welcome.",
            address = "Seifullin Ave 410, Almaty", rating = 4.6, priceFrom = 4000, tables = 12,
            openHour = 12, closeHour = 24, tags = listOf("Pool", "Pyramid", "Bar"),
            phone = "+7 (727) 280-4100",
        ),
        Venue(
            id = 8, latitude = 43.248, longitude = 76.925, name = "Corner Pocket Club", category = VenueCategory.BILLIARDS,
            description = "Quiet club for serious players: tournament-grade tables and a coaching corner on weekday evenings.",
            address = "Tole Bi St 59, Almaty", rating = 4.8, priceFrom = 5500, tables = 8,
            openHour = 14, closeHour = 24, tags = listOf("Tournaments", "Coaching"),
            phone = "+7 (727) 244-0059",
        ),
        Venue(
            id = 9, latitude = 43.237, longitude = 76.916, name = "Kok-Tobe Pool Lounge", category = VenueCategory.BILLIARDS,
            description = "Lounge-style hall with sofas, cocktails and four pool tables. Great for a relaxed evening with friends.",
            address = "Satpayev St 30, Almaty", rating = 4.2, priceFrom = 4500, tables = 4,
            openHour = 16, closeHour = 24, tags = listOf("Lounge", "Cocktails", "Friends"),
            phone = "+7 (727) 250-3030",
        ),
        Venue(
            id = 10, latitude = 43.208, longitude = 76.895, name = "Eight Ball Lounge", category = VenueCategory.BILLIARDS,
            description = "Late-night pool hall with a jukebox, student discounts and a friendly crowd.",
            address = "Rozybakiev St 247, Almaty", rating = 4.1, priceFrom = 3000, tables = 10,
            openHour = 12, closeHour = 24, tags = listOf("Students", "Budget", "Pool"),
            phone = "+7 (727) 211-2470",
        ),
        Venue(
            id = 11, latitude = 43.253, longitude = 76.957, name = "Snooker House Almaty", category = VenueCategory.BILLIARDS,
            description = "The only full-size snooker tables in the city. Booking by the hour, equipment included.",
            address = "Nauryzbay Batyr St 18, Almaty", rating = 4.7, priceFrom = 6000, tables = 3,
            openHour = 15, closeHour = 24, tags = listOf("Snooker", "Premium"),
            phone = "+7 (727) 277-1818",
        ),
        Venue(
            id = 12, latitude = 43.25, longitude = 76.933, name = "Chalk & Cue", category = VenueCategory.BILLIARDS,
            description = "Neighbourhood billiard bar with craft beer, board games and weekly league nights.",
            address = "Gogol St 111, Almaty", rating = 4.4, priceFrom = 3800, tables = 6,
            openHour = 13, closeHour = 24, tags = listOf("League", "Craft beer", "Board games"),
            phone = "+7 (727) 233-1111",
        ),
    )
}
