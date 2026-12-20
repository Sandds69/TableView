package kz.kbtu.tableview.data.repository

import kz.kbtu.tableview.data.remote.dto.VenueDto
import kz.kbtu.tableview.domain.model.Venue
import kz.kbtu.tableview.domain.model.VenueCategory

/** API class -> our model class. */
fun VenueDto.toDomain(): Venue = Venue(
    id = id,
    name = name,
    category = if (category.equals("billiards", ignoreCase = true)) {
        VenueCategory.BILLIARDS
    } else {
        VenueCategory.RESTAURANT
    },
    description = description,
    address = address,
    latitude = latitude,
    longitude = longitude,
    rating = rating,
    priceFrom = priceFrom,
    tables = tables,
    openHour = openHour,
    closeHour = closeHour,
    tags = tags.orEmpty(),
    hasFloorPlan = hasFloorPlan ?: (id == 100 || name.contains("Demo", ignoreCase = true)),
)
