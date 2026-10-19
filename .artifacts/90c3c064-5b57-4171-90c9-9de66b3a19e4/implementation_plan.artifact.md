# Implementation Plan: Explicit Save, Excel Chanting Completion Time Fix, and History View/Edit Separation

This plan addresses three major requirements:
1. **Remove Autosave & Require Explicit Save**: Eliminate background debounced saves on field changes. Persist data exclusively on explicit Save button click. Add unsaved changes warning when switching dates or navigating away.
2. **Verify Excel Export**: Ensure `Sleep Time` and `Chanting Completed Time` are accurately exported in CSV/Excel.
3. **Separate View and Edit Actions in Sadhana History**: Clicking a historical record opens a read-only View screen, with an explicit button to enter Edit mode.

## User Review Required

> [!IMPORTANT]
> - **Autosave Removal**: Field edits will now only modify in-memory UI state until the user explicitly clicks the **Save** button.
> - **History View vs Edit**: Historical records open in read-only View mode first, preventing accidental modifications.

## Proposed Changes

### 1. Sadhana ViewModel & State
#### [MODIFY] [SadhanaViewModel.kt](file:///C:/Users/Admin/AndroidStudioProjects/SadhanaManager2/app/src/main/java/com/ssg9099/sadhanamanager/viewmodel/SadhanaViewModel.kt)
- Remove `scheduleSave()` calls from all field change methods (`onWakeUpTimeChange`, `onSleepTimeChange`, `onReadingTopicChange`, etc.).
- Add a `isDirty` / unsaved changes tracking state.
- Keep explicit `saveCurrentRecord(...)` as the sole persistence mechanism.

### 2. History Screen & Navigation
#### [MODIFY] [HistoryScreen.kt](file:///C:/Users/Admin/AndroidStudioProjects/SadhanaManager2/app/src/main/java/com/ssg9099/sadhanamanager/ui/screens/HistoryScreen.kt)
- Update history item actions to show both **View** and **Edit** buttons.
- **View Mode**: Pass read-only mode to a detail/view screen where fields cannot be edited and Save is hidden.
- **Edit Mode**: Navigate to normal editing mode for that date.

### 3. Excel Export Verification
#### [MODIFY] [ExportImportUtils.kt](file:///C:/Users/Admin/AndroidStudioProjects/SadhanaManager2/app/src/main/java/com/ssg9099/sadhanamanager/utils/ExportImportUtils.kt)
- Confirm correct mapping of `sleepTime` and `chantingCompletedTime` in CSV headers and rows.

## Verification Plan

### Automated Tests
- Build project using `gradle_build("app:assembleDebug")`.

### Manual Verification
- Test that typing in fields does not persist to database until Save is clicked.
- Test unsaved changes dialog when switching dates.
- Test History View mode (read-only) and Edit mode separation.
- Verify Excel export contains `Sleep Time` and `Chanting Completed Time`.
