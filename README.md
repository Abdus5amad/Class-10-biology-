# SciSprint — Class 10 Science Learning App

> **"Learn Smart. Practice Better. Score Higher."**

SciSprint (formerly BioSprint) is a native Android Class 10 Science learning application covering Biology, Chemistry & Physics built with **Kotlin, Jetpack Compose, Material 3, Navigation Compose, and SQLite** for NCERT Class 10 Science (Biology).

## NCERT Class 10 Biology Syllabus Coverage

Follows the current rationalised NCERT Class 10 Science textbook:

- **Chapter 5:** Life Processes (10 topics)
- **Chapter 6:** Control and Coordination (8 topics)
- **Chapter 7:** How do Organisms Reproduce? (9 topics)
- **Chapter 8:** Heredity (8 topics)
- **Chapter 13:** Our Environment (8 topics)

**Total:** 5 chapters · 43 illustrated topics · 180+ topic-specific practice questions · 58 active-recall flashcards · 16 zoomable scientific vector diagrams.

## Key Features

- **Custom Branding & Theme:** DNA-helix + leaf vector logo, emerald green (`#16A36A`) & soft ivory (`#F8FAF7`) design system with Light, Dark, and System themes.
- **Animated Splash & Onboarding:** Select syllabus, personalize name, choose daily study goal, or skip anytime.
- **Home Dashboard:** Continue Learning card, daily goal ring, syllabus progress, learning streak, quick access tiles, chapter cards, and recently studied topics.
- **Illustrated Quick Notes:** Every topic includes intro, line-by-line notes, concept explanation, interactive **pinch-to-zoom scientific diagram**, definitions, terminology chips, daily-life examples, exam key points, common mistakes, and **4–5 topic-specific practice questions** with instant feedback.
- **Flashcards:** 3D flip animation, *Know It* / *Need Revision* spaced repetition, Daily 10-Card Challenge, Random Revision, Difficult Cards, and Saved Cards.
- **Practice Tests:** Chapter-wise timed quizzes, Full Syllabus Timed Mock Test (20 MCQs), detailed results summary with accuracy, weak topics, and explanations.
- **Exam Booster:** Key comparison tables (Differences), Definitions, Scientific Diagrams gallery, and Short/Long Answer Q&A clearly labeled as `NCERT Core Concept` or `Predicted Practice`.
- **Mistake Notebook & Bookmarks:** Offline SQLite persistence for saved topics, difficult questions, flashcard mastery, quiz history, and study time.
- **100% Offline:** All notes, vector diagrams, flashcards, and quizzes work without an internet connection.

## Architecture

```
app/src/main/
├── assets/content/          # Modular JSON curriculum files (decoupled from UI)
│   ├── chapters.json
│   ├── ch05_life_processes.json
│   ├── ch06_control_coordination.json
│   ├── ch07_reproduction.json
│   ├── ch08_heredity.json
│   ├── ch13_our_environment.json
│   ├── flashcards.json
│   └── exam_booster.json
└── java/com/biosprint/app/
    ├── data/                # Models, SQLiteOpenHelper database, Repository
    └── ui/                  # Theme, reusable components, Compose Canvas diagrams, screens, ViewModel
```

## Build & Run

1. Open the repository root in **Android Studio**.
2. Sync Gradle (`AGP 8.7.3`, `Kotlin 2.0.21`, `JDK 17`).
3. Run on an Android emulator or device (`minSdk 24`, `targetSdk 35`).
