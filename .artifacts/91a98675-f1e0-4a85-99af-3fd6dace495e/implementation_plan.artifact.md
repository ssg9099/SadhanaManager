# Implementation Plan - Fix SDK Version Mismatch

The project is failing to build because `androidx.core:core:1.19.0` requires `compileSdk` 37 or later, but the project is currently configured with `compileSdk` 36.1.

## Proposed Changes

### Build Configuration

#### [MODIFY] [app/build.gradle.kts](file:///C:/Users/Admin/AndroidStudioProjects/SadhanaManager2/app/build.gradle.kts)
- Update `compileSdk` to 37.
- Update `targetSdk` to 37.

## Verification Plan

### Automated Tests
- Run `:app:assembleDebug` to verify that the AAR metadata check passes and the project builds successfully.
