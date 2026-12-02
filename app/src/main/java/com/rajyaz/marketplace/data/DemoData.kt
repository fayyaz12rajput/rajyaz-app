package com.rajyaz.marketplace.data

fun unsplash(id: String) = "https://images.unsplash.com/$id?auto=format&fit=crop&w=800&q=80"

object DemoData {
    // Service categories only — RAJYAZ lists services, not products.
    val categories = listOf(
        Category("beauty", "Beauty & Salon", "Beauty"),
        Category("home", "Home Services", "Home"),
        Category("digital", "Digital Marketing", "Digital"),
        Category("design", "Design & Creative", "Design"),
        Category("repair", "Repair & Maintenance", "Repair"),
        Category("education", "Education & Tutoring", "Education"),
        Category("health", "Health & Fitness", "Health"),
        Category("photo", "Photography & Video", "Photo"),
        Category("events", "Events & Planning", "Events"),
        Category("transport", "Transport & Delivery", "Transport")
    )

    val sellers = listOf(
        Seller("seller-1", "Ayesha Khan", "Ayesha Bridal Studio", 4.8f, 1240, isTopSeller = true, walletMethod = "EasyPaisa", walletNumber = "0301 2345678"),
        Seller("seller-2", "Bilal Ahmed", "Bilal Mobile Repair", 4.6f, 980, isTopSeller = true, walletMethod = "JazzCash", walletNumber = "0302 3456789"),
        Seller("seller-3", "Sana Malik", "Sana Jewellery Studio", 4.9f, 2150, isTopSeller = true, walletMethod = "EasyPaisa", walletNumber = "0303 4567890"),
        Seller("seller-4", "Usman Tariq", "Usman Fitness Club", 4.5f, 640, walletMethod = "JazzCash", walletNumber = "0304 5678901"),
        Seller("seller-5", "Hina Raza", "Hina Beauty Parlour", 4.7f, 430, walletMethod = "EasyPaisa", walletNumber = "0305 6789012"),
        Seller("seller-6", "Ali Raza", "Ali Home Services", 4.4f, 310, walletMethod = "JazzCash", walletNumber = "0306 7890123")
    )

    fun sellerById(id: String) = sellers.firstOrNull { it.id == id } ?: sellers.first()

    // Demo services only — no product listings.
    val services = listOf(
        Service(
            id = "s1", title = "Bridal Makeup Service", price = 25000.0, oldPrice = 32000.0,
            description = "Complete bridal makeup with hairstyling by certified artists. Home service available across the city. Includes trial session and premium cosmetics.",
            categoryKey = "beauty",
            imageUrls = listOf(
                unsplash("photo-1487412947147-5cebf100ffc2"),
                unsplash("photo-1596462502278-27bfdc403348"),
                unsplash("photo-1512496015851-a90fb38ba796")
            ),
            videoUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ForBiggerBlazes.mp4",
            sellerId = "seller-5", rating = 4.9f, sales = 320, isTrending = true, isBestSeller = true
        ),
        Service(
            id = "s2", title = "Home Deep Cleaning Service", price = 4000.0,
            description = "Professional deep home cleaning by trained staff. Kitchen, washrooms and full house packages available. All cleaning supplies included.",
            categoryKey = "home",
            imageUrls = listOf(
                unsplash("photo-1581578731548-c64695cc6952"),
                unsplash("photo-1584820927498-cfe5211fd8bf")
            ),
            sellerId = "seller-6", rating = 4.6f, sales = 540, isTrending = true, isBestSeller = true
        ),
        Service(
            id = "s3", title = "Mobile Repair Service", price = 1500.0,
            description = "Expert mobile and tablet repair with genuine parts and a 30-day service warranty. Screen, battery and software issues fixed. Doorstep pickup available.",
            categoryKey = "repair",
            imageUrls = listOf(
                unsplash("photo-1581092160562-40aa08e78837"),
                unsplash("photo-1511707171634-5f897ff02aa9")
            ),
            sellerId = "seller-2", rating = 4.7f, sales = 890, isTrending = true, isBestSeller = true
        ),
        Service(
            id = "s4", title = "Monthly Digital Marketing Package", price = 30000.0,
            description = "Full monthly digital marketing package: social media management, paid ads, content creation and monthly performance reports. Ideal for growing your business online.",
            categoryKey = "digital",
            imageUrls = listOf(
                unsplash("photo-1460925895917-afdab827c52f"),
                unsplash("photo-1533750349088-cd871a92f312")
            ),
            sellerId = "seller-2", rating = 4.6f, sales = 95, isTrending = true,
            isSubscription = true, subscriptionPeriod = "Monthly"
        ),
        Service(
            id = "s5", title = "Personal Fitness Training", price = 12000.0,
            description = "One-on-one personal fitness training with a certified trainer. Custom workout and diet plan, home or gym sessions, and weekly progress tracking.",
            categoryKey = "health",
            imageUrls = listOf(
                unsplash("photo-1571019613454-1cb2f99b2d8b"),
                unsplash("photo-1517836357463-d25dfeac3438")
            ),
            sellerId = "seller-4", rating = 4.5f, sales = 210, isBestSeller = true,
            isSubscription = true, subscriptionPeriod = "Monthly"
        ),
        Service(
            id = "s6", title = "Gold Jewellery Polishing & Repair", price = 2500.0,
            description = "Professional gold jewellery cleaning, polishing and repair by experienced goldsmiths. Your jewellery is handled with care and returned like new.",
            categoryKey = "beauty",
            imageUrls = listOf(
                unsplash("photo-1599643478518-a784e5dc4c8f"),
                unsplash("photo-1515562141207-7a88fb7ce338")
            ),
            sellerId = "seller-3", rating = 4.9f, sales = 150, isTrending = true
        ),
        Service(
            id = "s7", title = "Home Tutoring — Mathematics", price = 8000.0,
            description = "Experienced mathematics tutor for school and college students. Home visits or online classes, with weekly tests and progress reports for parents.",
            categoryKey = "education",
            imageUrls = listOf(
                unsplash("photo-1509228468518-180dd4864904"),
                unsplash("photo-1434030216411-0b793f4b4173")
            ),
            sellerId = "seller-1", rating = 4.8f, sales = 430, isTrending = true, isBestSeller = true
        ),
        Service(
            id = "s8", title = "Event Photography Session", price = 20000.0, oldPrice = 25000.0,
            description = "Professional event photography for weddings, engagements and family functions. Full-day coverage, edited album and same-week delivery.",
            categoryKey = "photo",
            imageUrls = listOf(
                unsplash("photo-1519741497674-611481863552"),
                unsplash("photo-1516035069371-29a1b244cc32")
            ),
            sellerId = "seller-1", rating = 4.7f, sales = 180, isTrending = true
        ),
        Service(
            id = "s9", title = "Logo & Brand Design Service", price = 15000.0,
            description = "Complete logo and brand identity design: logo, colour palette, business card and social media kit. Three revision rounds included.",
            categoryKey = "design",
            imageUrls = listOf(
                unsplash("photo-1626785774573-4b799315345d"),
                unsplash("photo-1561070791-2526d30994b5")
            ),
            sellerId = "seller-2", rating = 4.6f, sales = 120, isBestSeller = true
        ),
        Service(
            id = "s10", title = "AC Installation & Repair Service", price = 3500.0,
            description = "AC installation, gas refilling and complete repair service by trained technicians. All major brands serviced with a service warranty.",
            categoryKey = "repair",
            imageUrls = listOf(
                unsplash("photo-1621905251189-08b45d6a269e"),
                unsplash("photo-1581094794329-c8112a89af12")
            ),
            sellerId = "seller-6", rating = 4.4f, sales = 260
        ),
        Service(
            id = "s11", title = "Mehndi Artist Service", price = 5000.0,
            description = "Beautiful bridal and party mehndi by a professional artist. Home service available for weddings and festive occasions.",
            categoryKey = "beauty",
            imageUrls = listOf(
                unsplash("photo-1596462502278-27bfdc403348"),
                unsplash("photo-1487412947147-5cebf100ffc2")
            ),
            sellerId = "seller-5", rating = 4.7f, sales = 380, isBestSeller = true
        ),
        Service(
            id = "s12", title = "Wedding Event Planning Service", price = 150000.0,
            description = "Complete wedding event planning: venue decoration, catering coordination, photography and guest management. One team for your whole event.",
            categoryKey = "events",
            imageUrls = listOf(
                unsplash("photo-1519167758481-83f550bb49b3"),
                unsplash("photo-1464366400600-7168b8af9bc3")
            ),
            sellerId = "seller-1", rating = 4.8f, sales = 45, isTrending = true
        )
    )

    val sampleReviews = listOf(
        Review("r1", "Fatima Z.", 5, "Excellent service! The work was done on time and exactly as promised. Highly recommended seller.", "2 days ago"),
        Review("r2", "Ahmed R.", 4, "Very good service and quick response. The quality could be a little better in places, but overall happy.", "1 week ago"),
        Review("r3", "Maryam S.", 5, "I have booked this service twice now. Both times the quality was outstanding. Thank you!", "2 weeks ago"),
        Review("r4", "Hassan M.", 5, "Professional service at a fair price. The seller replied quickly and helped with all my questions.", "3 weeks ago")
    )

    fun reviewsFor(serviceId: String): List<Review> = sampleReviews
}
