# Implementation Plan - Optional Notes & Report Header Update

Add optional notes for Wake-up and Sleep times, a toggle to share these notes, and update the report header format.

## User Review Required

> [!NOTE]
> I will implement "Share Notes" as a global setting in the Settings screen (persisted via DataStore). This allows you to choose once whether you want your personal notes to be included in the WhatsApp report or kept private.

## Proposed Changes

### Data Layer (Room & DataStore)

#### [MODIFY] [SadhanaRecord.kt](file:///C:/Users/Admin/AndroidStudioProjects/SadhanaManager2/app/src/main/java/com/ssg9099/sadhanamanager/data/SadhanaRecord.kt)
- Add `wakeUpNotes` (String) and `sleepNotes` (String) fields.

#### [MODIFY] [SadhanaDatabase.kt](file:///C:/Users/Admin/AndroidStudioProjects/SadhanaManager2/app/src/main/java/com/ssg9099/sadhanamanager/database/SadhanaDatabase.kt)
- Increment version to 3.
- Implement `MIGRATION_2_3` to add `wakeUpNotes` and `sleepNotes` columns to `sadhana_records`.

#### [MODIFY] [SettingsDataStore.kt](file:///C:/Users/Admin/AndroidStudioProjects/SadhanaManager2/app/src/main/java/com/ssg9099/sadhanamanager/data/SettingsDataStore.kt)
- Add `SHARE_NOTES` (Boolean) key to store the global preference.

### ViewModel & UI State

#### [MODIFY] [SadhanaUiState.kt](file:///C:/Users/Admin/AndroidStudioProjects/SadhanaManager2/app/src/main/java/com/ssg9099/sadhanamanager/viewmodel/SadhanaUiState.kt)
- Add `wakeUpNotes`, `sleepNotes`, and `shareNotes` (Boolean).

#### [MODIFY] [SadhanaViewModel.kt](file:///C:/Users/Admin/AndroidStudioProjects/SadhanaManager2/app/src/main/java/com/ssg9099/sadhanamanager/viewmodel/SadhanaViewModel.kt)
- Update `setDate` to load the new note fields.
- Add `onWakeUpNotesChange` and `onSleepNotesChange` methods.
- Add `onShareNotesToggle` to update the global setting.

### UI Layer

#### [MODIFY] [HomeScreen.kt](file:///C:/Users/Admin/AndroidStudioProjects/SadhanaManager2/app/src/main/java/com/ssg9099/sadhanamanager/ui/screens/HomeScreen.kt)
- Add an optional `OutlinedTextField` for notes under both Wake-up and Sleep time fields.
- These fields will only show if the user wants to add something (or always visible as small inputs).

#### [MODIFY] [SettingsScreen.kt](file:///C:/Users/Admin/AndroidStudioProjects/SadhanaManager2/app/src/main/java/com/ssg9099/sadhanamanager/ui/screens/SettingsScreen.kt)
- Add a "Share Notes in Report" Switch/Toggle.

### Utils

#### [MODIFY] [ShareUtils.kt](file:///C:/Users/Admin/AndroidStudioProjects/SadhanaManager2/app/src/main/java/com/ssg9099/sadhanamanager/utils/ShareUtils.kt)
- Change "Date : [Date]" to "Sadhana Report - [Date]".
- Conditionally include `wakeUpNotes` and `sleepNotes` in the report body if `shareNotes` is true and notes are not empty.

## Verification Plan

### Automated Tests
- Build success verification.

### Manual Verification
- **Migration**: Verify app opens and existing data is intact.
- **Notes**: Enter notes for Wake-up/Sleep, restart app, verify they persist.
- **Sharing**:
    - Share with "Share Notes" OFF: Verify report has "Sadhana Report - [Date]" but no notes.
    - Share with "Share Notes" ON: Verify report includes the notes next to or under the times.
