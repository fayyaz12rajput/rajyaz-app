package com.rajyaz.marketplace.data

fun unsplash(id: String) = "https://images.unsplash.com/$id?auto=format&fit=crop&w=800&q=80"

object DemoData {
    val categories = listOf(
        Category("fashion", "Fashion", "Fashion"),
        Category("jewellery", "Jewellery", "Jewellery"),
        Category("electronics", "Electronics", "Electronics"),
        Category("beauty", "Beauty", "Beauty"),
        Category("home", "Home & Living", "Home"),
        Category("sports", "Sports", "Sports"),
        Category("toys", "Toys & Kids", "Toys"),
        Category("books", "Books", "Books"),
        Category("groceries", "Groceries", "Groceries"),
        Category("services", "Services", "Services")
    )

    val sellers = listOf(
        Seller("seller-1", "Ayesha Khan", "Ayesha Fashion House", 4.8f, 1240, isTopSeller = true),
        Seller("seller-2", "Bilal Ahmed", "Bilal Electronics", 4.6f, 980, isTopSeller = true),
        Seller("seller-3", "Sana Malik", "Sana Jewellers", 4.9f, 2150, isTopSeller = true),
        Seller("seller-4", "Usman Tariq", "Usman Sports Store", 4.5f, 640),
        Seller("seller-5", "Hina Raza", "Hina Beauty Parlour", 4.7f, 430),
        Seller("seller-6", "Ali Raza", "Ali Home Store", 4.4f, 310)
    )

    fun sellerById(id: String) = sellers.firstOrNull { it.id == id } ?: sellers.first()

    val products = listOf(
        Product(
            id = "p1", title = "Royal Gold Necklace Set", price = 12500.0, oldPrice = 15999.0,
            description = "Elegant 22k gold-plated necklace set with matching earrings. Perfect for weddings and special occasions. Premium finish with a lifetime polish guarantee.",
            categoryKey = "jewellery",
            imageUrls = listOf(
                unsplash("photo-1599643478518-a784e5dc4c8f"),
                unsplash("photo-1515562141207-7a88fb7ce338"),
                unsplash("photo-1573408301185-9146fe634ad0")
            ),
            videoUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ForBiggerBlazes.mp4",
            sellerId = "seller-3", rating = 4.9f, sales = 320, isTrending = true, isBestSeller = true
        ),
        Product(
            id = "p2", title = "Luxury Leather Handbag", price = 8500.0, oldPrice = 10999.0,
            description = "Premium genuine leather handbag with gold-tone hardware, spacious interior and adjustable strap. A timeless piece for every wardrobe.",
            categoryKey = "fashion",
            imageUrls = listOf(
                unsplash("photo-1584917865442-de89df76afd3"),
                unsplash("photo-1548036328-c9fa89d128fa")
            ),
            sellerId = "seller-1", rating = 4.8f, sales = 540, isTrending = true, isBestSeller = true
        ),
        Product(
            id = "p3", title = "Classic Chrono Watch", price = 14999.0,
            description = "Stainless steel chronograph watch with sapphire glass and water resistance up to 50m. A statement of class and precision.",
            categoryKey = "fashion",
            imageUrls = listOf(
                unsplash("photo-1523170335258-f5ed11844a49"),
                unsplash("photo-1524592094714-0f0654e20314")
            ),
            sellerId = "seller-1", rating = 4.7f, sales = 210, isTrending = true
        ),
        Product(
            id = "p4", title = "Wireless Noise-Cancelling Headphones", price = 6999.0, oldPrice = 8999.0,
            description = "Bluetooth 5.3 headphones with active noise cancellation, 40 hours of battery life and deep bass. Ideal for music, calls and travel.",
            categoryKey = "electronics",
            imageUrls = listOf(
                unsplash("photo-1505740420928-5e560c06d30e"),
                unsplash("photo-1583394838336-acd977736f90")
            ),
            sellerId = "seller-2", rating = 4.6f, sales = 890, isTrending = true, isBestSeller = true
        ),
        Product(
            id = "p5", title = "Red Running Sneakers", price = 5500.0,
            description = "Lightweight breathable running sneakers with cushioned soles and durable grip. Comfort for daily runs and casual wear.",
            categoryKey = "sports",
            imageUrls = listOf(
                unsplash("photo-1542291026-7eec264c27ff"),
                unsplash("photo-1595950653106-6c9ebd614d3a")
            ),
            sellerId = "seller-4", rating = 4.5f, sales = 430, isBestSeller = true
        ),
        Product(
            id = "p6", title = "Rose Gold Diamond Ring", price = 22000.0, oldPrice = 26000.0,
            description = "Handcrafted rose gold ring with a brilliant-cut zircon stone. Comes in a luxury gift box with certificate of authenticity.",
            categoryKey = "jewellery",
            imageUrls = listOf(
                unsplash("photo-1605100804763-247f67b3557e"),
                unsplash("photo-1603561591411-07134e71a2a9")
            ),
            sellerId = "seller-3", rating = 4.9f, sales = 150, isTrending = true
        ),
        Product(
            id = "p7", title = "Smartphone Pro Max 256GB", price = 185000.0,
            description = "Flagship smartphone with a 6.7-inch AMOLED display, 256GB storage, pro camera system and all-day battery. PTA approved.",
            categoryKey = "electronics",
            imageUrls = listOf(
                unsplash("photo-1511707171634-5f897ff02aa9"),
                unsplash("photo-1592750475338-74b7b21085ab")
            ),
            sellerId = "seller-2", rating = 4.6f, sales = 95, isBestSeller = true
        ),
        Product(
            id = "p8", title = "Floral Summer Dress", price = 3200.0, oldPrice = 4500.0,
            description = "Soft breathable floral summer dress with a flattering fit. Available in all sizes. Perfect for casual days and outings.",
            categoryKey = "fashion",
            imageUrls = listOf(
                unsplash("photo-1595777457583-95e059d581b8"),
                unsplash("photo-1572804013309-59a88b7e92f1")
            ),
            sellerId = "seller-1", rating = 4.7f, sales = 760, isTrending = true
        ),
        Product(
            id = "p9", title = "Professional Makeup Kit", price = 4800.0,
            description = "Complete professional makeup kit with 24 eyeshadows, lipsticks, brushes and blush. Long-lasting, skin-friendly formula.",
            categoryKey = "beauty",
            imageUrls = listOf(
                unsplash("photo-1596462502278-27bfdc403348"),
                unsplash("photo-1522335789203-aabd1fc54bc9")
            ),
            sellerId = "seller-5", rating = 4.7f, sales = 380, isBestSeller = true
        ),
        Product(
            id = "p10", title = "Modern 3-Seater Sofa", price = 65000.0, oldPrice = 78000.0,
            description = "Premium fabric 3-seater sofa with solid wood frame and high-density foam. Comfort and style for your living room.",
            categoryKey = "home",
            imageUrls = listOf(
                unsplash("photo-1555041469-a586c61ea9bc"),
                unsplash("photo-1493663284031-b7e3aefcae8e")
            ),
            sellerId = "seller-6", rating = 4.4f, sales = 60
        ),
        Product(
            id = "p11", title = "DSLR Camera 24MP", price = 145000.0,
            description = "24MP DSLR camera with 18-55mm kit lens, full HD video and Wi-Fi. Perfect for photography lovers and professionals.",
            categoryKey = "electronics",
            imageUrls = listOf(
                unsplash("photo-1516035069371-29a1b244cc32"),
                unsplash("photo-1502920917128-1aa500764cbd")
            ),
            sellerId = "seller-2", rating = 4.8f, sales = 45, isTrending = true
        ),
        Product(
            id = "p12", title = "Kids Educational Toy Set", price = 2500.0,
            description = "Fun and educational building block set for kids aged 3+. Safe, colourful and great for learning through play.",
            categoryKey = "toys",
            imageUrls = listOf(
                unsplash("photo-1558060370-d644479cb6f7"),
                unsplash("photo-1596461404969-9ae70f2830c1")
            ),
            sellerId = "seller-4", rating = 4.5f, sales = 290
        )
    )

    val services = listOf(
        ServiceItem(
            id = "s1", title = "Bridal Makeup Service", price = 25000.0,
            description = "Complete bridal makeup with hairstyling by certified artists. Home service available across the city.",
            categoryKey = "services", imageUrl = unsplash("photo-1487412947147-5cebf100ffc2"),
            sellerId = "seller-5", rating = 4.9f
        ),
        ServiceItem(
            id = "s2", title = "Home Cleaning Service", price = 4000.0,
            description = "Professional deep home cleaning by trained staff. Kitchen, washrooms and full house packages available.",
            categoryKey = "services", imageUrl = unsplash("photo-1581578731548-c64695cc6952"),
            sellerId = "seller-6", rating = 4.6f
        ),
        ServiceItem(
            id = "s3", title = "Mobile Repair Service", price = 1500.0,
            description = "Expert mobile and tablet repair with genuine parts and 30-day service warranty. Doorstep pickup available.",
            categoryKey = "services", imageUrl = unsplash("photo-1581092160562-40aa08e78837"),
            sellerId = "seller-2", rating = 4.7f
        )
    )

    val sampleReviews = listOf(
        Review("r1", "Fatima Z.", 5, "Excellent quality! The product arrived on time and exactly as described. Highly recommended seller.", "2 days ago"),
        Review("r2", "Ahmed R.", 4, "Very good product and fast delivery. Packaging could be a little better, but overall happy.", "1 week ago"),
        Review("r3", "Maryam S.", 5, "I have ordered twice from this shop. Both times the quality was outstanding. Thank you!", "2 weeks ago"),
        Review("r4", "Hassan M.", 5, "Genuine product at a fair price. The seller replied quickly and helped with all my questions.", "3 weeks ago")
    )

    fun reviewsFor(productId: String): List<Review> = sampleReviews
}
