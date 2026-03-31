# Student Doubt Tracker

A command-line Java application that helps students log, track, and resolve their academic doubts subject-wise — with persistence, filtering, priority management, and summary reports.

---

## The Problem It Solves

Students often encounter doubts during self-study but forget to clarify them later. There is no simple, offline tool to:
- Record a doubt the moment it arises
- Revisit pending doubts before an exam
- Track which subjects need the most attention
- See how many doubts have been resolved over time

This project addresses that gap with a lightweight, persistent CLI application built entirely in Java.

---

## Features

| Feature | Description |
|---|---|
| Add Doubt | Log a doubt with subject, topic, question, and priority |
| View All | See all doubts in a clean tabular format |
| Resolve | Mark a doubt as resolved and add resolution notes |
| Search | Keyword search across subject, topic, and question text |
| Filter | Filter by subject, priority, or status (pending/resolved) |
| Detail View | View full details of a specific doubt by ID |
| Update Priority | Change the priority of any doubt |
| Delete | Remove a doubt permanently |
| Summary Report | See total/pending/resolved counts with subject-wise breakdown |
| Persistence | All data is saved to disk and reloaded automatically |

---

## Project Structure

```
DoubtTracker/
├── src/
│   └── doubttracker/
│       ├── Main.java                   # Entry point, menu loop
│       ├── model/
│       │   └── Doubt.java              # Doubt entity (Serializable)
│       ├── service/
│       │   └── DoubtService.java       # Business logic (CRUD, filter, search)
│       └── util/
│           ├── FileHandler.java        # File I/O using serialization
│           └── DisplayUtil.java        # Formatted console output
├── data/
│   └── doubts.dat                      # Auto-created on first run
└── README.md
```

---

## Java Concepts Used

- **Object-Oriented Programming** — Classes, encapsulation, enums (`Status`, `Priority`)
- **Collections Framework** — `ArrayList`, `LinkedHashMap`, streams with `filter`, `map`, `collect`
- **File I/O & Serialization** — `ObjectInputStream` / `ObjectOutputStream` for persistent storage
- **Java Streams & Lambdas** — Used throughout `DoubtService` for filtering and searching
- **Exception Handling** — Try-catch blocks around I/O and number parsing
- **`java.time` API** — `LocalDateTime` for timestamps, formatted with `DateTimeFormatter`

---

## How to Compile and Run

### Prerequisites
- Java 11 or higher installed
- A terminal / command prompt

### Step 1 — Compile

```bash
# From the DoubtTracker/ directory
mkdir -p out
find src -name "*.java" | xargs javac -d out
```

Or on Windows:

```cmd
mkdir out
javac -d out src\doubttracker\Main.java src\doubttracker\model\Doubt.java src\doubttracker\service\DoubtService.java src\doubttracker\util\FileHandler.java src\doubttracker\util\DisplayUtil.java
```

### Step 2 — Run

```bash
cd out
java doubttracker.Main
```

---

## Example Session

```
  ╔══════════════════════════════════════════════╗
  ║           STUDENT DOUBT TRACKER              ║
  ║    Track, Resolve, and Learn — Every Day     ║
  ╚══════════════════════════════════════════════╝

  ┌─────────────────────────────────┐
  │            MAIN MENU            │
  ├─────────────────────────────────┤
  │  1. Add New Doubt               │
  │  2. View All Doubts             │
  │  3. Resolve a Doubt             │
  ...

  Enter choice: 1

  Enter Subject : Mathematics
  Enter Topic   : Integration
  Enter Question: Why does integration by parts work?
  Enter Priority (1=LOW, 2=MEDIUM, 3=HIGH): 3

  [OK] Doubt #1 added successfully!
```

---

## Data Storage

Doubts are saved in `data/doubts.dat` using Java's built-in object serialization. This file is created automatically on the first run. **Do not manually edit this file.**

To start fresh, simply delete `data/doubts.dat`.

---

## Author

Built as a BYOP (Bring Your Own Project) submission for a Java programming course.
