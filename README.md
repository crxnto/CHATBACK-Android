# CHATBACK

**Connect Beyond**

CHATBACK is an independent Android-first messaging app project with an original dark-and-emerald visual identity.

## Current tester preview

The Android tester preview currently includes:
- Welcome, create-account and login screens
- Local test-account registration and login (email or username)
- Password confirmation and basic input validation
- Demo mode for testers who want to explore without registering
- Inbox with sample conversations
- Chat screens with locally saved test messages
- Session persistence between app launches
- Dark charcoal and emerald visual identity

## Important: prototype limitations

This is an **interactive local prototype**, not a live messaging service yet.

- Accounts are stored only on the device where they are created.
- Messages are stored only on that device and do not sync to another tester.
- Sample conversations are demo UI, not real users.
- Do not use a real password or sensitive personal information.
- No production authentication, cloud database, push notifications, calls, or cross-device delivery is enabled.

To test real conversations between separate phones, CHATBACK needs its own backend and secure authentication. That backend has not been created.

## Install the tester build

1. Open the latest tester release from the repository's Releases page.
2. Download CHATBACK-debug.apk.
3. Open the downloaded APK on Android and allow installation from that source if Android asks.
4. Launch CHATBACK and choose Explore demo mode, or create a local test account.
5. Share the same APK release with your testers.

Each tester can test the screens and local chat flow on their own phone. Their accounts and messages will remain separate.

## Build environment

- Android Gradle Plugin: 8.7.3
- Kotlin Android plugin: 2.0.21
- Compile SDK: 35
- Minimum SDK: 24
- JDK: 17
- Gradle: 8.9

GitHub Actions builds the debug APK and publishes it as a tester prerelease for pushes to main.

## Planned milestones

1. Collect feedback on onboarding and local prototype
2. Set up a dedicated CHATBACK backend and secure authentication
3. Enable real one-to-one messaging and cross-device sync
4. Build groups, communities and channels
5. Add notifications and media sharing
6. Evaluate iOS after Android is stable

CHATBACK uses its own repository and will use its own backend. It is separate from CEMEL AI and other projects.
