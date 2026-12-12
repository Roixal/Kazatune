<p align="center">
  <a href="https://github.com/Roixal/Kazatune">
    <img src="docs/logo.png" width="130" height="130" alt="Skim Music Logo" style="border-radius: 28px; box-shadow: 0 16px 38px rgba(0,0,0,0.5);" />
  </a>
</p>

# <p align="center">🎵 Skim Music</p>

<p align="center">
  <b>The modern, ad-free music streaming experience inspired by Apple Liquid Glass.</b><br/>
  Blending the addictive discovery of TikTok & Resso with the endless catalog of YouTube Music.
</p>

<p align="center">
  <a href="https://github.com/Roixal/Kazatune/releases/latest">
    <img src="https://img.shields.io/github/v/release/Roixal/Kazatune?style=for-the-badge&color=FF0050&label=LATEST%20VERSION" alt="Latest Version" />
  </a>
  <a href="https://github.com/Roixal/Kazatune/releases">
    <img src="https://img.shields.io/github/downloads/Roixal/Kazatune/total?style=for-the-badge&color=7F52FF&label=TOTAL%20DOWNLOADS" alt="Downloads" />
  </a>
  <a href="https://github.com/Roixal/Kazatune/stargazers">
    <img src="https://img.shields.io/github/stars/Roixal/Kazatune?style=for-the-badge&color=00F2FE&label=STARS" alt="Stars" />
  </a>
  <a href="https://github.com/Roixal/Kazatune/network/members">
    <img src="https://img.shields.io/github/forks/Roixal/Kazatune?style=for-the-badge&color=3DDC84&label=FORKS" alt="Forks" />
  </a>
  <img src="https://img.shields.io/badge/Platform-Android_8.0+-3DDC84?style=for-the-badge&logo=android&logoColor=white" alt="Android 8.0+" />
  <img src="https://img.shields.io/badge/License-GPL--3.0-blue?style=for-the-badge" alt="License: GPL-3.0" />
</p>

---

## 📸 Screenshots Showcase

<p align="center">
  <img src="docs/screenshots/01_skim_feed.png" width="19%" alt="Skim Discovery Feed" />
  <img src="docs/screenshots/02_search.png" width="19%" alt="Search & Discover" />
  <img src="docs/screenshots/03_library.png" width="19%" alt="Library & Downloads" />
  <img src="docs/screenshots/04_settings.png" width="19%" alt="Settings & Audio" />
  <img src="docs/screenshots/05_about_updates.png" width="19%" alt="In-App Auto Updates" />
</p>

<p align="center">
  <i>1. Vertical Discovery Feed &bull; 2. Instant Search &bull; 3. Personal Library &bull; 4. Audio Engine Settings &bull; 5. In-App Auto Updates</i>
</p>

---

## ⬇️ Quick Download & Install

Get the latest stable release directly from GitHub Releases:

<p align="center">
  <a href="https://github.com/Roixal/Kazatune/releases/latest">
    <img src="https://img.shields.io/badge/DOWNLOAD_LATEST_APK-v1.1.6-FF0050?style=for-the-badge&logo=android&logoColor=white" height="44" alt="Download APK" />
  </a>
</p>

1. Download **`SkimMusic-v1.1.6.apk`** from [GitHub Releases](https://github.com/Roixal/Kazatune/releases/latest).
2. Tap the file to install (*Allow installation from unknown sources* if prompted).
3. Open Skim Music and stream high-quality music without ads or subscriptions!

> [!TIP]
> **Built-in Auto Updates:** You only need to install the APK once! All future updates will be delivered directly inside the app with one-tap installation.

## 🖥️ Desktop development preview

The Windows and macOS desktop app is under active development and reuses Skim Music's JVM backend.
Run it from the repository with `./gradlew :desktopApp:run`. Build a Windows installer on Windows
with `./gradlew :desktopApp:packageMsi`, or a macOS disk image on macOS with
`./gradlew :desktopApp:packageDmg`.

The ambient browser preview opens from the sidebar and displays search results as floating artwork.
Opt-in camera and hand-sign recognition (`V` sign = open browser, swipe = browse, open palm = select,
fist = close) is wired through `PythonHandGestureEngine`; install the Python dependencies with
`python -m pip install -r desktopApp/gesture-requirements.txt` (MediaPipe requires Python <= 3.12).

---

## 🚀 What's New in v1.1.6

* **🖤 True AMOLED Black Mode & Clean OLED Surfaces:** Pure `#000000` AMOLED theme with `#08080A` card backgrounds and subtle 1dp borders for maximum battery efficiency and ultra-deep contrast.
* **⚡ MiniPlayer Live Progress Strip:** A sleek 2dp accent progress line along the top of `MiniPlayerBar` so you always know track progress while browsing Search or Library.
* **🖼️ Dual-Format Lyric Share Cards & Instagram Story Export:** Choose between **Portrait (up to 8 lines)** and **Landscape (4 lines)** formats. Features 1-tap direct export to **Instagram Stories** and WhatsApp.
* **🎧 Skim Smart DJ Mixing & 60fps Transitions:** Beat and key-matched DJ crossfades with auto Camelot mixing, customizable bar length, DJ EQ filter sweeps, and fluid paint-mix visual animations.
* **🎨 High-Contrast Monochrome & Accent Colors:** 9 vibrant UI themes (Skim Pink, Emerald Green, Electric Cyan, Royal Violet, Sunset Orange, Gold Amber, Ocean Blue, Crimson Red, Monochrome) with smart contrast logic on switches, buttons, and chips.
* **🔋 Clean Background Lifecycle:** Media service stops and releases resources cleanly when swiped away from Recents—no ghost playback or battery drain.

---

## 🌟 Comprehensive Feature Tour

### 📱 1. Infinite Vertical Discovery Feed
Experience music discovery reinvented for modern phones:
* **Continuous Full-Screen Feed:** Swipe through a never-ending, personalized stream of songs just like TikTok, Reels, or Resso.
* **Instant Background Prefetching:** Seamless audio buffering with zero audible stutter or loading freezes between swipes.
* **🎯 One-Tap Hook Jump:** Don't waste time on long intros—tap the **Hook** icon to instantly seek straight to the song's chorus, peak drop, or viral climax.
* **Double-Tap to Favorite:** Instant heart pop animation that syncs liked tracks directly into your Library.

### 🎤 2. Word-by-Word Synced Karaoke Lyrics & Share Cards
* **Dynamic Karaoke Highlighting:** Real-time synchronized lyrics illuminate word-by-word as the artist sings.
* **Timing Calibration Micro-Controls:** Built-in micro-adjust controls (`-0.5s`, `+0.5s`, and reset) to guarantee frame-perfect synchronization with any audio stream.
* **🖼️ Dual-Format Lyric Share Cards:** Tap and select up to 8 lines (Portrait 9:16) or 4 lines (Landscape 16:9) to generate high-resolution cards with blurred album backdrops. Direct 1-tap share to **Instagram Stories** and messaging apps.

### 🎧 3. Skim Smart DJ Mixing & 60fps Paint-Mix Transitions
* **Auto Beat & Key Matching:** Smoothly transitions between tracks using BPM matching and Camelot Wheel harmonic key compatibility.
* **Custom Transition Presets:** Choose from Club Mix, Radio Edit, Chill Fade, or Ambient Morph with customizable bar counts (4, 8, 16 bars).
* **DJ EQ Sweeps & Filter Crossfades:** Automatic low-pass and high-pass frequency crossfading for club-quality transitions.
* **Paint-Mix Visual Transitions:** 60fps GPU shader artwork blend that swirls album colors seamlessly when tracks change.

### 🎛️ 4. 10-Band Studio Equalizer
* **Robert Bristow-Johnson Audio Filters:** High-precision biquad equalization providing bit-perfect sound shaping.
* **Genre & Hardware Presets:** Includes Bass Booster, Vocal Clarity, Electronic, Hip-Hop, Rock, and Flat bypass modes.
* **Custom Sliders & Bass Boost:** Tailor frequency response to your headphones or car audio system.

### 💿 5. Self-Healing Playback & Tap-to-Reload Vinyl Turntable
* **Animated Vinyl Player:** A spinning turntable disc animates smoothly in the lower corner during playback.
* **Fail-Safe Self-Healing:** Expired streaming tokens or transient network drops causing audio to stall? **Tap the rotating vinyl disc**. The app immediately invalidates stale streams, fetches fresh high-bitrate tokens, purges buffers, and resumes playback in less than a second without disrupting your listening queue.

### 🔄 6. GitHub-Powered In-App Auto Updates
* No reliance on Google Play Store or third-party app managers.
* The app queries the GitHub Releases API quietly in the background on startup (with smart caching).
* Whenever a new version is published, an elegant Liquid Glass update modal presents the full release notes, download progress bar, and speed indicators with one-tap in-place installation.

### 🧠 7. 100% Private On-Device AI Music Taste Engine
* **Zero Cloud Dependence:** Runs entirely on your phone's processor without paid Gemini, OpenAI, or external API keys.
* **Deep Behavioral Analysis:** Tracks real-world listener patterns—evaluating track skip rates, completion percentages, replay frequencies, and morning vs. late-night listening habits.
* **Dynamic Archetypes & Variety Score:** Generates customized persona profiles (e.g., *"Late-Night Melancholic Explorer"*, *"High-Energy Groove Hunter"*) alongside listening variety radar metrics.

### 🔀 8. Universal Playlist Migration (Spotify, YouTube, Text)
* Migrate your entire music collection in seconds without starting over.
* Paste any **Spotify playlist link**, **YouTube / YouTube Music playlist URL**, or plain-text tracklist (`Track Name - Artist`).
* Automatically matches metadata against YouTube Music's high-fidelity audio streams and imports them directly into your local database.

### ⬇️ 9. Offline Downloads & Local Music Storage
* Save any track, album, or playlist for 100% offline playback.
* Listen anywhere without using mobile data or requiring Wi-Fi.
* Integrated download manager with background resumption.

### 🛡️ 10. SponsorBlock & Smart Audio Focus
* **SponsorBlock Integration:** Automatically skips non-music audio segments, sponsored endorsements, skit banter, and silent outros.
* **Audio Focus Management:** Graceful volume ducking during navigation announcements and automatic audio pause upon Bluetooth or headphone disconnection.
* **System Media Player:** Full Android 13+ Notification Media Player with scrubber seekbar, lock screen artwork, and Bluetooth/Android Auto metadata support.

### 📻 11. Last.fm Background Scrobbling
* Automatic scrobbling at the 50% song completion or 4-minute milestone.
* Real-time Now Playing broadcasts and liked song synchronizations to your Last.fm profile.

### 📲 12. Android Home Screen Glance Widgets
* **Turntable Player Widget:** Interactive rotating disc launcher widget with one-tap play, pause, and skip controls.
* **Recent Playlists Widget:** Instant launcher shortcuts to your top playlists and downloads.
* **30-Day Insights Widget:** Glance at your top artist, total streaming hours, and listening variety.

### 💎 13. Liquid Glass UI & True AMOLED Mode
* **True AMOLED Mode:** Deep `#000000` pitch-black backgrounds with `#08080A` cards and subtle 1dp border highlights.
* **Live MiniPlayer Progress Strip:** Ultra-thin 2dp accent progress indicator along the top edge of the player bar.
* **9 Accent Color Themes:** Skim Pink, Emerald Green, Electric Cyan, Royal Violet, Sunset Orange, Gold Amber, Ocean Blue, Crimson Red, and Monochrome.
* **Dynamic Fluid Mesh Shaders:** Real-time Palette API color extraction for living album backdrops.
* **Custom DIN Pro Typography:** Ultra-clean, modern geometric typography across all views.
* **Dual-Pane Landscape Mode:** Split layout with large animated lyrics and widescreen album showcase.

### 🔒 14. 100% Privacy-First Telemetry (Aptabase)
* Zero invasive tracking: No Google Advertising IDs, no device fingerprinting, and no Google Play Services bloat.
* Fully functional on deGoogled ROMs (GrapheneOS, LineageOS, CalyxOS).

---

## 🎮 Gestures & Shortcuts Quick Reference

| Gesture / Control | Action |
| :--- | :--- |
| **Swipe Up / Down** | Advance to next / previous song in the discovery feed |
| **Double Tap Card** | Like track and add to Favorites (plays heart animation) |
| **Swipe Down in Lyrics** | Smoothly dismisses full-screen lyrics view back to the player |
| **Tap Rotating Vinyl** | **Self-healing reload:** Purges stalled streams and refreshes audio tokens |
| **Tap 🎯 Hook Button** | Immediately seek to the song's chorus / peak moment |
| **Rotate to Landscape** | Opens the dual-pane widescreen player with large vinyl & synced lyrics |
| **Tap 3-Dots (...)** | Opens full track details, artist page, share, and playlist controls |

---

## 🤝 Fork & Contribute — Help Build the Future of Music!

We believe music software should be **open, ad-free, and community-driven**. Whether you are a developer, designer, or music enthusiast, your contributions are warmly welcomed!

<p align="center">
  <a href="https://github.com/Roixal/Kazatune/fork">
    <img src="https://img.shields.io/badge/FORK_THIS_REPOSITORY-Click_Here-00F2FE?style=for-the-badge&logo=git&logoColor=black" height="42" alt="Fork Repository" />
  </a>
</p>

### 💡 Ideas & Areas Where You Can Contribute:
* 🎨 **UI / UX Themes & Shaders:** Create new glass gradients, accent colors, and custom visualizer themes.
* 🌍 **Localization & Translations:** Help translate Skim Music into your native language!
* 🎛️ **Audio Processing & EQ:** Contribute equalizer presets, spatial audio effects, or crossfade transitions.
* 📱 **WearOS & Auto:** Expand the home screen widgets, Android Auto dashboard, or WearOS companion app.
* ⚡ **Performance & Scrapers:** Optimize YouTube Music and lyrics scraper resilience.

### 🚀 How to Get Started in 3 Steps:
1. **Fork the Repo:** Click the **Fork** button at the top right of this page.
2. **Make Your Changes:** Create a feature branch (`git checkout -b feature/CoolNewFeature`) and commit your work.
3. **Open a Pull Request:** Submit your PR, and we'll review and merge it with full credit to you!

Don't forget to **⭐ Star this repository** if you enjoy using Skim Music!

---

## 👥 Developers & Core Team

<table align="center">
  <tr>
    <td align="center" width="220">
      <a href="https://github.com/krixh15">
        <img src="https://avatars.githubusercontent.com/u/191388856?v=4" width="110" style="border-radius: 50%; box-shadow: 0 4px 14px rgba(0,0,0,0.4);" alt="KRISH KUMAR" /><br /><br />
        <b>KRISH KUMAR</b>
      </a><br />
      <sub>Developer</sub>
    </td>
    <td align="center" width="220">
      <a href="https://github.com/Roixal">
        <img src="https://avatars.githubusercontent.com/u/89669578?v=4" width="110" style="border-radius: 50%; box-shadow: 0 4px 14px rgba(0,0,0,0.4);" alt="Roixal" /><br /><br />
        <b>Roixal</b>
      </a><br />
      <sub>Developer</sub>
    </td>
  </tr>
</table>

---

## 📄 License

Distributed under the **GNU General Public License v3.0**. See the [LICENSE](LICENSE) file for more details.

<p align="center">
  Crafted with ❤️ for music enthusiasts worldwide.
</p>
