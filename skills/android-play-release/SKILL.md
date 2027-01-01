---
name: android-play-release
description: Prepare an existing Android phone app for first publication or an update on Google Play. Use for a Play Console release kit, signed AAB, store listing, screenshots, icon, feature graphic, privacy page or pre-submission checklist. Use the requested subset for narrower tasks.
---

# Android Play release

## Establish release identity

- Inspect project instructions, pending edits, Gradle app modules, flavors, release signing, resources, manifests and tests. Preserve user work. Use Android Studio tools when provided.
- Confirm first release versus update. Resolve final application ID from the variant, including suffixes. For an update preserve the registered ID, use the registered upload key and exceed every previously used version code. A new ID creates a separate install. Explain migration effects. Avoid unrelated Kotlin package moves.
- Check current official Play target API, native page size, testing and listing requirements. Check the installed SDK, Gradle and plugin compatibility. Test affected UI and behavior when changing target SDK.
- Use verified public publisher details. For TechHelp Studio apps the reference contact is techhelp3396@gmail.com. Confirm applicability before reuse. Never copy keys, private records, app features or policy claims from a sibling app.

## Prepare and test

1. Create coherent original adaptive, round and themed icons and a matching Play icon. Check mask safe zones. Use play-store-assets/ for app-icon-512x512.png (RGBA), feature-graphic-1024x500.png (RGB), and screenshots/ with numbered RGB phone PNGs. Capture four to eight distinct real app screens at 1080 x 1920 or larger, using fictional data on an isolated emulator. Review each image for clipping, private information and misleading states. Keep samples out of production. Cover additional form factors if distributed.
2. Inspect release dependencies, merged permissions, SDKs, accounts, backups, synchronization, retention, deletion and external transfers. Use the Play Policy Insights skill if available. Compare findings with actual code. Distinguish on-device use, user-initiated sharing and recurring cloud transfers. Explain data categories, purposes, optionality and encryption limits. Never invent a compliance guarantee.
3. Write a public-ready privacy-policy.html and an in-app policy or link. Check the contact, effective date, identity and all data flows. Give the exact hosting step if unpublished. Verify published URLs without login. Write listing.md with a level-one app title followed by level-two Short description, Full description and Release notes sections. Use accurate benefits and language-tagged notes. Include PLAY_CONSOLE.md with field recommendations, app access, audience, ads, rating, category, special declarations, pricing, countries, testing, signing and rollout. Flag decisions only the publisher can make. Cite current official help.
4. Use the repository wrapper to run unit tests, release lint, assembleRelease and bundleRelease for the intended variant. Smoke-test an equivalent signed release on a disposable emulator. Check the final AAB with android analyze, confirm package, API levels, version, non-debug build, permissions, native 16 KB support and mapping. Retain mapping privately.
5. Use the existing signing workflow. For a new key only when authorized, set restrictive permissions, ignore the private directory in Git before generating anything and use a unique long-lived upload key. Use password files or a secure credential store, never chat, logs or command-line password values. Never overwrite or disclose a key. For unsigned AABs use jarsigner with a separate signed output. Compare the verified signer fingerprint with the intended upload certificate. Explain secure backup and Play App Signing.
6. Run python3 <skill-directory>/scripts/check_kit.py play-store-assets against this layout. Review results and any additional target-specific requirements. Package only reviewed public assets, listing, privacy page, checklist and signed AAB. Never archive a whole project or key folder. Give links, verification evidence and unresolved decisions. Obtain explicit authorization before publishing, uploading, pushing changes or contacting testers.
