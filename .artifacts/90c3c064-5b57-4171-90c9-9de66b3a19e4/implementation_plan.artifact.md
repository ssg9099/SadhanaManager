# UI Redesign & Enhancement Plan: Colorful & Intuitive Sadhana Manager

This plan outlines the UI/UX enhancements to make the Sadhana Manager app more colorful, engaging, and intuitive while maintaining its core functionality.

## User Review Required

> [!IMPORTANT]
> - **Color Palette & Theme**: Introducing a vibrant, spiritual/sadhana-inspired color palette (warm saffron/orange primary accents, deep indigo/purple secondary tones, and soft pastel surface containers) instead of standard default purple.
> - **Card Design & Elevation**: Upgrading plain cards with colorful gradient or tinted background containers, icons with distinct section colors, and better visual hierarchy.
> - **Intuitive Interactions**: Adding quick stat chips, progress indicators for chanting rounds, better spacing, and polished empty states.

## Proposed Changes

### Theme & Styling
#### [MODIFY] [Color.kt](file:///C:/Users/Admin/AndroidStudioProjects/SadhanaManager2/app/src/main/java/com/ssg9099/sadhanamanager/ui/theme/Color.kt)
- Define vibrant color constants (Saffron/Orange, Spiritual Blue/Indigo, Warm Gold, Soft Sage Green, Coral Pink).

#### [MODIFY] [Theme.kt](file:///C:/Users/Admin/AndroidStudioProjects/SadhanaManager2/app/src/main/java/com/ssg9099/sadhanamanager/ui/theme/Theme.kt)
- Update `LightColorScheme` and `DarkColorScheme` to use the new vibrant and cohesive color palette while retaining dynamic color support options.

### UI Screens & Components
#### [MODIFY] [HomeScreen.kt](file:///C:/Users/Admin/AndroidStudioProjects/SadhanaManager2/app/src/main/java/com/ssg9099/sadhanamanager/ui/screens/HomeScreen.kt)
- **Header & TopAppBar**: Add a colored or tinted TopAppBar with clear visual branding.
- **Section Cards**: Use custom tinted background colors for cards (e.g., Chanting card with saffron/gold accent, Times card with blue tint, Reading/Hearing with green/teal tints).
- **Chanting Rounds Progress**: Add a visual counter/progress bar towards spiritual goals (e.g., 16 rounds target).
- **Icons & Typography**: Enhance readability with clear section headers and relevant Material icons (`WbSunny`, `Nightlight`, `MenuBook`, `Headphones`, `SelfImprovement`).

#### [MODIFY] [SettingsScreen.kt](file:///C:/Users/Admin/AndroidStudioProjects/SadhanaManager2/app/src/main/java/com/ssg9099/sadhanamanager/ui/screens/SettingsScreen.kt)
- Improve layout grouping with styled containers and clear helper text.

## Verification Plan

### Automated Tests
- Build project using `gradle_build("app:assembleDebug")` to ensure zero compilation errors.

### Manual Verification
- Deploy to device/emulator and verify visual appearance, vibrant color scheme, card styling, and smooth interactions.
