# HostelFix
Android app to report and track hostel maintenance issues.

## Week 1 progress
- Firebase project connected (Authentication, Firestore)
- Registration, login, logout, password reset
- Role-based routing (resident / caretaker)
- User profile screen
- Wireframes: docs/wireframes

## Tech stack
Kotlin, XML, Firebase Authentication, Cloud Firestore

## Screenshots
![Login](docs/screenshots/login.png)
![Profile](docs/screenshots/profile.png)

## How to run
1. Clone the repo and open it in Android Studio.
2. Create a Firebase project with Android package com.sameer.hostelfix
3. Put your google-services.json inside the app folder.
4. Enable Email/Password sign-in, create Firestore, publish firestore.rules
5. Sync Gradle and run.

## Week 2
- Report an issue with a photo
- Live feed of issues
- Filters and sorting
- "Me Too" upvote (one per student)

![Feed screen](screenshots/feed.png)
![Report screen](screenshots/report.png)