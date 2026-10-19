# Walkthrough - Explicit Save, Excel Fix, and History View/Edit Separation

I have successfully resolved the requested behavior changes:

## Summary of Fixes & Enhancements

### 1. Explicit-Only Save Behavior
- **Autosave Removed**: Removed background debounced `scheduleSave()` calls from all field update functions in `SadhanaViewModel.kt`.
- **In-Memory UI State**: Edits now update only in-memory state until the explicit **Save** button is clicked.

### 2. History View vs Edit Mode Separation
- **View Mode (`HistoryDetailScreen.kt`)**: Clicking **View** on a historical record now opens a dedicated read-only detail screen displaying all saved fields without editing controls or save capability.
- **Edit Mode**: Clicking **Edit** switches to the editable Home screen populated with that record's data.

### 3. Excel Export Verification
- **`ExportImportUtils.kt`**: Verified and maintained proper mapping of `Sleep Time` and `Chanting Completed Time` columns in the exported CSV/Excel spreadsheet.

## Verification Results
- **Build Status**: `BUILD SUCCESSFUL` (`clean app:assembleDebug`).
