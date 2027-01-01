# Sadhana Manager | First Google Play release

## Before you create the app

1. Sign into [Play Console](https://play.google.com/console) with the verified TechHelp Studio account. Complete any identity, contact, device and regional trader verification on the dashboard. Check that the package is available. Package names are permanent. This is a separate app from com.ssg9099.sadhanamanager and cannot update it or automatically inherit its data. Existing users can export JSON first and restore it in this app.
2. Publish privacy-policy.html on a public HTTPS site you control. Check the final URL in a signed-out browser. No login, region restrictions, public editing or PDF. Paste that URL into App content > Privacy policy. The same policy is in More > Privacy policy. Keep both updated. The project root also contains PRIVACY_POLICY.md. No public hosting or upload has been performed.
3. Back up the hidden project directory .upload-key securely outside the project. Store the password separately in a password manager. The PKCS12 file is sadhana-upload.p12, alias upload. The local password file is named password. Never publish these files. The PEM is the public upload certificate. Use Play App Signing with a Google-generated app signing key for this new app. Future bundles must use this upload key unless reset through Play.

## Create app and listing

| Field | Value or recommendation |
|---|---|
| App name | Sadhana Manager |
| Type and category | App, Lifestyle |
| Default language | English (United States), en-US |
| Pricing | Free suggested. Confirm before publication. A free listing cannot later switch to paid. |
| Public support | techhelp3396@gmail.com, TechHelp Studio. Confirm the mailbox is monitored. Website and phone optional for this listing. |
| Store tags | Choose only applicable available tags such as Religion and Journal |
| Description and release notes | Copy the separate sections in listing.md. Omit Markdown headings. |
| Icon | app-icon-512x512.png |
| Feature graphic | feature-graphic-1024x500.png |
| Phone screenshots | Upload screenshots/01 through 05 in order. No tablet images or promo video supplied. |
| Package | com.techhelpstudio.sadhanamanager |
| Version | 2.0.0 (3), Android 8.0+ (min 26), target 36 |
| Countries | Select supported markets. India is a suggested starting market given English, Hindi and Marathi support. |

## App content answers to review

- App access. All functionality is available without sign-in. Optional device authentication starts off. Reviewers can tap +1 on Today, open Stats, then use More for preferences and backup. No demo account.
- Ads and advertising ID. No ads, no advertising ID use, no purchases or subscriptions in this build.
- Content rating. Use the support email for IARC. Choose the utility or other non-game questionnaire. No built-in violence, sexual content, gambling, profanity, location sharing, public social feed or in-app chat. Private notes and external Android sharing are available. Answer the actual prompts and let IARC issue the rating.
- Target audience. Choose intended ages based on your actual marketing. If intended exclusively for adults, select 18 and over. Confirm before submitting. Reassess Families requirements if targeting children.
- News, government and financial features. None identified. Confirm publisher status and complete any additional dashboard declarations.
- Health apps. Complete the declaration. The app records bedtime and wake time and calculates average sleep. Review Sleep Management for this secondary tracking feature. No sensors, Health Connect, medical diagnosis or clinical treatment. Describe the journal honestly if asked. The listing includes a medical disclaimer.
- Permissions. Optional reminders use notifications. Optional lock uses device authentication. WorkManager includes wake lock, network state, boot and generic foreground service permissions. No foreground work type, broad file access, exact alarm, Internet or advertising ID permission was found in the release manifest. File access uses the Android picker.

## Data safety review

No account creation or developer server. No account deletion URL is needed for an accountless app. Local processing alone is outside collection. No developer analytics or advertising SDK was found. Do not assume every flow stays on device.

- Review optional folder sync as off-device collection when a cloud provider is selected. The app reads and writes snapshots automatically. The simple backup exception for files the app never accesses may not apply. The static scan suggests Files and docs. Also assess Device or other IDs (persistent random installation ID in filenames), Religious beliefs (devotional records), Health info (sleep times) and Other user-generated content (notes). For applicable types choose optional, app functionality, retained beyond ephemeral processing. Check any name included in shared reports separately.
- No sale or automatic sharing with advertisers. Explicit user-directed reports and exports may qualify for the user-initiated sharing exception. Assess recurring sync separately under the provider relationship and consent. If an exception does not apply, disclose sharing for applicable types. Do not claim all transfers are encrypted without verifying every provider. JSON files are readable. Users can disconnect, clear app data and separately delete exported or synced copies.
- Review the final form against actual behavior before submission. No independent security certification is claimed. Static analysis is advisory.

## Upload and rollout

1. Start Internal testing > Create release. Enable Play App Signing. Upload only SadhanaManager-2.0.0-3.aab, never the ZIP, APK, signing files or unsigned Gradle output. Use release name 2.0.0 (3) and the language-tagged release notes. Retain the R8 mapping in app/build/outputs/mapping/release/mapping.txt for crash analysis.
2. Test the Play-installed build. Check saves after restart, reminder permissions, lock, folder disconnect, report sharing, JSON restore, language switching and the privacy page. Inspect pre-launch reports and resolve Console blockers.
3. For personal accounts created after November 13, 2023, complete the required closed test with at least 12 opted-in testers continuously for 14 days and apply for production access. Internal testing alone does not count. Follow the account dashboard.
4. Promote the tested bundle to production, confirm availability, review declarations and submit for review when authorized. For a replacement build use a higher version code. Verify the public listing after approval.

## Official references

[Create app](https://support.google.com/googleplay/android-developer/answer/9859152) · [Graphics](https://support.google.com/googleplay/android-developer/answer/9866151) · [Target API](https://support.google.com/googleplay/android-developer/answer/11926878) · [Signing](https://developer.android.com/studio/publish/app-signing) · [Privacy](https://support.google.com/googleplay/android-developer/answer/10144311) · [Data safety](https://support.google.com/googleplay/android-developer/answer/10787469) · [Health](https://support.google.com/googleplay/android-developer/answer/14738291) · [Testing](https://support.google.com/googleplay/android-developer/answer/14151465)
