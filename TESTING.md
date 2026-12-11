# Testing and Evaluation

This document supports Section 4 of the final report. It records the test environment, test types, representative cases, results and known issues for CampusFlow.

## Test Environment

- Windows 11
- Android Studio with an Android API 37.2 emulator
- Debug build with minSdk 26 and targetSdk 37
- Demo account 20230001 with the name Zhang San
- Local mock data, refreshed once per minute

## Test Types and Coverage

| Test Type | Scope | Status | Notes / Evidence |
| --- | --- | --- | --- |
| Unit Test | Busy level thresholds and low peak recommendation | Done | JUnit tests in `domain/src/test` |
| Integration Test | Shared repository, session state and navigation between pages | Done | Pages read the same snapshot and keep state after navigation |
| System / Acceptance Test | Home, login, canteen, takeout, store details and laundry flows | Done | Manual black box testing on the emulator |
| Regression Test | Build, install and core flows after interface changes | Done | Build and core paths rechecked after each change |
| Performance Observation | Cold start, page switching and 60 second refresh | Done | No visible lag during normal use |
| UI / Usability Test | Light and dark theme, status colors, empty and loading states | Done | Visual inspection across main pages |

## Representative Test Cases

| ID | Steps | Expected Result | Actual Result |
| --- | --- | --- | --- |
| T01 | Run `assembleDebug`, install the APK and start the app | The build and install succeed and the home page opens without a crash | Passed |
| T02 | Sign in with 20230001 and Zhang San, then try an empty input and a wrong name | Valid login shows the profile and reminder card. Invalid input shows a clear message | Passed |
| T03 | Switch canteen categories and enable the shortest queue sort | The list and count update with the filter. The shortest queue appears first | Passed |
| T04 | Open the takeout tab and read the order card | The pickup code, remaining minutes, three step progress and takeout stores are shown | Passed |
| T05 | Switch laundry type and floor, then check the user device | Device type, floor and counts update together. W-03 stays at the top and is marked as mine | Passed |
| T06 | Record the update time and queue size, wait 60 seconds and compare three pages | The update time and data change. All pages use the same snapshot | Passed |

## Results

All six representative cases passed. The three JUnit tests passed, covering busy level thresholds and low peak recommendation. The build and install succeeded and no blocking defect appeared in the tested flows.

## Known Issues and Limitations

- Data access. The current version uses local mock data. A real canteen and laundry interface can replace the mock source later.
- Test coverage. The tests used one Android emulator. Real devices and different screen sizes can be added in later testing.
- Message alerts. The app currently shows reminders inside the page. Takeout and laundry completion alerts can be added later.

## Reproduce

```bash
# Run domain unit tests
.\gradlew.bat :domain:testDebugUnitTest

# Build the debug APK
.\gradlew.bat assembleDebug

# Install on a connected emulator or device
adb install -r app\build\outputs\apk\debug\app-debug.apk
```

Demo account: 20230001 / Zhang San.
