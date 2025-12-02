# 🛡️ Anti-Theft Security Guard

A production-grade Android security application developed as a technical showcase. It uses Sensor Fusion and Foreground Services to protect devices from theft via Pocket, Motion, and Charger detection.

---

## 🚀 Key Features (User Experience)

1.  **Pocket Detection:** Uses the Proximity sensor with a **1.5s debounce algorithm** to prevent false positives while walking.
2.  **Motion Detection:** Features a **3-Second Grace Period** (Arming Delay) so users have time to place the device down before protection activates.
3.  **Charger Detection:** Instantly detects `ACTION_POWER_DISCONNECTED` broadcasts even if the app is killed.

### 4. Smart Disarm & Loop Prevention
The application implements a strict **"Session-Based Security"** model.
* **Behavior:** When the alarm triggers, the only way to stop it is to successfully **Unlock the Device** (Biometric/Pattern/PIN) via the system lock screen.
* **Why Services Auto-Stop:** Upon unlock (`ACTION_USER_PRESENT`), all active detectors are deliberately disabled.
* **Loop Prevention:** If services remained active after unlock, a "False Positive Loop" would occur. For example, if you unlock the phone to stop a Motion Alarm, you are now holding the device. If the Motion Detector stayed on, it would immediately detect your hand movement and trigger the alarm again instantly. Disabling services upon valid authentication ensures the device is usable immediately.

### 5. Boot Persistence
Protection settings are saved in **DataStore** and automatically restored after a device reboot via a `BootReceiver`.

---

## 🛠️ Technical Architecture

This project strictly follows **Modern Android Development (MAD)** standards:

| Component | Technology | Reasoning |
| :--- | :--- | :--- |
| **Dependency Mgmt** | **Version Catalog** | `libs.versions.toml` centralizes dependencies for maintainability. |
| **Architecture** | **MVVM** | Separation of concerns. UI observes state; logic is decoupled. |
| **DI** | **Hilt (Dagger)** | Manages singletons (`SensorManager`, `ExoPlayer`) and testability. |
| **Concurrency** | **Coroutines & Flow** | Used for non-blocking sensor processing and reactive UI updates (`StateFlow`). |
| **Persistence** | **DataStore (Proto)** | Type-safe, asynchronous replacement for SharedPreferences. |
| **Services** | **LifecycleService** | Prevents memory leaks by auto-cancelling coroutines when services stop. |
| **Background** | **Foreground Service** | Used `ServiceType.SPECIAL_USE` to ensure reliability against Doze Mode. |

---
## 🧪 Testing Instructions

### 1. Motion Detection Test
1.  Open App -> Enable **Motion Detection**.
2.  **Wait 3 Seconds:** You will see a "Toast" message: *"Arming in 3 seconds..."*.
3.  Place phone on table.
4.  After the delay, pick up or shake the phone.
5.  **Result:** Siren should sound and phone should vibrate.
6.  **Stop:** Unlock the phone screen.
7.  **Verification:** Ensure the Motion switch in the app is now OFF (preventing the loop).

## 📱 Compatibility & Testing

This application has been rigorously tested on physical devices ranging from Android 11 to Android 15 to ensure sensor reliability across different OEMs.

### Tested Devices
| Device Model | Android OS | Status | Notes |
| :--- | :--- | :--- | :--- |
| **Realme 9** | Android 13 | ✅ Pass | Alarm successfully overrides **Silent**, **Vibration**, and **DND** modes. |
| **Itel S24** | Android 14 | ✅ Pass | Foreground service adheres to Android 14 strict background policies. |
| **Itel S25** | Android 15 | ✅ Pass | Verified on latest Android API 35 (Vanilla Ice Cream). |
| **Tecno Spark 8C** | Android 11 | ✅ Pass | Verified backward compatibility and sensor stability on older hardware. |

*Note: For Realme, Tecno, and Itel devices, please whitelist this application in the "Battery Optimization" or "Auto-Start" settings to ensure the background service is not killed by aggressive OEM power management.*
---

*Developed by Tabib-ur-Rehman*