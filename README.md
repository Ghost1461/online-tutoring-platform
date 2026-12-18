# Online Tutoring Platform

A console-based Java application for managing an online course catalog, instructors, students, and enrollment workflows. Developed as a group project for Object-Oriented Programming at Dokuz Eylül University in June 2025.

This educational application demonstrates object-oriented modeling, role-specific behavior, layered architecture, and CSV-backed persistence without external dependencies.

## Features

| Role    | Capabilities                                                                                                         |
| ------- | -------------------------------------------------------------------------------------------------------------------- |
| Visitor | Browse and search courses; register or sign in                                                                       |
| Student | Search courses, manage a cart, simulate purchases, access purchased courses, simulate video viewing and rate courses |
| Teacher | Create courses, manage associated video metadata, list and remove courses or videos                                  |
| Manager | View user information, remove users and courses                                                                      |

The application models course purchases and video playback in the terminal. It does not process real payments, host videos, or stream media.

## Architecture

```mermaid
flowchart TD
    A[CLI Main] --> B[CLI Controller]
    B --> C[Controller Factory]
    C --> D[Role-specific controllers]
    D --> E[Service interfaces and implementations]
    E --> F[Repository interfaces]
    F --> G[CSV-backed repositories]
    E --> H[Domain models]
    G --> I[Local CSV files]
```

### Object-oriented concepts

- **Encapsulation:** domain entities hold state and expose methods for controlled access.
- **Inheritance and polymorphism:** abstract `User` and concrete visitor, student, teacher and manager classes.
- **Abstraction:** service and repository interfaces define contracts for implementations.
- **Factory pattern:** the controller factory selects the controller corresponding to the user's role.
- **Repository pattern:** storage details are separated from service logic.
- **Constructor injection:** controllers and services receive their dependencies through constructors.

## Getting started

Requirements: JDK 21 (tested with Java 21). Python 3 is required only for the regression test.

From the repository root, compile and run:

### Linux / macOS / WSL

```bash
mkdir -p out
javac -encoding UTF-8 -d out $(find src -name '*.java')
java -cp out CLI.Main
```

### Windows PowerShell

```powershell
$files = Get-ChildItem -Path src -Recurse -Filter *.java | ForEach-Object { $_.FullName }
javac -encoding UTF-8 -d out $files
java -cp out CLI.Main
```

### Example workflow

1. Register as a teacher using fictional information.
2. Create a course and optionally add video metadata.
3. Log out and register as a student.
4. Search for a course and add it to the cart.
5. Confirm a simulated purchase and open the purchased courses menu.
6. Exit and reopen the application to check persisted records.

The original email validator accepts selected email provider domains. Use fictional demo addresses and a unique throwaway password rather than real personal credentials.

## Data storage

The original assignment's five empty, header-only CSV tables are included in `data/`, with normalized UTF-8 encoding and line endings. They are copied to `runtime-data/` on first launch. The latter directory is ignored by Git and contains locally created accounts, courses and videos.

| File             | Contents                                           |
| ---------------- | -------------------------------------------------- |
| StudentInfo.csv  | Student account, cart and purchased course records |
| TeachersInfo.csv | Teacher account and course associations            |
| ManagerInfo.csv  | Manager accounts                                   |
| Courses.csv      | Course metadata and ratings                        |
| Videos.csv       | Video metadata and associated course IDs           |

An older duplicate dataset containing account records was excluded for privacy. Account passwords created in the revised application are stored as salted PBKDF2 verifiers. Existing plaintext accounts from the original implementation are not migrated.

## Tests

After compiling, run:

```bash
python tests/test_cli.py out
```

The integration test creates temporary local data and exercises visitor search, teacher registration, two course creations (including video metadata), student registration, two simulated purchases, login after restart, persistence, invalid credentials, teacher and manager login, and password verifier storage.

## Repository structure

```text
online-tutoring-platform/
├── src/
│   ├── CLI/          # Entry point, factory and role controllers
│   ├── model/        # User, course, cart and video domain models
│   ├── repository/   # Interfaces and CSV implementations
│   ├── service/      # Business logic and service interfaces
│   └── util/         # Validation, ID generation and password hashing
├── data/            # Empty original CSV schemas
├── tests/           # CLI integration test
├── .gitignore
└── README.md
```

## Limitations

- Educational single-process CLI, not a web service or a production learning-management system.
- Manager self-registration is retained from the assignment for demonstration; a real deployment would require privileged account provisioning and stronger authorization checks.
- CSV storage is not transactional and does not support arbitrary quoted fields or concurrent writes. Avoid commas, slashes, and line breaks in free-text input.
- Playback is a timer simulation, not actual streaming. Purchases do not involve money or payment data.
- Rating, video playback, and destructive management workflows have not been exhaustively tested.

## Authors

- Ayla Shamsi
- Taha Buğra Küçükenez
