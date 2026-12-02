# RAJYAZ — Services Marketplace (Android)

RAJYAZ is a native Android services marketplace app where users register,
offer services, buy services and subscriptions, chat with sellers and
negotiate prices. There are no product listings — only services.

## Features

- **Login / Sign Up (3D style)** — a little cartoon boat mascot guides the
  user through every field (name, Gmail, phone, WhatsApp, password, confirm
  password). Real Supabase Auth: sign up, then log in with the same password.
  At sign up you choose a role: **Buyer** (book services) or **Seller**
  (offer services). Sellers attach their own EasyPaisa / JazzCash wallet.
- **Home screen** — trending top services, 10 service categories, an
  auto-playing best-selling services carousel, trending service postings
  and top sellers.
- **Service detail** — gallery of up to 5 photos + 1 video, title, price,
  description, customer reviews, star rating, bookings count, seller details
  and the seller's own receiving wallet.
- **Chat** — message sellers, make price offers; a small boat shows the
  registered customer's details (name, phone, WhatsApp).
- **Offer a Service (sellers only)** — list a service or a subscription
  service; a category must be selected and is saved with the service.
- **Cart & Checkout** — Add to Cart or Buy Service; pay with EasyPaisa or
  JazzCash to the platform **Raast ID 03198698102 (Muhammad Fayyaz)** and
  upload the payment screenshot as proof.
- **Escrow-style orders** — every order stays **Pending** and the payment is
  held by RAJYAZ until the admin accepts it. Payment approval happens only
  in the **Admin Panel**, which is visible only when signed in with the
  admin email `mfayyazrajput1@gmail.com`. No other account sees any admin
  controls. The admin approves or rejects orders and manages customers and
  sellers from the Admin Panel. The buyer sees the order status too.
- **Black footer** with Muhammad Fayyaz, Founder & CEO profile details.

Listings are clearly labelled **Demo** samples until real sellers post.
Accounts and orders are real (Supabase Auth).

## Tech

- Kotlin + Jetpack Compose, Material 3
- Supabase Auth (REST) — project `ptqabjgwahcomvvbftdk`
- Coil (images), ExoPlayer / Media3 (service videos), DataStore (local state)

## Build

```bash
gradle assembleDebug
```

(Gradle 8.7 + JDK 17 + Android SDK 34. Or run `gradle wrapper` once to
generate `./gradlew`, then use `./gradlew assembleDebug`.)

The debug APK is produced at
`app/build/outputs/apk/debug/app-debug.apk`.

Pushing to `main` also builds the APK automatically in GitHub Actions and
attaches it to the release.

## Configuration

The Supabase project URL and **anon public key** live in
`app/src/main/java/com/rajyaz/marketplace/data/Models.kt`.
The anon key is a public client key by design and is safe to ship in the app.
Never commit a `service_role` key or any password.
