# Patches

[← Back to README](README.md)

> **[v1.8.0-dev.16](https://github.com/XBadFellaX/BadFella-Patches/releases/tag/v1.8.0-dev.16)**&nbsp;&nbsp;&middot;&nbsp;&nbsp;`dev`&nbsp;&nbsp;&middot;&nbsp;&nbsp;**64 patches** across **14 apps**

## BoldVoice (`com.wellocution.androidapp`)

**Play Store:** [`com.wellocution.androidapp`](https://play.google.com/store/apps/details?id=com.wellocution.androidapp)

**Supported versions:**

| 5.1.3 |
| :---: |
| Version 5.1.3, build 470 (ARM64 split). |

| Patch | Description | Options |
|---|---|---|
| **BoldVoice subscription features** | Enables client-side subscriber features and lessons in BoldVoice 5.1.3. Restores devirtualized startup lifecycle methods, hoisted strings, and notification callbacks; neutralizes PairIP VM and licensing checks; restores pristine ARM64 native libraries; disables Expo OTA bundle replacement. Server-controlled features retain their existing requirements. |  |
| **Disable upgrade nudges** | Disables the BoldVoice in-app force-update screen in 5.1.3 so the current installed version keeps working. |  |

## Browser (Android TV) (`com.internet.tvbrowser`)

**Play Store:** [`com.internet.tvbrowser`](https://play.google.com/store/apps/details?id=com.internet.tvbrowser)

**Supported versions:** Any

| Patch | Description | Options |
|---|---|---|
| **Browser TV disable tracking** | Disables first-party usage sessions, event uploads, Firebase Analytics collection and Crashlytics reporting. Disables measurement, session and transport background components. Retains Firebase configuration and core browser services. |  |
| **Browser TV local premium** | Enables the shared local premium state, including on startup and after billing refresh. Reviewed on 2.18.3 build 523; changed methods require review. Does not grant remote subscriptions or VPN service entitlements. |  |
| **Browser TV remove ads** | Disables custom-ad requests, home-banner loading and Whale video-ad eligibility. Reviewed on 2.18.3 build 523. Website ads are controlled by the browser's own ad blocker. |  |

## ChatGPT (`com.openai.chatgpt`)

**Play Store:** [`com.openai.chatgpt`](https://play.google.com/store/apps/details?id=com.openai.chatgpt)

**Supported versions:**

| 1.2026.307 |
| :---: |
| Version 1.2026.307, build 2630718. |

| Patch | Description | Options |
|---|---|---|
| **Install next to ChatGPT** | Installs this build as a second ChatGPT beside your normal one, with its own data and sign-in. Pick its package name and app name in the patch's options. Sign-in uses the original OAuth callback; if Android asks which app to open, choose the copy. | • Package name<br>• App name |

## Emby (`com.mb.android`)

**Play Store:** [`com.mb.android`](https://play.google.com/store/apps/details?id=com.mb.android)

**Supported versions:** Any

| Patch | Description | Options |
|---|---|---|
| **Emby client unlock** | Enables local in-app feature gates using Kirlif's observed approach. Does not grant server Premiere entitlements. |  |
| **Emby remove Firebase and DataTransport** | Removes Firebase/DataTransport SDK classes and manifest components. Disables Firebase push messaging; keeps Cast and billing libraries. |  |

## LinkedIn (`com.linkedin.android`)

**Play Store:** [`com.linkedin.android`](https://play.google.com/store/apps/details?id=com.linkedin.android)

**Supported versions:**

| 4.1.1267 | 4.1.1271 | 4.1.1272 | 4.1.1275 | 4.1.1276 | 4.1.1278 |
| :---: | :---: | :---: | :---: | :---: | :---: |
|  | Version 4.1.1271, build 217900. | Version 4.1.1272, build 218000. | Version 4.1.1275 beta, build 218300. | Version 4.1.1276 beta, build 218400. | Version 4.1.1278, build 218600. |

| Patch | Description | Options |
|---|---|---|
| **Always show navigation bar** | Adds an option in BadFella Patches to keep the navigation bar on screen while you scroll. |  |
| **Anonymous profile viewing** | Adds an option (on by default, experimental) to visit profiles without being listed in "Who viewed your profile": the analytics events of profile pages are not sent. |  |
| **Block tracking** | Adds an option (on by default) to stop sending most LinkedIn analytics events. |  |
| **Copy post text** | Long pressing a post's text copies all of it, including the part behind "...more". |  |
| **Copy text** | Long press a post, comment or any other text to select and copy it in place, like on Reddit. |  |
| **Customize navigation bar** | Takes the bottom navigation buttons you pick off the bar, such as My Network, Post, Notifications, Jobs, Video or News. Each page still opens from the Menu and from links. Restart LinkedIn after changing the selection. | • Hide My Network<br>• Hide Post<br>• Hide Notifications<br>• Hide Jobs<br>• Hide Video<br>• Hide News |
| **Dark app icon** | Black launcher icon with the white "in", instead of LinkedIn's blue. Chosen when patching: a launcher icon cannot switch with dark mode on its own. |  |
| **Disable double-tap like** | Stops double tapping a post or photo from liking it. |  |
| **Disable screenshot share sheet** | Stops LinkedIn from opening its share sheet when you take a screenshot of a post. |  |
| **Download media** | Adds a download button to the full screen photo, video and document viewer. Documents (PDFs and carousels) are saved as one PDF. |  |
| **Expand posts** | Adds an option (off by default, turned on in BadFella Patches) to show posts expanded by default. Tapping the text collapses them. |  |
| **Feed filters** | Adds optional filters (off by default, turned on in BadFella Patches): focus mode, celebrations, job cards, reposts, posts from others' activity, "Recommended for you", video posts, games, the "New posts" pill and "See translation". |  |
| **Glass navigation bar** | Draws the navigation bar as a floating, translucent capsule with a spring selection pill and no press ripple. |  |
| **GmsCore support** | Routes Google sign-in and push notifications through microG RE instead of Google Play services. Needs microG RE installed and allowed to run in the background. Google sign-in also needs a Google account. Leave disabled to keep Google Play services. |  |
| **Hide ads** | Removes promoted, boosted and sponsored posts from the feed. |  |
| **Hide bottom tabs** | Adds switches to take My Network and Jobs out of the bottom bar. |  |
| **Hide Premium upsells** | Removes Premium and AI upsell cards and banners, including on profiles and the Me panel. |  |
| **Hide promoted jobs** | Removes promoted job listings from the Jobs tab and job search. |  |
| **Hide suggested posts** | Removes "Suggested" posts from outside your network from the feed. |  |
| **Hide top bar buttons** | Lets you hide Post and Messaging in the Home top bar. |  |
| **Icon-only post actions** | Adds a switch in BadFella Patches to show the Like, Comment, Repost and Send buttons under posts without their labels. |  |
| **Install next to LinkedIn** | Installs this build as a second LinkedIn beside your normal one, with its own data and sign-in. Pick its package name and app name in the patch's options. Works as soon as you patch it in. | • Package name<br>• App name |
| **Keep feed on reopen** | Keeps your place in the feed when you come back to LinkedIn, instead of reloading it. Off by default. Pull down or tap the "New posts" button to load new posts. |  |
| **Material icons in the bottom bar** | Replaces LinkedIn's Home, My Network, Notifications, Jobs and Video tab icons with Material icons (filled when selected, outlined otherwise). Chosen when patching. | • Material icons |
| **Material You** | Uses wallpaper colors (Android 12+) or a preset/custom accent color (Android 10+) instead of LinkedIn blue and the green of selected filters, and Material 3 surface colors for backgrounds, cards, bars and borders. Some screens drawn by LinkedIn's servers may keep their own colors. |  |
| **Messaging** | Hides sponsored messages, and adds an optional ghost mode that does not send typing indicators or read status. |  |
| **More tab** | Lets you hide items of the More tab (Puzzle games, Groups, Events, Newsletters), or list them at the bottom of the profile menu. |  |
| **Navigation bar** | Reorders tabs with Home first and lets you hide tabs, labels and badges. |  |
| **Open links directly** | Opens external links without LinkedIn's safety/go warning page. |  |
| **Pitch black** | Replaces the gray backgrounds of dark mode with black, and cards with a slightly lighter black, across the entire app. Takes effect when the system is in dark mode. Works with or without Material You. |  |
| **Post menu items** | Adds Copy text, Download photos and videos, and Save document as PDF to the ⋯ menu of posts, each with its own icon. |  |
| **Remove gaps and dividers** | Removes the gray gaps between posts and the dividers between list items, so the feed and lists are one flat surface. |  |
| **Sanitize share links** | Removes tracking parameters from LinkedIn links when they are copied or shared. |  |
| **Swipe between feeds** | Swipe left and right on the home feed to switch between For you and Network, like on X. |  |
| **Swipe between tabs** | Swipe sideways to go to the next or previous tab of the navigation bar. |  |
| **Tap to hide in viewers** | Tap a video or document in full screen to hide the caption and buttons, like photos. |  |
| **Video tab** | Shows playback time and can advance to the next video when playback ends. |  |

## Pep Talk (`com.peptalk.app`)

**Play Store:** [`com.peptalk.app`](https://play.google.com/store/apps/details?id=com.peptalk.app)

**Supported versions:** Any

| Patch | Description | Options |
|---|---|---|
| **Pep Talk Elite features** | Enables local Elite features, labels the profile status and silences unavailable-purchase warnings from background product lookup. Keeps authentication and purchase handling; does not grant server-side access or a subscription. |  |

## Quinn (`com.quinn.android`)

**Play Store:** [`com.quinn.android`](https://play.google.com/store/apps/details?id=com.quinn.android)

**Supported versions:**

| 4.5.12 |
| :---: |
| Version 4.5.12, build 799. |

| Patch | Description | Options |
|---|---|---|
| **Quinn Premium features** | Enables local subscription entitlement (login required) for unlimited listening and downloads, and removes screen-recording and capture-protection restrictions. |  |

## Remote for Android TV (`tech.simha.androidtvremote`)

**Play Store:** [`tech.simha.androidtvremote`](https://play.google.com/store/apps/details?id=tech.simha.androidtvremote)

**Supported versions:**

| 6.1.0 |
| :---: |
| Version 6.1.0, build 45. |

| Patch | Description | Options |
|---|---|---|
| **Disable remote page swipes** | Disables swiping between the D-pad or touchpad and number pad. Keeps the switch button and setup page swipes. Requires Remote ATV ad-free. Supports version 6.1.0, build 45. |  |
| **Increase D-pad hold tolerance** | Keeps a held D-pad arrow pressed while your finger moves. Stops on release or cancellation. Requires Disable remote page swipes and Remote ATV ad-free. Supports version 6.1.0, build 45. |  |
| **Remote ATV ad-free** | Disables advertising, restores startup and replaces premium activation with a local ad-free status. Removes the home banner and its spacing. Does not create a server subscription. |  |

## Science News Daily (`com.appsfornexus.dailysciencenews`)

**Play Store:** [`com.appsfornexus.dailysciencenews`](https://play.google.com/store/apps/details?id=com.appsfornexus.dailysciencenews)

**Supported versions:**

| 23.8 |
| :---: |
| Version 23.8, build 238 (ARM64 split). |

| Patch | Description | Options |
|---|---|---|
| **Science News Daily local subscription** | Reports the cached subscription flag as active, so ad-free reading, premium-post browsing, downloads and upsell-free screens stay enabled. Neutralizes the PairIP installation check so the app runs when installed outside Play Store. Preserves sign-in, Google Play billing callbacks, restore and the server verification request. |  |

## TickTick (`com.ticktick.task`)

**Play Store:** [`com.ticktick.task`](https://play.google.com/store/apps/details?id=com.ticktick.task)

**Supported versions:**

| 8.3.0.2 | 8.3.1.1 |
| :---: | :---: |
| Version 8.3.0.2, build 8302. | Version 8.3.1.1, build 8311. |

| Patch | Description | Options |
|---|---|---|
| **Disable analytics collection** | Disables declared analytics and crash collection and removes advertising permissions. Keeps Firebase Messaging and location permissions. Does not guarantee zero tracking. |  |
| **Restore notifications** | Restores Firebase certificate metadata on re-signed apps, with an Android 17 compatible token setup. Push delivery still requires device testing. |  |
| **Restore reminder alarms** | Restores task/reminder alarm scheduling on re-signed apps. |  |
| **TickTick Premium** | Enables client-side premium features and limits. Does not grant server-side AI access or a subscription. |  |

## Torrent Search Revolution V2 (`torrent.search.revolutionv2`)

**Play Store:** [`torrent.search.revolutionv2`](https://play.google.com/store/apps/details?id=torrent.search.revolutionv2)

**Supported versions:** Any

| Patch | Description | Options |
|---|---|---|
| **Torrent Search Revolution local Pro** | Enables the local Pro/ad-free branches, including search, native and banner ads and Pro settings. Preserves startup callbacks. Reviewed on 2.3.5; changed app bytecode requires review. Does not grant a Pro Key subscription or server entitlement. |  |

## Ultimea (`com.dynanic.ultimea`)

**Play Store:** [`com.dynanic.ultimea`](https://play.google.com/store/apps/details?id=com.dynanic.ultimea)

**Supported versions:**

| 1.4.5 | 1.4.4 |
| :---: | :---: |

| Patch | Description | Options |
|---|---|---|
| **Accent color** | Changes accent colors with a chosen color or Material You. |  |
| **Disable tracking** | Disables Firebase Analytics, Crashlytics, Logan and usage event uploads. |  |
| **Remove distractions** | Removes community, message and support entries. |  |
| **Remove popups** | Removes promotional and rating popups. |  |
| **Ultimea Black Mode** | Ports hxreborn's dark theme in fixed AMOLED mode, with light text, controls and artwork. ARM64 only. |  |
| **Ultimea Hide Explorer Tab** | Ports hxreborn's community navigation removal, including tab bodies, callbacks and controller indexes. ARM64 only. |  |

## Wanderlog (`com.wanderlog.android`)

**Play Store:** [`com.wanderlog.android`](https://play.google.com/store/apps/details?id=com.wanderlog.android)

**Supported versions:**

| 2.227 | 2.228 | 2.229 | 2.230 |
| :---: | :---: | :---: | :---: |
| Version 2.227, build 2026102307 (universal). | Version 2.228, build 2026110208 (universal). | Version 2.229, build 2026111701 (universal). | Version 2.230, build 2026112404 (universal). |

| Patch | Description | Options |
|---|---|---|
| **Wanderlog Pro features** | Enables local Pro feature checks, removes subscription prompts and auto-opening paywalls, hides the home Pro star, labels the profile button Pro Activated and brands the billing screen. Makes the app theme follow the device dark-mode setting, because the app's own dark mode entry is Pro-only and the preference is set by Wanderlog's servers on subscription. Keeps the patched bundle in place by disabling Expo OTA updates. Does not grant server-run AI, downloads, flight tracking, Google Maps export or a subscription. |  |

## YouCaster (`com.plusw.youcaster`)

**Play Store:** [`com.plusw.youcaster`](https://play.google.com/store/apps/details?id=com.plusw.youcaster)

**Supported versions:** Any

| Patch | Description | Options |
|---|---|---|
| **YouCaster unlock Pro** | Unlocks Pro features and removes local play and livestream limits. |  |
