package com.franckmbeutcha.interactiveflight.data.local

import com.franckmbeutcha.interactiveflight.domain.model.Airport

object AirportDataSource {

    val airports: List<Airport> = listOf(
        Airport("YYZ", "Toronto Pearson International Airport", "Toronto", "Canada", 43.6777, -79.6248),
        Airport("YUL", "Montréal-Trudeau International Airport", "Montréal", "Canada", 45.4706, -73.7408),
        Airport("YVR", "Vancouver International Airport", "Vancouver", "Canada", 49.1967, -123.1815),
        Airport("JFK", "John F. Kennedy International Airport", "New York", "United States", 40.6413, -73.7781),
        Airport("LAX", "Los Angeles International Airport", "Los Angeles", "United States", 33.9416, -118.4085),
        Airport("SFO", "San Francisco International Airport", "San Francisco", "United States", 37.6213, -122.3790),
        Airport("ORD", "Chicago O'Hare International Airport", "Chicago", "United States", 41.9742, -87.9073),
        Airport("MIA", "Miami International Airport", "Miami", "United States", 25.7959, -80.2870),
        Airport("ATL", "Hartsfield-Jackson Atlanta International Airport", "Atlanta", "United States", 33.6407, -84.4277),
        Airport("LHR", "London Heathrow Airport", "London", "United Kingdom", 51.4700, -0.4543),
        Airport("CDG", "Paris Charles de Gaulle Airport", "Paris", "France", 49.0097, 2.5479),
        Airport("AMS", "Amsterdam Airport Schiphol", "Amsterdam", "Netherlands", 52.3105, 4.7683),
        Airport("FRA", "Frankfurt Airport", "Frankfurt", "Germany", 50.0379, 8.5622),
        Airport("MAD", "Adolfo Suárez Madrid–Barajas Airport", "Madrid", "Spain", 40.4983, -3.5676),
        Airport("FCO", "Rome Fiumicino Airport", "Rome", "Italy", 41.8003, 12.2389),
        Airport("DXB", "Dubai International Airport", "Dubai", "United Arab Emirates", 25.2532, 55.3657),
        Airport("DOH", "Hamad International Airport", "Doha", "Qatar", 25.2731, 51.6081),
        Airport("HND", "Tokyo Haneda Airport", "Tokyo", "Japan", 35.5494, 139.7798),
        Airport("SIN", "Singapore Changi Airport", "Singapore", "Singapore", 1.3644, 103.9915),
        Airport("HKG", "Hong Kong International Airport", "Hong Kong", "Hong Kong", 22.3080, 113.9185),
        Airport("SYD", "Sydney Kingsford Smith Airport", "Sydney", "Australia", -33.9399, 151.1753),
        Airport("JNB", "O.R. Tambo International Airport", "Johannesburg", "South Africa", -26.1392, 28.2460)
    )
}