# Implementation Plan - Sadhana Manager App

Build a production-quality Android application for managing daily spiritual practice (Sadhana) using modern Android architecture.

## Proposed Changes

### Build Configuration

#### [MODIFY] [libs.versions.toml](file:///C:/Users/Admin/AndroidStudioProjects/SadhanaManager2/gradle/libs.versions.toml)
- Add Room dependencies (runtime, ktx, compiler).
- Add KSP plugin.
- Add Lifecycle ViewModel Compose.
- Add Material Icons Extended.

#### [MODIFY] [build.gradle.kts (Root)](file:///C:/Users/Admin/AndroidStudioProjects/SadhanaManager2/build.gradle.kts)
- Register KSP plugin.

#### [MODIFY] [app/build.gradle.kts](file:///C:/Users/Admin/AndroidStudioProjects/SadhanaManager2/app/build.gradle.kts)
- Apply KSP plugin.
- Add Room and ViewModel dependencies.

---

### Data & Database Layer

#### [NEW] [SadhanaRecord.kt](file:///C:/Users/Admin/AndroidStudioProjects/SadhanaManager2/app/src/main/java/com/ssg9099/sadhanamanager/data/SadhanaRecord.kt)
- Room Entity representing a daily record.
- Primary key: `date` (stored as String "yyyy-MM-dd").

#### [NEW] [SadhanaDao.kt](file:///C:/Users/Admin/AndroidStudioProjects/SadhanaManager2/app/src/main/java/com/ssg9099/sadhanamanager/database/SadhanaDao.kt)
- DAO for CRUD operations on `SadhanaRecord`.

#### [NEW] [SadhanaDatabase.kt](file:///C:/Users/Admin/AndroidStudioProjects/SadhanaManager2/app/src/main/java/com/ssg9099/sadhanamanager/database/SadhanaDatabase.kt)
- Room Database setup.

---

### Repository Layer

#### [NEW] [SadhanaRepository.kt](file:///C:/Users/Admin/AndroidStudioProjects/SadhanaManager2/app/src/main/java/com/ssg9099/sadhanamanager/repository/SadhanaRepository.kt)
- Repository to abstract data source.

---

### ViewModel & UI State

#### [NEW] [SadhanaViewModel.kt](file:///C:/Users/Admin/AndroidStudioProjects/SadhanaManager2/app/src/main/java/com/ssg9099/sadhanamanager/viewmodel/SadhanaViewModel.kt)
- Manage `SadhanaUiState`.
- Implement auto-save logic using `StateFlow` and `viewModelScope`.
- Input validation logic.

#### [NEW] [SadhanaUiState.kt](file:///C:/Users/Admin/AndroidStudioProjects/SadhanaManager2/app/src/main/java/com/ssg9099/sadhanamanager/viewmodel/SadhanaUiState.kt)
- Data class representing the UI state.

---

### UI Layer

#### [NEW] [HomeScreen.kt](file:///C:/Users/Admin/AndroidStudioProjects/SadhanaManager2/app/src/main/java/com/ssg9099/sadhanamanager/ui/screens/HomeScreen.kt)
- Main screen with DatePicker, TimePickers, NumberPicker (for rounds), and TextFields.
- Share to WhatsApp button.

#### [NEW] [TimePickerDialog.kt](file:///C:/Users/Admin/AndroidStudioProjects/SadhanaManager2/app/src/main/java/com/ssg9099/sadhanamanager/ui/components/TimePickerDialog.kt)
- Reusable Time Picker component.

#### [MODIFY] [MainActivity.kt](file:///C:/Users/Admin/AndroidStudioProjects/SadhanaManager2/app/src/main/java/com/ssg9099/sadhanamanager/MainActivity.kt)
- Set up `SadhanaHomeScreen` as the entry point.
- Manual dependency injection of Database/Repository for simplicity (as Hilt wasn't requested).

---

### Utils

#### [NEW] [DateUtils.kt](file:///C:/Users/Admin/AndroidStudioProjects/SadhanaManager2/app/src/main/java/com/ssg9099/sadhanamanager/utils/DateUtils.kt)
- Formatting helpers for Date and Time.

#### [NEW] [ShareUtils.kt](file:///C:/Users/Admin/AndroidStudioProjects/SadhanaManager2/app/src/main/java/com/ssg9099/sadhanamanager/utils/ShareUtils.kt)
- Helper to trigger the WhatsApp share Intent.

## Verification Plan

### Automated Tests
- Build the app using `:app:assembleDebug`.
- (Optional) Unit tests for ViewModel logic if time permits.

### Manual Verification
- Launch the app on an emulator/device.
- Enter data for today and verify it persists after app restart.
- Change the date and verify it loads/creates a record for that date.
- Tap "Share to WhatsApp" and verify the intent is triggered with correct formatting.
