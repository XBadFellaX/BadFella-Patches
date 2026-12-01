<p align="center">
  <img src="patches-bundle.png" alt="BadFella monkey mascot with a patching screen" width="180">
</p>

<h1 align="center">BadFella Patches</h1>

<p align="center">Community app patches by BadFella.</p>

<p align="center">
  <a href="https://morphe.software/add-source?github=XBadFellaX/BadFella-Patches"><img src="https://img.shields.io/badge/Add_to-Morphe-00AFAA?style=for-the-badge" alt="Add to Morphe"></a>
</p>

## Contents

- [Get started](#get-started)
- [Patches](#patches)
- [Notes](#notes)
- [App update alerts](#app-update-alerts)

## Get started

1. Install [Morphe Manager](https://github.com/MorpheApp/morphe-manager/releases/latest) **2.2.0 or later**.
2. On your phone, tap **Add to Morphe** above (or manually add `https://github.com/XBadFellaX/BadFella-Patches` in **Sources**).
3. Refresh Sources; enable **Settings → Expert settings → Expert Mode** if needed for custom app selection. Enable pre-releases in the source settings to use development previews.
4. Select an unmodified APK/APKM/XAPK for a supported app below, choose your patches, then patch and install.
5. For updates, refresh this source and patch again using the **same Manager signing key** to preserve app data.

Manual import: download the `.mpp` from [Releases](https://github.com/XBadFellaX/BadFella-Patches/releases/latest) and add it in Manager's **Sources** screen.

**Before replacing an existing installation:** verify your task backup or sync. Apps signed with different keys cannot update each other; uninstalling removes local data.

## Patches

<!-- PATCHES_START -->
> **[v1.6.0](https://github.com/XBadFellaX/BadFella-Patches/releases/tag/v1.6.0)**&nbsp;&nbsp;&middot;&nbsp;&nbsp;`main`&nbsp;&nbsp;&middot;&nbsp;&nbsp;**58 patches** across **11 apps**&nbsp;&nbsp;&middot;&nbsp;&nbsp;[Full details](PATCHES.md)

| # | App | Patches | Version | Package |
|---|---|---|---|---|
| 1 | [**BoldVoice**](PATCHES.md#boldvoice-comwellocutionandroidapp) | 1 | `5.1.3` | [`com.wellocution.androidapp`](https://play.google.com/store/apps/details?id=com.wellocution.androidapp) |
| 2 | [**ChatGPT**](PATCHES.md#chatgpt-comopenaichatgpt) | 1 | `1.2026.307` | [`com.openai.chatgpt`](https://play.google.com/store/apps/details?id=com.openai.chatgpt) |
| 3 | [**Emby**](PATCHES.md#emby-commbandroid) | 2 | `Any` | [`com.mb.android`](https://play.google.com/store/apps/details?id=com.mb.android) |
| 4 | [**LinkedIn**](PATCHES.md#linkedin-comlinkedinandroid) | 37 | `4.1.1267–4.1.1276` | [`com.linkedin.android`](https://play.google.com/store/apps/details?id=com.linkedin.android) |
| 5 | [**Pep Talk**](PATCHES.md#pep-talk-compeptalkapp) | 1 | `Any` | [`com.peptalk.app`](https://play.google.com/store/apps/details?id=com.peptalk.app) |
| 6 | [**Remote for Android TV**](PATCHES.md#remote-for-android-tv-techsimhaandroidtvremote) | 3 | `6.1.0` | [`tech.simha.androidtvremote`](https://play.google.com/store/apps/details?id=tech.simha.androidtvremote) |
| 7 | [**Science News Daily**](PATCHES.md#science-news-daily-comappsfornexusdailysciencenews) | 1 | `23.8` | [`com.appsfornexus.dailysciencenews`](https://play.google.com/store/apps/details?id=com.appsfornexus.dailysciencenews) |
| 8 | [**TickTick**](PATCHES.md#ticktick-comtickticktask) | 4 | `8.3.0.2` | [`com.ticktick.task`](https://play.google.com/store/apps/details?id=com.ticktick.task) |
| 9 | [**Torrent Search Revolution V2**](PATCHES.md#torrent-search-revolution-v2-torrentsearchrevolutionv2) | 1 | `Any` | [`torrent.search.revolutionv2`](https://play.google.com/store/apps/details?id=torrent.search.revolutionv2) |
| 10 | [**Ultimea**](PATCHES.md#ultimea-comdynanicultimea) | 6 | `1.4.4` | [`com.dynanic.ultimea`](https://play.google.com/store/apps/details?id=com.dynanic.ultimea) |
| 11 | [**Wanderlog**](PATCHES.md#wanderlog-comwanderlogandroid) | 1 | `2.227–2.229` | [`com.wanderlog.android`](https://play.google.com/store/apps/details?id=com.wanderlog.android) |
<!-- PATCHES_END -->

## Notes

<details>
<summary>App-specific notes (TickTick, Emby, Remote for Android TV, LinkedIn)</summary>

- **TickTick:** Local lists and backups and the BadFella Settings entry were removed in `1.6.0-dev.6`. Export any local organization before updating.
- **Emby:** Supports both ARM64 and ARMv7 stock APKs. Firebase/DataTransport removal disables Firebase push; client unlock does not grant server Premiere entitlements.
- **Remote for Android TV:** The ad-free patch supports 6.1.0 build 45 APKM (ARMv7, ARM64, x86-64) and works with Morphe's unused-library stripping enabled.
- **LinkedIn notifications:** Restores original Firebase package and certificate headers on re-signed builds. Keep **GmsCore support** disabled to retain Google Play services; if selected, microG RE must be installed and allowed to run in the background.
- **LinkedIn diagnostics:** Open **BadFella Patches → Diagnostics** to record a 20-second performance capture (numeric timings, versions, device model, included patches; excludes account identity, text, URLs, cookies, and tokens).

</details>

## App update alerts

A daily check updates the [app update dashboard](https://github.com/XBadFellaX/BadFella-Patches/issues/12) when results change. Each row links to the newest comparable stable app listing and shows a dev patch target when the published preview differs from stable.

---

[GPLv3](LICENSE) · [Copyright and license notices](NOTICE) · [Issues](https://github.com/XBadFellaX/BadFella-Patches/issues)
