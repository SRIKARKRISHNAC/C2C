# Implementation Plan - Fix Posting & Edge-to-Edge Robustness

This plan addresses the broken "Post" functionality and ensures the app's UI is robust and correctly handles edge-to-edge display on all screens.

## User Review Required

> [!IMPORTANT]
> The current "Post" implementation doesn't have a real image picker. I will implement the logic to save the post metadata to Supabase (or the mock repository) using a placeholder image for now. If you need a real image picker, let me know.

## Proposed Changes

### [Architecture & ViewModels]

I will introduce ViewModels to separate UI from business logic and ensure state is preserved correctly.

#### [NEW] [PostViewModel.kt](file:///C:/Users/Srikar%20Krishna/OneDrive/Documents/Default%20Project/C2CApp/composeApp/src/commonMain/kotlin/com/c2c/ui/viewmodel/PostViewModel.kt)
- Manage home feed and user posts.
- Handle `createPost`, `likePost`, and `addComment` actions.

#### [NEW] [AuthViewModel.kt](file:///C:/Users/Srikar%20Krishna/OneDrive/Documents/Default%20Project/C2CApp/composeApp/src/commonMain/kotlin/com/c2c/ui/viewmodel/AuthViewModel.kt)
- Manage current user session and profile.

---

### [UI Fixes - Posting]

#### [MODIFY] [MiscScreens.kt](file:///C:/Users/Srikar%20Krishna/OneDrive/Documents/Default%20Project/C2CApp/composeApp/src/commonMain/kotlin/com/c2c/ui/screen/MiscScreens.kt)
- Update `CreatePostScreen` to accept `PostViewModel`.
- Wire up the "Post Now" button to `viewModel.createPost()`.
- Ensure loading states are handled.

---

### [UI Fixes - Edge-to-Edge]

#### [MODIFY] [Navigation.kt](file:///C:/Users/Srikar%20Krishna/OneDrive/Documents/Default%20Project/C2CApp/composeApp/src/commonMain/kotlin/com/c2c/ui/navigation/Navigation.kt)
- Ensure the main `Scaffold` correctly handles insets and passes them down.

#### [MODIFY] [HomeScreen.kt](file:///C:/Users/Srikar%20Krishna/OneDrive/Documents/Default%20Project/C2CApp/composeApp/src/commonMain/kotlin/com/c2c/ui/screen/HomeScreen.kt)
- Remove `contentWindowInsets = WindowInsets(0, 0, 0, 0)` from `Scaffold`.
- Use the `padding` parameter from `Scaffold` to avoid overlaps.

#### [MODIFY] [ProfileScreen.kt](file:///C:/Users/Srikar%20Krishna/OneDrive/Documents/Default%20Project/C2CApp/composeApp/src/commonMain/kotlin/com/c2c/ui/screen/ProfileScreen.kt)
- Fix insets handling in `LazyColumn`.
- Ensure the `ProfileHeader` is correctly positioned relative to the status bar.

#### [MODIFY] [ChatScreens.kt](file:///C:/Users/Srikar%20Krishna/OneDrive/Documents/Default%20Project/C2CApp/composeApp/src/commonMain/kotlin/com/c2c/ui/screen/ChatScreens.kt)
- Ensure `ChatListScreen` and `ChatDetailScreen` handle navigation bars and IME (keyboard) insets correctly.

---

### [UI Fixes - Functionality]

#### [MODIFY] [HomeScreen.kt](file:///C:/Users/Srikar%20Krishna/OneDrive/Documents/Default%20Project/C2CApp/composeApp/src/commonMain/kotlin/com/c2c/ui/screen/HomeScreen.kt)
- Connect "Like" and "Save" buttons to the repository via ViewModel.

## Verification Plan

### Automated Tests
- I will verify the build by running `./gradlew :composeApp:compileDebugKotlin`.

### Manual Verification
- Deploy to emulator.
- Navigate to "Create Post", enter a caption, and click "Post Now". Verify snackbar and navigation back.
- Check all main tabs (Home, Chat, Garden, Reels) for overlaps with status/navigation bars.
- Open the keyboard in Chat and verify the input bar stays visible.
