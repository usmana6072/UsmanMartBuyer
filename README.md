# UsmanMart Buyer

**UsmanMart Buyer** is a native Android e-commerce application designed for online shoppers. The app provides a smooth, modern shopping experience allowing buyers to browse products, explore seller stores, manage shopping carts, place and track orders, engage in real-time chat with store sellers, and receive instant push notifications.

Built with **Java** and **Material 3 Design Principles**, the application integrates with **Firebase Services** for authentication, real-time messaging, and order synchronization, alongside **Cloudinary** for image hosting and **Retrofit 2** for Google FCM v1 API push notifications.

---

## Overview

UsmanMart Buyer serves as the primary buyer interface for the UsmanMart e-commerce platform. It addresses key online shopping requirements:
- **Product Discovery**: Enables buyers to easily search, filter by category, and view featured products.
- **Store Interaction**: Allows buyers to explore individual store profiles and communicate directly with sellers via real-time messaging.
- **Seamless Checkout**: Streamlines shopping cart management, address entry, and order placement.
- **Order Tracking & Communication**: Provides transparent status tracking across order stages (Processing, Out for Delivery, Delivered, Returns) with automated push notifications.

Developed by **M. Usman Ali** ([`usmana6072`](https://github.com/usmana6072)) & **TechTitans**.

---

## Screenshots

> **Note**: Add your application screenshots to the `docs/screenshots/` directory using the filenames below to display visual previews on GitHub.

| Home Catalog & Search | Product Details Page |
| :---: | :---: |
| ![Home Catalog Screen](docs/screenshots/home.png) | ![Product Details Screen](docs/screenshots/product_details.png) |

| Shopping Cart & Checkout | Real-Time Chat with Seller | User Profile & Orders |
| :---: | :---: | :---: |
| ![Cart Screen](docs/screenshots/cart.png) | ![Chat Screen](docs/screenshots/chat.png) | ![Profile Screen](docs/screenshots/profile.png) |

---

## Features

### 🔐 Authentication & User Account
- **Flexible Sign-In**: Email/password authentication and Google Sign-In via Google Credential Manager & Play Services Auth.
- **User Registration**: Secure account creation for new buyers.
- **Profile Management**: Profile photo updates powered by Cloudinary CDN and Drjacky ImagePicker.
- **Address Management**: Delivery address management and updates.

### 🛍️ Product Catalog & Store Exploration
- **Home Feed**: Product catalog feed with search functionality and horizontal category filters.
- **Product Details**: Multi-image ViewPager2 carousel with page indicator, pricing, stock information, and rating reviews.
- **Seller Store View**: Dedicated store profile view showing store banner, rating, seller details, and full store inventory.
- **Product Reviews**: Customer rating and review dialog submission system.

### 🛒 Cart & Checkout Flow
- **Shopping Cart**: Real-time quantity adjustments, subtotal calculations, and item removal.
- **Checkout Process**: Address selection and order confirmation workflow.

### 📦 Order Tracking & History
- **Order Breakdown**: Categorized tracking for *Delivered*, *Processing*, *Out for Delivery*, and *Returned* orders.
- **Order Details**: Full order status breakdown with itemized summaries.

### 💬 Real-Time Chat & Push Notifications
- **Seller Messaging**: Direct real-time 1-on-1 chat between buyer and seller using Firebase Realtime Database.
- **Push Notifications**: Automated background and foreground push notifications triggered on new messages via Firebase Cloud Messaging (FCM v1 API) and Retrofit.

---

## Tech Stack

| Technology | Purpose |
| :--- | :--- |
| **Java** | Core application programming language |
| **Android SDK (SDK 36)** | Platform frameworks & Material 3 UI components |
| **Android ViewBinding** | Null-safe layout view referencing |
| **Firebase Auth** | User authentication & Google Credential Manager integration |
| **Firebase Realtime Database** | Real-time chat synchronization |
| **Firebase Cloud Firestore** | Product, store, and order data storage |
| **Firebase Cloud Messaging (FCM)** | Real-time push notifications service |
| **Retrofit 2 & Gson** | REST API client for Google FCM v1 notification service |
| **Cloudinary Android SDK** | Cloud image uploading & media management |
| **Picasso** | Asynchronous image loading & memory caching |
| **ViewPager2 & CircleIndicator** | Product image gallery carousel |
| **Drjacky ImagePicker** | Gallery image selector for user avatars |

---

## Architecture

UsmanMart Buyer uses a component-based Android architecture organized into modular packages:

```
UI & View Layer (Activities & Fragments)
       │
       ├── ViewBinding (Null-safe UI referencing)
       │
       ▼
Data Layer & Models
       │
       ├── Firebase Firestore (Products, Stores, Orders)
       ├── Firebase Realtime Database (Real-time Messaging)
       ├── Firebase Auth (Authentication & User Sessions)
       ├── Cloudinary CDN (Image Hosting)
       └── Retrofit 2 + FCM v1 API (Push Notifications)
```

### Component Breakdown
- **Activities & Fragments (`com.techtitans.usman.usmanmartbuyer`)**:
  - `MainActivity`: Primary container activity managing bottom navigation tabs (`HomeFragment`, `CartFragment`, `MessageFragment`, `AboutFragment`).
  - `ProductDetailsActivity`: Shows product images carousel, reviews, and cart actions.
  - `StoreViewActivity`: Displays seller store profile and store products grid.
  - `ChatActivity`: Real-time chat view handling message exchanges and triggering push notifications.
  - `CheckOutActivity`, `OrderDetailsActivity`, `SingleOrderDetails`: Handles order placement and order history.
  - `SignInActivity`, `SignUpActvity`: Manages user authentication and session creation.
  - `EditProfileActivity`, `EditAddressActivity`: Account and address modification views.

- **Adapters (`recyclerViewAdapters/`)**:
  - `ProductViewHomePageAdapter`, `CategoryViewHomePageAdapter`: Catalog grids and carousels.
  - `ProductViewCartViewAdapter`: Cart item list rendering and quantity calculation.
  - `ChatDetailsAdapter`, `ChatItemAdapter`: Real-time conversation list and message bubble rendering.
  - `OrdersPageAdapter`, `ReviewAdapter`: Orders list and product review cards.

- **Services & Helpers (`services/` & `helperclasses/`)**:
  - `MyFirebaseMessagingService`: Handles FCM background/foreground push notifications.
  - `FcmAccessTokenManager`: Handles OAuth2 authentication token generation for FCM v1 API.
  - `NotificationSender`: Prepares and posts notification payloads via Retrofit.

---

## Project Structure

```text
usmanmartbuyer/
├── app/
│   ├── build.gradle
│   └── src/
│       └── main/
│           ├── AndroidManifest.xml
│           ├── java/com/techtitans/usman/usmanmartbuyer/
│           │   ├── fragments/
│           │   │   ├── AboutFragment.java
│           │   │   ├── CartFragment.java
│           │   │   ├── HomeFragment.java
│           │   │   └── MessageFragment.java
│           │   ├── helperclasses/
│           │   │   ├── Data.java
│           │   │   ├── FcmAccessTokenManager.java
│           │   │   └── NotificationSender.java
│           │   ├── interfaces/
│           │   │   ├── ApiService.java
│           │   │   ├── OnCallBackListener.java
│           │   │   └── OnCategoryClickListener.java
│           │   ├── models/
│           │   │   ├── BuyerModel.java
│           │   │   ├── OrderModel.java
│           │   │   ├── Product.java
│           │   │   ├── ReviewModel.java
│           │   │   └── StoreModel.java
│           │   ├── recyclerViewAdapters/
│           │   │   ├── CategoryViewHomePageAdapter.java
│           │   │   ├── ChatDetailsAdapter.java
│           │   │   ├── ChatItemAdapter.java
│           │   │   ├── OrdersPageAdapter.java
│           │   │   ├── ProductViewCartViewAdapter.java
│           │   │   ├── ProductViewHomePageAdapter.java
│           │   │   └── ReviewAdapter.java
│           │   ├── recyclerViewModals/
│           │   │   ├── CategoryModel.java
│           │   │   └── MessageModel.java
│           │   ├── services/
│           │   │   └── MyFirebaseMessagingService.java
│           │   ├── ChatActivity.java
│           │   ├── CheckOutActivity.java
│           │   ├── EditAddressActivity.java
│           │   ├── EditProfileActivity.java
│           │   ├── MainActivity.java
│           │   ├── OrderDetailsActivity.java
│           │   ├── ProductDetailsActivity.java
│           │   ├── SignInActivity.java
│           │   ├── SignUpActvity.java
│           │   ├── SingleOrderDetails.java
│           │   ├── StoreViewActivity.java
│           │   └── ViewPagerAdapterProductDetailsPage.java
│           └── res/
│               ├── drawable/
│               ├── layout/
│               ├── menu/
│               ├── values/
│               └── xml/
├── gradle/
│   └── libs.versions.toml
├── build.gradle
└── README.md
```

---

## Configuration & Setup

### Requirements
- **JDK Version**: Java 11
- **Android Studio**: Ladybug / 2024.2.1 or newer
- **Compile SDK**: 36
- **Min SDK**: 33

### Build Instructions
1. Clone the repository:
   ```bash
   git clone https://github.com/usmana6072/usmanmartbuyer.git
   cd usmanmartbuyer
   ```
2. Open the project in Android Studio.
3. Ensure `google-services.json` is configured in the `app/` directory for Firebase integration.
4. Build the project using Gradle:
   ```bash
   ./gradlew assembleDebug
   ```

---

## License & Credits

Developed by **M. Usman Ali** ([`usmana6072`](https://github.com/usmana6072)) and **TechTitans**.
