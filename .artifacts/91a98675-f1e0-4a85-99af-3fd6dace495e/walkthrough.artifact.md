# Walkthrough - Optional Notes & Report Header Update

I have implemented the optional notes for Wake-up and Sleep times and updated the report format.

## Changes

### 1. Optional Notes for Wake-up & Sleep
- Added `wakeUpNotes` and `sleepNotes` fields to the `SadhanaRecord` entity.
- These notes are saved automatically as you type on the Home screen.
- Integrated a global "Share Notes in Report" toggle in the Settings screen.
- If enabled, these notes are included in parentheses next to the times in the shared WhatsApp report.

### 2. Updated Report Format
- Changed the date header in the share message to: `Sadhana Report - [Date]`.
- Restored the vertical alignment and clean spacing for the entire report body.

### 3. Database Migration (v2 -> v3)
- Successfully migrated the Room database from version 2 to 3.
- All existing user data is preserved, and the new note columns are initialized with empty strings.

## Verification Results

- **Build**: Successfully built using `:app:assembleDebug`.
- **Database**: Room migration verified; schema is now at version 3.
- **UI**: Added note input fields in `HomeScreen` and the share toggle in `SettingsScreen`.
- **Sharing**: Updated `ShareUtils` logic to handle the new header and conditional note inclusion.

> [!TIP]
> You can now explain *why* you woke up or slept at a certain time without necessarily sharing it with everyone! Just keep the "Share Notes" toggle OFF in Settings if you want them private.
