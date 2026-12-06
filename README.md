# MedAlert — Medicine & Expiry Management

MedAlert is an Android app that keeps a personal list of your medicines, reminds you when each dose is due, tracks whether you took it, and warns you before a medicine expires. It is built with Kotlin and Jetpack Compose, and all data stays on the device.

> **MedAlert is a reminder tool, not medical advice.** It does not diagnose, recommend doses, or replace guidance from a doctor or pharmacist. Reminders depend on device settings (notification permission, alarm permission, battery optimisation, Do Not Disturb) and can be delayed or blocked, so do not rely on the app alone for critical medication.

---

## Features

**Medicine management**
- Add, edit and delete medicines: name, dosage instructions, start date, optional end date, expiry date and any number of daily reminder times
- Material date and time pickers, with input validation
- Delete confirmation dialog
- Everything is stored locally (Room / SQLite), so the app works offline and keeps health data private

**Dose reminders**
- Scheduled notifications at the exact time, repeating daily between the start and end dates
- **Taken**, **Skipped** and **Snooze 10 min** buttons directly on the notification
- Reminders are restored after a phone restart or an app update

**Daily tracking**
- *Today* tab: every dose due today, sorted by time, with a progress bar
- Mark each dose Taken or Skipped, with Undo
- Automatic **missed-dose detection** (a dose still unlogged 60 minutes after its time)

**History and adherence**
- *History* tab for the last 7 or 30 days, grouped by day
- **Adherence percentage** = taken ÷ (taken + skipped + missed)

**Expiry management**
- Colour-coded expiry status on every medicine (normal, expiring soon within 30 days, expired)
- Warning banner on the Today tab
- Expiry notifications 30 days before, 7 days before and on the expiry day (9:00 AM)

**Permissions and safety**
- Notification permission (Android 13+) and exact-alarm permission (Android 12+) handled with in-app guidance and a "Fix settings" shortcut
- First-launch disclaimer; reminders degrade gracefully when permissions are missing
- Light and dark themes

---

## Tech stack

| Area | Choice |
|---|---|
| Language | Kotlin |
| UI | Jetpack Compose, Material 3 (no external UI libraries) |
| Architecture | MVVM (Compose screens → `AndroidViewModel` → Room) |
| Database | Room 2.8.4 with KSP, Flow for reactive updates |
| Scheduling | `AlarmManager` (exact alarms with fallback), `BroadcastReceiver`s |
| Notifications | Notification channels, action buttons via `PendingIntent` |
| Dates and times | `java.time` (`LocalDate`, `LocalTime`) |
| Min SDK | 26 (Android 8.0) |
| Build | Gradle (Kotlin DSL), Android Studio |

---

## Architecture

```
Compose screens (Today · Medicines · History · Add/Edit)
        │ observe Flow, call actions
        ▼
MedicineViewModel ───────────────► ReminderScheduler (AlarmManager)
        │                                   │ alarm fires
        ▼                                   ▼
Room DAOs                          ReminderReceiver / ExpiryReceiver
(MedicineDao, DoseLogDao)                   │
        │                                   ▼
        ▼                           NotificationHelper ──► notification
SQLite: medalert.db                         │ user taps Taken / Skipped / Snooze
 ├─ medicines                               ▼
 └─ dose_logs  ◄──────────────────── DoseActionReceiver
```

**Database (version 3)**

| Table | Columns |
|---|---|
| `medicines` | id, name, dosage, startDate, endDate (nullable), expiryDate, reminderTimes, createdDate |
| `dose_logs` | id, medicineId, doseDate, doseTime, status (`TAKEN` / `SKIPPED`) |

A dose with no row in `dose_logs` is *pending*. A pending dose more than 60 minutes overdue is *missed*. Missed status is derived, not stored.

---

## Technical highlights

- **Reliable reminders on modern Android.** Exact alarms where the permission allows, an inexact fallback where it doesn't, and a self-rescheduling daily alarm. A boot receiver restores alarms after restart and app updates.
- **Collision-free alarm IDs.** Daily reminders, expiry alerts and snoozes use separate request-code ranges, so a snooze can never overwrite the next day's reminder.
- **Runtime permission handling** for notifications (Android 13+) and exact alarms (Android 12+), with live status checks and guidance when something is switched off.
- **Interactive notifications.** Action buttons are handled by a `BroadcastReceiver` using `goAsync()` and coroutines to write straight to Room, so the app doesn't need to open.
- **Schema evolution without data loss.** Room migrations from v1 to v3.
- **Pure-Kotlin domain logic.** Expiry status, history reconstruction and adherence are plain functions with no UI dependency, so they are easy to unit test.
- **Date handling bug fixed.** The Material date picker works in UTC, so selected dates are converted with `ZoneOffset.UTC` to avoid off-by-one-day errors.
- **Custom design system.** A Material 3 light/dark colour scheme plus semantic status colours (success, warning) provided through a `CompositionLocal`.

---

## Getting started

### Requirements
- A recent stable **Android Studio** (with its bundled JDK)
- Android SDK Platform, Platform-Tools and Build-Tools (Android Studio offers to install what the project needs)
- An Android phone (Android 8.0+) with a USB cable, or an emulator
- An internet connection for the first Gradle sync

### Run it
1. Clone the repository
   ```bash
   git clone https://github.com/brunda6git/MedAlert.git
   ```
2. In Android Studio choose **File → Open** and select the `MedAlert` folder.
3. Wait for the Gradle sync to finish (the first sync downloads Gradle and the libraries).
4. Connect your phone with USB debugging on, select it in the device dropdown and press **Run**.

### Build an installable APK
**Build → Build Bundle(s) / APK(s) → Build APK(s)**. The debug APK is created at `app/build/outputs/apk/debug/app-debug.apk`.

---

## Project structure

```
app/src/main/java/com/mobileapp/medalert/
├── MainActivity.kt            Permissions, disclaimer, hosts the Compose UI
├── model/                     Medicine, DoseLog, ExpiryStatus, History (adherence logic)
├── data/                      AppDatabase (+ migrations), Converters, MedicineDao, DoseLogDao
├── reminder/                  ReminderScheduler, NotificationHelper,
│                              ReminderReceiver, ExpiryReceiver, DoseActionReceiver, BootReceiver
└── ui/                        MedAlertApp (navigation), TodayScreen, MedicineListScreen,
    │                          HistoryScreen, AddMedicineScreen, PickerFields, ExpiryBanner,
    │                          ReminderInfoCard, DisclaimerDialog, Components, MedicineViewModel
    └── theme/                 Color, Type, Theme
```

---

## Key rules in the code

| Rule | Value |
|---|---|
| Expiry warning window | 30 days |
| Expiry alerts | 30 days before, 7 days before, expiry day, at 9:00 AM |
| Missed dose | Unlogged and more than 60 minutes past its time |
| Snooze | 10 minutes |
| Adherence | taken ÷ (taken + skipped + missed), rounded to a whole percent |
| Doses counted in history | From the day after a medicine is added; doses not yet due are ignored |
| Reminder times per medicine | Up to 20 |

---

## Known limitations

- **Local only.** No backup or sync. Uninstalling the app deletes the data.
- **History is rebuilt from the current schedule.** Editing a medicine's times changes how past days are interpreted, and deleting a medicine deletes its history. A production app would store a snapshot of each scheduled dose.
- **Fixed thresholds.** The 60-minute missed window and 10-minute snooze are not configurable per medicine.
- **Reminder reliability depends on the device.** Manufacturer battery optimisation, Do Not Disturb and denied permissions can delay or block alarms.
- **Late entries miss early expiry alerts.** A medicine added when it is already within 30 days of expiry skips the earlier alerts (the in-app status and banner still show it).
- The app is designed for portrait use. Clock and time-zone changes are not specially handled.
- No drug database, interaction checking or clinical validation. English only.
- Automated tests are not written yet; the app has been tested manually on a physical Android device.

---

## Roadmap

- Unit tests for `buildHistory`, adherence and `expiryStatus`
- Store a snapshot of each scheduled dose so history is exact
- Per-medicine missed-dose window and snooze length
- Stock tracking with low-supply alerts
- Export history as CSV to share with a doctor
- Backup and restore
- Home-screen widget and localisation

---

## About

Semester project and research study, developed in Android Studio.

- **Authors:** Brunda Gunaga, Varsha Sheshadri

## Thank You