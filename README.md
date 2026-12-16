# Abotalal Social (Android)

Native Kotlin & Jetpack Compose social community application rewritten from the imported PHP/Smarty Sngine web project.

## Core Features Ported

- **Authentication & Onboarding**: Sign In, Sign Up, and Quick Demo Sign-In (`tariq@abotalal.social`) backed by Room and DataStore session persistence.
- **News Feed & Filters**: Recent, Popular, Discover, Saved, Watch, and Memories tabs with live search across posts, hashtags, people, and locations.
- **Rich Post Publisher**: Text posts with `#hashtag` and `@mention` highlighting, Android Photo Picker attachments, 5 colored pattern backgrounds, feeling/activity tags, locations, privacy controls (`Public`, `Friends`, `Only Me`), and interactive multi-option Polls.
- **7-Reaction System & Comments**: Bundled reaction icons (`Like`, `Love`, `Haha`, `Yay`, `Wow`, `Sad`, `Angry`), post saving, repost sharing, and interactive comments bottom sheet.
- **Stories & Community Merits**: 24-hour story strip with full-screen Story Viewer and Story Composer, plus Merit badges (`Collaboration`, `Integrity`, `Quality`, `Respect`) awarded to community members.
- **Explore Hub**: People discovery with Friend Requests (Confirm/Decline/Add/Follow), Groups & Pages, Events with RSVP, and Marketplace with product listings, cart, and order checkout.
- **Messenger**: Conversation list with unread counts, new chat picker, real-time local messaging, photo sharing, message reactions, and deletion.
- **Notifications & Profile**: Real-time alerts with mark-read actions, user profiles with cover/avatar editing, stats, received merits, Day/Night mode toggle, and Sign Out.

## Stubbed / Local-Only Scope

- Backend PHP/MySQL APIs, remote push notifications (OneSignal), and real-money payment gateways are replaced with local Room persistence and simulated auto-replies in Messenger; real-time remote sync and payment processing remain TODOs for a live backend integration.
