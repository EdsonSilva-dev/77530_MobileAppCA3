# 77530_MobileAppCA3

Student ID 77530 · Mobile Apps II · AI Use Training

This Kotlin Android Studio exercise uses Jetpack Compose, Material 3, Firebase Authentication, Cloud Firestore, JUnit 4 and Android SensorManager. Open the project root, sync Gradle with Android Studio's bundled Java runtime and run the app on API 26 or higher.

* Section 1 lists customers, accepts new IDs, checks positive decimal balances and calculates a fresh total. The validation demo and JVM tests work without Firebase.
* Section 2 shows acceleration including gravity. Capture individual magnitudes, calculate their mean or clear the list. Captures survive menu navigation but can be lost when the activity is recreated. Use a device with an accelerometer.

## Firebase setup

1. In Firebase Console use a dedicated free project. Register an Android app with package com.example.a77530_mobileappca3.
2. Download its google-services.json into app/ and keep it out of version control. The Google Services plugin applies when the file exists.
3. Enable Authentication → Sign-in method → Anonymous. Create the default Cloud Firestore database in production mode and select a region.
4. In Firestore → Rules, publish these rules only in the isolated exercise project.

~~~js
rules_version = '2';
service cloud.firestore {
  match /databases/{database}/documents {
    match /customers/{id} {
      allow read: if request.auth != null;
      allow create: if request.auth != null
        && request.resource.data.keys().hasOnly(['id','name','location','balance'])
        && request.resource.data.id is int
        && request.resource.data.id > 0
        && string(request.resource.data.id) == id
        && request.resource.data.name is string
        && request.resource.data.name.size() > 0
        && request.resource.data.location is string
        && request.resource.data.location.size() > 0
        && request.resource.data.balance is float
        && request.resource.data.balance > 0
        && request.resource.data.balance <= 1.7976931348623157e308;
    }
  }
}
~~~

All authenticated users, including anonymous users, can read and add shared records. Updates and deletes are denied. Use fictional data only. These rules do not provide per-user isolation.

5. Sync, rebuild and open Customer Database online. The first database request creates missing IDs 1–4 transactionally. Refresh and restart to check for duplicates. Expect four customers totalling 850.00 in a fresh database. Add ID 5 with 150.00, retry that ID and check for five customers totalling 1000.00. Without configuration the app reports setup instructions.

## Commands from the project root

~~~powershell
.\gradlew.bat :app:assembleDebug
.\gradlew.bat :app:testDebugUnitTest
.\gradlew.bat :app:lintDebug
~~~

In Android Studio, right-click BalanceValidatorTest under app/src/test/java and select Run. The JUnit screen provides instructions only.

OpenAI Codex assisted with implementation, tests, validation and documentation.
