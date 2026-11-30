# LiteTV Launcher 14

A lightweight, minimal Android TV launcher built in Kotlin and Jetpack Compose for **MME Android 14 Smart TVs** (optimized for **2 GB RAM / 16 GB storage**) and compatible with standard Android 14 TVs without relying on brand-specific APIs.

## Key Features

- **Remote Control First Navigation:** Clean D-pad focus rings, subtle scale feedback, `MENU`/`INFO` key (or long-press) quick actions, and intuitive up/down/left/right traversal.
- **Recent & Pinned Quick Access:** Automatically tracks recently opened apps from the launcher and lets you pin favorites to the top strip, plus a dedicated **Recent** shortcut modal.
- **Safe, Non-Invasive System Health Monitor:** Read-only RAM (`ActivityManager.MemoryInfo`) and internal storage (`StatFs`) gauges, device info, and direct shortcuts to Android Storage & System Settings. Never claims to force-close other apps or clear background tasks.
- **Clear Return to Original Launcher:** Built-in **Original Launcher** pill on the home bar to immediately open your stock TV launcher or jump straight to Android's Default Home App settings.
- **2 GB RAM & 16 GB Storage Tuned:** Memory-bounded icon/banner `LruCache`, lifecycle-scoped telemetry refresh (zero background services), optional ambient backdrop toggle, and trimmed dependencies for a small APK footprint.

---

## Installation Instructions

### Option 1: Download Prebuilt APK from GitHub Releases
1. Open the **Releases** page of this GitHub repository.
2. Download `LiteTV-Launcher-14-release.apk` (or `LiteTV-Launcher-14-debug.apk` if no release signing secrets are configured).
3. Install on your Android 14 Smart TV using one of the methods below:
   - **USB Drive / File Manager:** Copy the APK to a USB stick, plug it into your TV, open your TV's file manager, and select the APK to install (allow *Install unknown apps* if prompted).
   - **ADB over Network (from PC/Mac):**
     ```bash
     adb connect <TV_IP_ADDRESS>:5555
     adb install -r LiteTV-Launcher-14-debug.apk
     ```

### Option 2: Build Locally in Android Studio
1. Open this folder in **Android Studio** (JDK 21 / Android SDK 36).
2. Let Gradle sync, then run **Build > Build Bundle(s) / APK(s) > Build APK(s)** or run:
   ```bash
   gradle :app:assembleDebug
   ```

---

## Setting as Default TV Home (and Stopping the Stock Launcher from Returning)

On Android 14 Smart TVs, simply opening a launcher from the app drawer does not override the remote's **Home** button until Android's `HOME` role is assigned to **LiteTV Launcher 14**:

1. Inside LiteTV Launcher 14, open **Set Default** (or **Gear > Set LiteTV as Default Home**) and confirm **Always** / **Set as default**.
2. **To switch back anytime:** Select **Original TV** (or **Gear > Default Launcher / Original TV**) to return to your stock TV launcher or change the default Home app.
3. **If your MME / Android 14 TV firmware still reverts to the stock launcher when pressing Home:**
   Some TV manufacturers lock the Home role or hide the Default Home chooser in Settings. Run this once over ADB from a PC/phone:
   ```bash
   adb connect <TV_IP_ADDRESS>:5555
   adb shell cmd role add-role-holder android.app.role.HOME com.aistudio.litetvlauncher.qvmpkx
   ```
   *(If the firmware still overrides `HOME`, check the stock launcher package name via `adb shell cmd package resolve-activity -c android.intent.category.HOME -a android.intent.action.MAIN` and disable/re-enable it safely with `adb shell pm disable-user --user 0 <stock_launcher_pkg>`.)*

---

## Automated GitHub Releases

The included `.github/workflows/build-release.yml` workflow automatically runs unit tests, builds the APK, and publishes a GitHub Release with downloadable `.apk` files on every push to `main`, any `v*` tag (e.g. `git tag v1.0.0 && git push origin v1.0.0`), or a manual **Run workflow** trigger.

To also attach a release-signed APK in CI, add these optional repository secrets in GitHub:
- `RELEASE_KEYSTORE_BASE64` — Base64-encoded `.jks` keystore (`base64 -w 0 my-upload-key.jks`)
- `STORE_PASSWORD` — Keystore password
- `KEY_PASSWORD` — Key password for alias `upload`
