# SpaceShooter — 2D Android Arcade Game

An interactive 2D Android arcade game built with **Java**, featuring custom canvas rendering, background enemy spawning via **Bound Service** & **BroadcastReceiver**, and game result **Notifications**.

## ✨ Key Features
- **Custom 2D Gameplay (`ShooterView`):** Touch-drag ship movement, shooting mechanics, collision detection, 3-lives system, and win condition (destroy 10 enemy ships).
- **Bound Service & Periodic Spawning (`EnemyService`):** Uses `ServiceConnection`, `Binder`, and `Handler` to periodically broadcast enemy spawn events every 900ms.
- **Event Communication (`BroadcastReceiver`):** Decoupled communication between `EnemyService` and `GameActivity`.
- **Notifications (`GameNotification`):** Runtime notification permission handling (Android 13+) and `NotificationChannel` alerts for match results.
- **Multi-Screen Flow:** `MainActivity` (Menu & Guide Dialog) → `GameActivity` → `ResultActivity`.

## 🛠️ Tech Stack
- **Language:** Java
- **Platform:** Android SDK (AppCompat, Edge-to-Edge WindowInsets)
- **Architecture & APIs:** `Activity`, `Custom View (Canvas)`, `Bound Service`, `BroadcastReceiver`, `NotificationManager`

## 📂 Project Structure
- `MainActivity.java` — Main menu, notification permission request, how-to-play dialog
- `GameActivity.java` — Game screen managing `ServiceConnection` & `BroadcastReceiver`
- `EnemyService.java` — Bound service broadcasting periodic spawn signals
- `ShooterView.java` — Custom 2D canvas game loop, rendering, and collision logic
- `ResultActivity.java` — End-of-game win/lose summary screen
- `GameNotification.java` — Notification channel & result notification helper
