# Implementation Plan: Save Button, Excel Enhancements, and Configurable Reminder Time

This plan covers all current enhancements:
1. **Explicit Save Button & Chanting Completed Time** in daily records.
2. **Sleep Time & Chanting Completed Time** in traditional Monthly Sadhana Chart Excel export.
3. **Configurable Reminder Time** with a time picker in settings and time-based WorkManager scheduling.

## User Review Required

> [!IMPORTANT]
> - **Database Migration (Version 4 $\rightarrow$ 5)**: Adding `chantingCompletedTime: String = ""` to `SadhanaRecord`.
> - **Reminder Time Settings**: Persisting `reminder_hour` and `reminder_minute` in `SettingsDataStore` and calculating initial delay for WorkManager so notifications trigger at the user's chosen time.

## Proposed Changes

### 1. Database & Models
#### [MODIFY] [SadhanaRecord.kt](file:///C:/Users/Admin/AndroidStudioProjects/SadhanaManager2/app/src/main/java/com/ssg9099/sadhanamanager/data/SadhanaRecord.kt)
- Add `chantingCompletedTime: String = ""` to `SadhanaRecord`.

#### [MODIFY] [SadhanaDatabase.kt](file:///C:/Users/Admin/AndroidStudioProjects/SadhanaManager2/app/src/main/java/com/ssg9099/sadhanamanager/database/SadhanaDatabase.kt)
- Add `MIGRATION_4_5` for `chantingCompletedTime` column and bump version to 5.

### 2. Settings & Reminders
#### [MODIFY] [SettingsDataStore.kt](file:///C:/Users/Admin/AndroidStudioProjects/SadhanaManager2/app/src/main/java/com/ssg9099/sadhanamanager/data/SettingsDataStore.kt)
- Add preference keys for `reminder_hour` (default 6) and `reminder_minute` (default 0).
- Update `scheduleReminder` to compute the initial delay from current time to the target hour/minute for daily recurring WorkManager execution.

#### [MODIFY] [SettingsScreen.kt](file:///C:/Users/Admin/AndroidStudioProjects/SadhanaManager2/app/src/main/java/com/ssg9099/sadhanamanager/ui/screens/SettingsScreen.kt)
- Add a **Reminder Time** setting row showing the configured time and opening the `TimePickerDialog` when clicked.

### 3. UI & ViewModel
#### [MODIFY] [SadhanaUiState.kt & SadhanaViewModel.kt](file:///C:/Users/Admin/AndroidStudioProjects/SadhanaManager2/app/src/main/java/com/ssg9099/sadhanamanager/viewmodel/SadhanaViewModel.kt)
- Add explicit `saveCurrentRecord()` action.
- Add `reminderHour`, `reminderMinute` state and `onReminderTimeChange(hour, minute)` action.
- Automatically track 16-round completion time when cumulative japa rounds reach $\ge 16$.

#### [MODIFY] [HomeScreen.kt](file:///C:/Users/Admin/AndroidStudioProjects/SadhanaManager2/app/src/main/java/com/ssg9099/sadhanamanager/ui/screens/HomeScreen.kt)
- Add explicit **Save** button in TopAppBar.
- Add input field for **Chanting Completed Time**.

### 4. Excel Export
#### [MODIFY] [ExportImportUtils.kt](file:///C:/Users/Admin/AndroidStudioProjects/SadhanaManager2/app/src/main/java/com/ssg9099/sadhanamanager/utils/ExportImportUtils.kt)
- Add `Sleep Time` and `Chanting Completed Time` columns to Sadhana Chart CSV export.

## Verification Plan

### Automated Tests
- Build project using `gradle_build("app:assembleDebug")`.

### Manual Verification
- Test saving records explicitly.
- Verify reminder time setting with time picker and persistence.
- Verify exported CSV contains Sleep Time and Chanting Completed Time columns.
