# RAJYAZ — Online E-Store Marketplace (Android)

RAJYAZ is a native Android marketplace app where users register, sell products
and services, buy, chat with sellers and negotiate prices.

## Features

- **Login / Sign Up (3D style)** — a little cartoon boat mascot guides the
  user through every field (name, Gmail, phone, WhatsApp, password, confirm
  password). Real Supabase Auth: sign up, then log in with the same password.
- **Home screen** — trending top products, 10 categories, an auto-playing
  best-sellers carousel, trending postings, trending services and top sellers.
- **Product detail** — gallery of up to 5 photos + 1 video, title, price,
  description, customer reviews, star rating, sales count and seller details.
- **Chat** — message sellers, make price offers; a small boat shows the
  registered customer's details (name, phone, WhatsApp).
- **Sell** — list a product or service; a category must be selected and is
  saved with the product.
- **Cart & Checkout** — Add to Cart or Buy; pay with EasyPaisa, JazzCash,
  bank transfer or card, and upload the payment screenshot as proof.
- **Escrow-style orders** — every order stays **Pending** and the payment is
  held by RAJYAZ until the admin (Fayyaz) accepts it. The admin sees every
  order with buyer + seller information and the payment proof, and can
  Accept or Reject it. The buyer sees the order status too.
- **Black footer** with Muhammad Fayyaz, Founder & CEO profile details.

Listings are clearly labelled **Demo** samples until real sellers post.
Accounts and orders are real (Supabase Auth).

## Tech

- Kotlin + Jetpack Compose, Material 3
- Supabase Auth (REST) — project `ptqabjgwahcomvvbftdk`
- Coil (images), ExoPlayer / Media3 (product videos), DataStore (local state)

## Build

```bash
gradle assembleDebug
```

(Gradle 8.7 + JDK 17 + Android SDK 34. Or run `gradle wrapper` once to
generate `./gradlew`, then use `./gradlew assembleDebug`.)

The debug APK is produced at
`app/build/outputs/apk/debug/app-debug.apk`.

Pushing to `main` also builds the APK automatically in GitHub Actions and
attaches it to the **v1.0** release.

## Configuration

The Supabase project URL and **anon public key** live in
`app/src/main/java/com/rajyaz/marketplace/data/Models.kt`.
The anon key is a public client key by design and is safe to ship in the app.
Never commit a `service_role` key or any password.
