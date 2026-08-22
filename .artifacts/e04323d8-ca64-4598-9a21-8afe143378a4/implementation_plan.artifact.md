# Bug Fixes and Feature Implementation Plan

Address UI bugs in Reels and Chat screens, implement the Pulse navigation/boost restriction, and create a functional Create Post screen.

## User Review Required

> [!IMPORTANT]
> - The **Bottom Navigation Bar** will be removed from the Reels screen as requested. This might affect how users navigate away from Reels if they don't use the back button.
> - **Chat User Interaction**: I will change the interaction in the Chat list so that clicking the avatar/name primarily opens the chat. I'll add a smaller "profile" icon or long-press if profile access is still needed from this screen.
> - **Pulse Navigation**: Tapping the right half of the Pulse screen will advance to the next pulse. Tapping the left half will go back.

## Proposed Changes

### [Component Name] UI/Navigation Fixes

#### [MODIFY] [Navigation.kt](file:///C:/Users/Srikar%20Krishna/OneDrive/Documents/Default%20Project/C2CApp/composeApp/src/commonMain/kotlin/com/c2c/ui/navigation/Navigation.kt)
- Remove `"reels"` from `routesWithBottomBar` to hide the bottom nav on the Reels screen.

#### [MODIFY] [ChatScreens.kt](file:///C:/Users/Srikar%20Krishna/OneDrive/Documents/Default%20Project/C2CApp/composeApp/src/commonMain/kotlin/com/c2c/ui/screen/ChatScreens.kt)
- **ChatListScreen**:
    - Fix `ChatUserItem` so both avatar and name open the chat detail.
    - Reposition the "New Chat" FAB and add bottom padding to the user grid to prevent overlap.
- **ChatDetailScreen**:
    - Update `ChatInputBar` to handle clicks on the `+` (Add), Camera, and GIF buttons.
    - Implement a simple "Media Attachment" bottom sheet or snackbar for these actions.

#### [MODIFY] [HomeScreen.kt](file:///C:/Users/Srikar%20Krishna/OneDrive/Documents/Default%20Project/C2CApp/composeApp/src/commonMain/kotlin/com/c2c/ui/screen/HomeScreen.kt)
- **PulseOverlay**:
    - Update to accept a list of pulses and current index.
    - Add state to restrict "Boost Bloom" to a single click per session/pulse.
    - Implement touch area detection to navigate between pulses (Tap right for next, Tap left for previous).

#### [MODIFY] [MiscScreens.kt](file:///C:/Users/Srikar%20Krishna/OneDrive/Documents/Default%20Project/C2CApp/composeApp/src/commonMain/kotlin/com/c2c/ui/screen/MiscScreens.kt)
- **CreatePostScreen**:
    - Implement a functional UI with:
        - Image/Video placeholder.
        - Caption input field.
        - Category selection (Travel, Tech, etc.).
        - Tags input.
        - "Post" button.

## Verification Plan

### Manual Verification
- **Reels**: Verify bottom navigation is hidden.
- **Chat List**: Verify clicking a user opens the chat. Check FAB positioning.
- **Chat Detail**: Click `+`, Camera, and GIF buttons to see mock actions.
- **Pulse**: Boost once and verify the button disables. Tap right/left sides to navigate pulses.
- **Create Post**: Open the screen and verify the UI components are present and interactable.
