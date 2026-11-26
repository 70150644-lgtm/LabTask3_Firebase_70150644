# UOL Lab Fault Desk - Lab Task 3 (Firebase + RecyclerView)

## Before you run (IMPORTANT)
1. Firebase Console -> create your own project -> Build -> Realtime Database -> Create database -> Test mode.
2. Project settings -> Add Android app. Package name: com.example.uollabfaultdesk
   (or change namespace/applicationId in app/build.gradle.kts and the Java package to your own).
3. Download google-services.json and REPLACE the placeholder file at app/google-services.json.
4. Open this folder in Android Studio -> Sync -> Run.
5. For GitHub: .gitignore already excludes google-services.json. Keep it INSIDE the ZIP for SLATE.

Database node: LabFaults/<push key>/{id, labRoom, pcNumber, problem, priority, status}
