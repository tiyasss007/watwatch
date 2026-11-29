⚡ WattWatch — Hostel Energy Reporting App

WattWatch is an Android mobile application built with Kotlin and Jetpack Compose that empowers hostel residents to report wasted electricity (unattended fans, lights, and air conditioners) in seconds. Reports are logged directly to a shared Google Sheet via a serverless Google Apps Script webhook, allowing hostel wardens to track and resolve issues in real time without needing a separate admin app.

📱 App Screenshots

Sign-In Screen

Live Home Dashboard

Report an Issue Form

Warden Google Sheet

Google Sign-In with warm cream & forest green Material 3 UI

Real-time Open vs. Resolved counters & activity feed

Quick block/room reporting with optional anonymity

5-column live log where typing done resolves issues

✨ Key Features

One-Tap Campus Authentication: Streamlined Google Sign-In flow to verify student identity quickly.

Live Energy Dashboard: Displays real-time Open reports and Resolved metric cards alongside a scrollable Recent reports activity feed with color-coded status badges (REPORTED in yellow, RESOLVED in green).

Frictionless Issue Reporting: Pre-populated hostel block/room defaults (bh1-bblock-404), optional student name (defaults to Anonymous), and input validation guardrails.

Zero-Backend Two-Way Sync: Uses Google Apps Script (doPost & doGet) connected to Google Sheets—eliminating server hosting costs while giving wardens a familiar spreadsheet interface.

One-Word Resolution Workflow: When a warden types done or Done into the Status column of the Google Sheet, the Android app automatically updates the report badge to RESOLVED and recalculates dashboard counters.

🛠️ Tech Stack

Language: Kotlin

UI Toolkit: Jetpack Compose (Material 3)

Concurrency: Kotlin Coroutines (Dispatchers.IO)

Networking & Parsing: Native java.net.HttpURLConnection & org.json (zero third-party network bloat)

Backend / Database: Google Apps Script Web App + Google Sheets

🔄 How It Works (Architecture)

┌───────────────────┐    HTTP POST (JSON)     ┌──────────────────────────┐
│  WattWatch App    │ ──────────────────────► │  Google Apps Script      │
│ (Jetpack Compose) │                         │  doPost(e) / doGet(e)    │
│                   │ ◄────────────────────── │                          │
└───────────────────┘    HTTP GET (JSON [])   └────────────┬─────────────┘
                                                           │ Appends & Reads
                                                           ▼
                                              ┌──────────────────────────┐
                                              │  Google Sheets Ledger    │
                                              │  [Time|Name|Loc|Desc|St] │
                                              └──────────────────────────┘


Submitting a Report (doPost): When a student taps Submit Report, ReportScreen dispatches a background coroutine that sends a JSON payload (name, location, description) to the Apps Script /exec webhook, appending a new timestamped row to the spreadsheet.

Fetching Live Status (doGet): On launch or when tapping the top-bar Refresh button, HomeScreen calls fetchReportsFromGoogleSheet(), which parses the spreadsheet rows in reverse chronological order and checks whether Column E (Status) equals "done" (case-insensitive).

🚀 Setup & Installation

1. Google Sheets & Apps Script Backend

Create a new Google Sheet with the following headers in Row 1 (A1:E1):
Timestamp | Student Name | Location | Description | Status

Open Extensions > Apps Script and deploy a Web App containing doPost(e) (to append rows) and doGet(e) (to return rows as JSON).

Set Execute as to Me and Who has access to Anyone, then copy the generated /exec Web App URL.

2. Android Project Configuration

Clone this repository:

git clone https://github.com/tiyasss007/watwatch.git


Open the project in Android Studio (Ladybug or newer recommended).

Open app/src/main/java/com/example/watwatch/report.kt and paste your Apps Script URL into GOOGLE_SHEET_WEBHOOK_URL:

const val GOOGLE_SHEET_WEBHOOK_URL = "https://script.google.com/macros/s/YOUR_SCRIPT_ID/exec"


Ensure <uses-permission android:name="android.permission.INTERNET" /> is declared in AndroidManifest.xml.

Build and run the app on an Android emulator or physical device (API 24+).

📂 Project Structure

app/src/main/java/com/example/watwatch/
├── MainActivity.kt      # App entry point, LoginScreen, HomeScreen, StatCards & BottomBar
├── report.kt            # ReportScreen form UI, sendReportToGoogleSheet(), fetchReportsFromGoogleSheet()
└── ui/theme/            # Custom Cream, Forest Green, Lime Accent & Deep Navy Material 3 theme


👨‍💻 Author

Tiyas Das

B.Tech — Lovely Professional University, Phagwara, Punjab
