# Context Monitor
### CSE 535: Mobile Computing · Project 1 · Fall 2026

| | |
|---|---|
| **Student** | Chinthalapani Sree Lasya Reddy |
| **ASU ID** | `<1237919815` |
| **Demo video** | [Watch on YouTube (unlisted)](<YouTube link>) |
| **Platform** | Android (Kotlin), min API 29 · tested on Android Emulator (Pixel 9, API 37) |

---
## Overview

**Context Monitor** is an Android app that uses the phone's built-in sensors to measure two vital
signs and lets the user log and see how they feel:

- **Heart rate:** from a 45-second fingertip video recorded with the back camera and flash
- **Respiratory rate:** from 45 seconds of accelerometer data with the phone on the chest lying on floor
- **Symptoms:** 10 symptoms rated from 0 to 5 (unrated symptoms are saved as 0)

Each check-up is saved as **one row with 12 values** (heart rate, respiratory rate and 10 symptom
ratings) in a **local Room (SQLite) database** on the phone, and the user can **delete all
recorded data** at any time, not rated symptoms are shown as 0.

---

## Features

| Screen | What it does |
|---|---|
| **Activity 0: Home** | *Record health data* opens the measurement screen. *Delete all recorded data if used before * asks for confirmation, then erases every row before that it shows the number of stored records. |
| **Activity 1: Measure** | **Heart rate:** pick the fingertip video → the course helper runs in a background coroutine for few mins → bpm. **Respiratory rate:** 45-second accelerometer measurement with a countdown → breaths/min. *Next* opens Activity 2 once both are measured. |
| **Activity 2: Symptoms** | Choose a symptom from a drop-down list, rate it with 0-5 stars, review all ratings, then *UPLOAD SYMPTOMS* saves the record and returns home. when not rated shows 0 stars.|

### Emulator mode
This project was developed on the **Android Emulator**, whose virtual accelerometer cannot sense
chest motion. The respiratory measurement still runs the real accelerometer for 45 seconds, but
computes the rate from the **course-provided CSV files** when the flag below is `true`:

```kotlin
// MeasureActivity.kt
const val USE_SAMPLE_CSV = true   // sets to false on a real phone to use live sensor data
```

For heart rate, the course-provided sample video is selected with the system file picker.

---

## How to run

1. Clone the repository and open it in **Android Studio**.
2. Let Gradle sync finish.
3. Run the app on an emulator or device (**API 29+**).
4. *(Emulator)* : Drag the course heart-rate video onto the emulator so it is saved in **Downloads**.
5. Use **App Inspection → Database Inspector** to view the `health_records` table live.

---

## Project structure

```
app/src/main/
├── java/com/lasya/contextmonitor/
│   ├─ MainActivity.kt            # Activity 0: home, delete all, record count
│   ├─ MeasureActivity.kt         # Activity 1: heart rate + respiratory rate
│   ├─ SymptomsActivity.kt        # Activity 2: symptom ratings + upload
│   ├─ HeartRateHelper.kt         # Course-provided heart-rate algorithm (Uri fix)
│   ├─ RespiratoryRateHelper.kt   # Course-provided respiratory-rate algorithm
│   ├─ HealthRecord.kt            # Room entity (table: health_records)
│   ├─ HealthDao.kt               # Room queries: insert, count, delete all
│   └─ AppDatabase.kt             # Room database (health_monitor.db)
├── assets/                        # CSVBreatheX/Y/Z.csv (course sample data)
└── res/                           # Layouts, colors, theme, symptom list
```

### Database schema: `health_records`

| Column | Type | Description |
|---|---|---|
| `id` | INTEGER | Auto-generated primary key |
| `timestamp` | INTEGER | Time of upload (ms) |
| `heart_rate` | INTEGER | Beats per minute |
| `respiratory_rate` | INTEGER | Breaths per minute |
| `nausea`, `headache`, `diarrhea`, `sore_throat`, `fever`, `muscle_ache`, `loss_of_smell_or_taste`, `cough`, `shortness_of_breath`, `feeling_tired` | INTEGER | Symptom rating 0-5 (0 = not reported) |

---
## Answers to Questions

### Q1. What specifications should be provided to Health-Dev to develop this application?

Health-Dev paper by (Banerjee et al., BSN 2012) is a framework designed for model-based development that uses a high-level specification of a pervasive health monitoring system, expressed in AADL, to automatically produce both the sensor code and the code for Android smartphones. Its specification module requires three categories of information.

**1. Sensor specification.** For every detected signal, the type of sensor, heartrate,sensitivity and platform, the algorithms utilized on it and the manner in which its data is conveyed. 
*Heart-rate sensor:* the camera with the flash activated, utilized as a photoplethysmography-ppg sensor at approximately 30 frames each second for a duration of 45 seconds. The sequence of algorithm execution is: extraction of red color intensity from the frame → smooth movement, → detection of peaks → heart rate calculation, corresponding to the peak-identification and heart-rate / ppg algorithms in Health-Dev'scode repository.-*Respiratory sensor:* the triaxial accelerometer is recorded at approximately 5 Hz for 45 seconds with the mobile on the torso. The sequence of the algorithm involves: magnitude of acceleration → alterations exceeding the limit → breaths per minute. This is absent in the codebase, therefore, as mentioned in the paper, it must be created as a personalized function and incorporated into the codebase.- *Communication:* the information is transmitted once for each measurement to the phone single hop.


**2. Network specification.** A simple star topology with the phone as the base station, and the
radio ON only during transmission to save the energy, since one reading is sent per measurement.

**3. Smartphone specification.** The user interface and phone's processing: Activity 0 with "Capture health records" and "Remove all logged data" buttons; activity 1 is featuring buttons to initiate each measurement and text displays indicating heart rate and respiratory rate; and the  activity 2 with aa spinner with the 10 symptoms,also a rating input from 1 to 5, a button labeled "Upload Symptoms."The obtained values are kept in local storage as a single entry of 12 values (heart rate,respiratory rate and 10 symptom evaluations), which can be removed upon deletion.

Ultimately, I would specify the criteria to validate prior to coding for less battery consumption of the camera, flash operation lasts for 45 seconds,the processing duration (the heart-rate calculation requires some time) and precision of measurement. One constraint is that Health-Dev is intended for outside body sensors.(e.g. TelosB, Shimmer) linked via Bluetooth, whereas Project 1 utilizes integrated sensors within the phone and requires a rating bar, a symptom form, and a database schema, which are missing from its codebase.

### Q2. How can bHealthy be used to give feedback to the user and develop a novel application that improves context sensing and generates a model of the user?

bHealthy paper by (Milazzo et al., Wireless Health 2013) is a wellness suite that utilizes physiological feedback.consisting of five elements: physiological sensors (ECG, EEG, accelerometer) and an evaluation application that assesses the individual's mental and physical condition, a proposal module for activities, training applications and a wellness thing that rates the user between 1 and 10. The main concept is to match physiological observation with intentional audio-visual cues. PETPeeves features a digital pet.whose mood relies on the extent of user exercise, and BrainHealth employs neuro feedback, in which Particles come together when the user's EEG-derived condition enhances and scatters when it worsens.The applications utilize a physiological database (generated via Health-Dev), along with the wellness report.

Project 1 serves as bHealthy's initial foundation:it is a local database in which each entry records heart rate, respiratory rate, and 10 symptom evaluations as given for a single examination. Expanding on that, I would create an innovative tool.
**respiration and recuperation guide**:- **Evaluation:** calculate the individual's baseline heart rate and breathing rate based on previous data, documents, and highlight anomalies, particularly when they arise with elevated symptom scores (e.g. elevatedbreathing rate along with difficulty in breathing).- **Recommendations and input:** when the evaluation identifies stress or respiratory issues, proposed directed breathing exercise. Throughout the session, the phone rests on the chest, and takes the live breathing rate from the accelerometer influences a visual, similar to the particles in BrainHealth or the pet in PETPeeves:a circle grows and shrinks with each inhalation, becoming more calm as respiration decreases toward the goal rate.- **Enhanced context detection:** utilizes the accelerometer to confirm that the user remains stationary before assessing (akin to bHealthy's comparison of baseline and exercise heart rates), gauge at regular times of day, and dismisses erratic readings beyond physiological limits. This could have recorded the unusually high 150 bpm measurement from the sample video.- **User model:** gradually understand each user's typical vital signs and how they fluctuate with symptoms, and if they get better following training sessions. This model subsequently tailors the proposals and produces a weekly wellness score from 1 to 10 along with a trend analysis report.- **Confidentiality:** all information remains on the device, with the option to erase everything when ever needed.

### Q3. Is mobile computing mostly about app development? Have your views changed?


Yes, my view has changed. Before this project I saw mobile computing mainly as building apps: screens, buttons and storing data. Building Project 1 and reading the two papers showed me that the app is only the visible layer.

Health-Dev shows that the app code itself can be generated automatically from a specification. The real engineering is in the model: which sensors to use, their sample rates, the signal-processing algorithms, communication, and requirements such as energy, lifetime and reliability across different hardware. bHealthy shows that the value of a mobile health system comes from sensing physiology, processing those signals, and closing a feedback loop that changes the user's behavior.

My own implementation confirmed that, the results depended on the sensors and algorithms, not the UI: the provided threshold based heart-rate algorithm gave 150 bpm on the sample video, above the normal resting range. Android's storage privacy rules broke the helper's file-path code. The heart-rate processing took minutes, so it had to run in the background to keep the app responsive. The emulator could not sense breathing, so I used the provided CSV data. The accelerometer had to be stopped after measuring to save battery, and the data had to be deletable for privacy. 

To me, mobile computing is about sensing context with limited resources (energy, computation, connectivity) while respecting privacy and the user.


---

## Generative AI Acknowledgment

Portions of the code in this project were generated with assistance from Claude, an AI tool
developed by Anthropic.
Reference: Anthropic. (2026). *Claude* [Large language model]. https://claude.ai

**Estimated AI-assisted code: ~20-25%** (of student-authored code, excluding the course-provided
helper functions and Android Studio template code).

**How it was used:** I developed the application based on the official Android documentation, utilizing Claude as a tutor to clarify doubts and ideas (Activities, Intents, sensors, coroutines, Room), to assist in troubleshooting buildmistakes. For the few most intricate sections not fully completed but rather in the coding errors area, the workflow concept was provided by me. I reviewed Claude's proposed code and verified it.along with the Android documentation and the TA's advice on Ed Discussion, and composed my own edition

---

## References

1. A. Banerjee, S. Verma, P. Bagade, S. K. S. Gupta, "Health-Dev: Model Based Development of
   Pervasive Health Monitoring Systems," *BSN 2012*.
2. J. Milazzo, P. Bagade, A. Banerjee, S. K. S. Gupta, "bHealthy: A Physiological Feedback-based
   Mobile Wellness Application Suite," *Wireless Health 2013*.
3. CSE 535 course staff, helper code:
   [heart rate](https://gist.github.com/animeshsingh75/f653f29a58e25bdde06cd01927cf06f3) ·
   [respiratory rate](https://gist.github.com/animeshsingh75/a3ff91839f6fc929f2d4be8963b6bdb3)
4. Android Developers:
   [Room](https://developer.android.com/training/data-storage/room) ·
   [Sensors overview](https://developer.android.com/develop/sensors-and-location/sensors/sensors_overview) ·
   [Access documents and files](https://developer.android.com/training/data-storage/shared/documents-files) ·
   [Get a result from an activity](https://developer.android.com/training/basics/intents/result) ·
   [Spinners](https://developer.android.com/develop/ui/views/components/spinner) ·
   [Dialogs](https://developer.android.com/develop/ui/views/components/dialogs)