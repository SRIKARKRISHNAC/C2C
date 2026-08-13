# C2C - Creator-First Social Media Platform

A Kotlin Multiplatform (KMP) prototype for the C2C platform - a creator-first social media platform built around Reputation Score (RS) instead of engagement metrics.

## Features Implemented

### Core Models
- **User** - Profile with Reputation Score, Creator Rank, verification status
- **Post** - Content with metrics (views, likes, saves, shares, comments)
- **ReputationScore** - RS calculation with rank progression (Bronze → Icon)
- **BloomGarden** - Visual reputation system with blooms, biomes, seasons
- **Economy** - Gem packages, transactions, creator earnings, payouts

### Reputation System
- **RP Actions**: View (+10), Like (+15), Save (+25), Share (+20), Meaningful Comment (+18), Follow (+30), Profile Visit (+2)
- **Violations**: Confirmed Report (-100), Spam (-250), Fake Engagement (-300), Harassment (-400), Copyright (-500), Hate Speech (-500)
- **Ranks**: Bronze → Silver → Gold → Platinum → Diamond → Elite → Legendary → Icon
- **Appeal System** for violations

### Bloom Effect (Visual Reputation)
- **Seeds**: Save, Full Rewatch, In-Timeline Reaction
- **Growth Stages**: Seed → Sprouting → Growing → Blooming → Cascading → Steady → Wilting → Fossil
- **Biomes**: Kitchen, Studio, Lab, Stage, Workshop, Arena, Sanctuary, Atelier, Observatory, Mixed
- **Seasons**: 8-week cycles with ambient themes
- **Yearbook**: Annual garden snapshots

### Screens
- **Auth**: Login/Register with validation (email, phone, DOB, country)
- **Home Feed**: Rank-based feed with video/image posts
- **Profile**: User profile with stats, reputation, rank progress, posts (list/grid)
- **Creator Dashboard**: Reputation overview, earnings, performance metrics, top posts, audience insights, quick actions
- **Garden**: Bloom visualization placeholder
- **Gem Shop**: Gem package purchasing
- **Settings/Notifications**: Placeholder screens

### Architecture
- **KMP** with Compose Multiplatform (Android + iOS)
- **Repository Pattern** with mock implementations
- **StateFlow** for reactive UI state
- **Material 3** theming with custom C2C green brand color
- **Coil** for image loading
- **Navigation** with type-safe routes

## Project Structure

```
C2CApp/
├── composeApp/
│   ├── src/
│   │   ├── commonMain/
│   │   │   ├── kotlin/com/c2c/
│   │   │   │   ├── model/          # Data models (User, Post, ReputationScore, Bloom, Economy)
│   │   │   │   ├── repository/     # Repository interfaces & mock implementations
│   │   │   │   ├── ui/
│   │   │   │   │   ├── screen/     # Compose screens (Auth, Home, Profile, Dashboard, etc.)
│   │   │   │   │   ├── component/  # Reusable UI components
│   │   │   │   │   ├── theme/      # Material 3 theme & colors
│   │   │   │   │   └── navigation/ # Navigation graph
│   │   │   │   └── util/           # ReputationCalculator, BloomEngine
│   │   │   └── androidMain/        # Android-specific code
│   │   └── iosMain/                # iOS-specific code
│   ├── build.gradle.kts
│   └── AndroidManifest.xml
├── gradle/
│   └── libs.versions.toml          # Version catalog
├── build.gradle.kts
├── settings.gradle.kts
└── gradle.properties
```

## Getting Started

### Prerequisites
- JDK 17+
- Android Studio Koala+ (for Android)
- Xcode 15+ (for iOS)
- Kotlin 2.0.0

### Build & Run Android
```bash
./gradlew :composeApp:assembleDebug
# Or open in Android Studio and run MainActivity
```

### Build & Run iOS
```bash
./gradlew :composeApp:podspec
cd composeApp/build/ios-frameworks
# Open Xcode project and run
```

Or use the Kotlin Multiplatform wizard template for full Xcode integration.

## Key Classes

### ReputationCalculator
```kotlin
// Apply positive action
ReputationCalculator.applyPositiveAction(score, RPAction.Save, postId)

// Apply violation
ReputationCalculator.applyViolation(score, ViolationType.SpamActivity, "Spam detected")

// Appeal violation
ReputationCalculator.appealViolation(score, violationId, approved = true)
```

### BloomEngine
```kotlin
// Plant bloom from deep engagement
BloomEngine.plantBloom(garden, creatorId, username, rank, SeedType.Save)

// Update garden with latest creator ranks
BloomEngine.updateGarden(garden, creatorRanksMap)

// Record interaction to prevent wilting
BloomEngine.recordInteraction(garden, creatorId)
```

## Mock Data
The prototype includes realistic mock data for:
- 2 demo creators (Alex Chen - Gold rank, Sarah Kim - Silver rank)
- 3 sample posts with metrics
- Reputation history with RP events
- Gem packages (₹99-999)
- Creator earnings simulation

## Next Steps for Production
1. **Backend Integration** - Replace mock repositories with API client
2. **Database** - Room for Android, SQLite/CoreData for iOS
3. **Authentication** - Firebase Auth / custom backend
4. **Video Player** - ExoPlayer (Android) / AVPlayer (iOS) integration
5. **Push Notifications** - Firebase Cloud Messaging
6. **Analytics** - Custom events for RS actions
7. **Moderation Tools** - Admin dashboard
8. **Real-time** - WebSocket for live updates
9. **Payments** - Razorpay/Stripe integration for gems
10. **Testing** - Unit, integration, UI tests

## License
Proprietary - C2C Platform