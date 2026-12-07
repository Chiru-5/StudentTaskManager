# Student Task Manager

Student Task Manager is an Android application built using Kotlin, Jetpack Compose, Material 3, Room Database, and Firebase Authentication. The application helps students organize, prioritize, and track academic assignments, projects, exams, and personal deadlines offline and across user sessions.

---

## Application Screenshots

| Login & Authentication | Home Dashboard |
|---|---|
| <img src="https://raw.githubusercontent.com/Chiru-5/StudentTaskManager/main/docs/screenshots/01_login_screen.png" width="320" /> | <img src="https://raw.githubusercontent.com/Chiru-5/StudentTaskManager/main/docs/screenshots/02_home_dashboard.png" width="320" /> |

| Tasks List & Filters | Create Task Form |
|---|---|
| <img src="https://raw.githubusercontent.com/Chiru-5/StudentTaskManager/main/docs/screenshots/03_tasks_list.png" width="320" /> | <img src="https://raw.githubusercontent.com/Chiru-5/StudentTaskManager/main/docs/screenshots/04_add_task_form.png" width="320" /> |

| Student Profile & Stats |
|---|
| <img src="https://raw.githubusercontent.com/Chiru-5/StudentTaskManager/main/docs/screenshots/05_student_profile.png" width="320" /> |

---

## Architecture Diagram

The application follows the Model-View-ViewModel (MVVM) architecture pattern with Clean Architecture principles:

```mermaid
graph TD
    subgraph UI Layer
        UI[Jetpack Compose Screens]
        NAV[Navigation Compose]
    end

    subgraph ViewModel Layer
        VM[TaskViewModel]
        AVM[AuthViewModel]
    end

    subgraph Repository Layer
        TR[TaskRepository]
        AR[AuthRepository]
    end

    subgraph Data Layer
        ROOM[(Room Database / SQLite)]
        FA[Firebase Authentication]
    end

    UI --> NAV
    UI -->|Observes StateFlow| VM
    UI -->|Observes AuthState| AVM
    VM -->|Executes Coroutines| TR
    AVM -->|Executes Auth Operations| AR
    TR -->|DAO Queries| ROOM
    AR -->|Firebase SDK| FA
```

---

## Data Flow Architecture

The data flow uses Unidirectional Data Flow (UDF):

```mermaid
sequenceDiagram
    autonumber
    actor Student as Student User
    participant UI as Jetpack Compose Screen
    participant VM as TaskViewModel
    participant Rep as TaskRepository
    participant DB as Room Database (SQLite)

    Student->>UI: Interacts with UI (e.g., Creates Task)
    UI->>VM: Triggers ViewModel event (addTask)
    VM->>Rep: Calls Repository insert function
    Rep->>DB: Executes Room DAO SQL Query
    DB-->>Rep: Emits updated Flow data stream
    Rep-->>VM: Emits updated domain models
    VM-->>UI: Updates StateFlow UI state
    UI-->>Student: Re-composes UI with updated state
```

---

## User Workflow Diagram

```mermaid
flowchart TD
    Start([App Launch]) --> CheckAuth{Is User Authenticated?}
    CheckAuth -- No --> Login[Login / Sign Up Screen]
    Login -->|Enter Credentials| Authenticate{Firebase Auth Success?}
    Authenticate -- No --> Error[Show Error Message]
    Error --> Login
    Authenticate -- Yes --> Home[Home Dashboard]
    CheckAuth -- Yes --> Home

    Home --> NavChoice{User Navigation}
    NavChoice -->|View Tasks| TasksList[Tasks Management Screen]
    NavChoice -->|Add Task| AddTask[Create Task Screen]
    NavChoice -->|Calendar| Calendar[Calendar / Deadlines Screen]
    NavChoice -->|Profile| Profile[Student Profile Screen]

    AddTask -->|Submit Valid Form| SaveDB[(Save to Room Database)]
    SaveDB --> TasksList
    TasksList -->|Select Task| Details[Task Details Screen]
    Details -->|Edit| EditTask[Edit Task Screen]
    Details -->|Delete| DeleteDialog[Delete Confirmation]
    Profile -->|Sign Out| SignOut[Clear Auth Session]
    SignOut --> Login
```

---

## Entity Relationship & Database Schema

The database table `tasks` stores student task records and is scoped by `userId`:

```sql
CREATE TABLE tasks (
    id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
    userId TEXT NOT NULL,
    title TEXT NOT NULL,
    description TEXT NOT NULL,
    subject TEXT NOT NULL,
    category TEXT NOT NULL,
    priority TEXT NOT NULL,
    dueDate INTEGER NOT NULL,
    dueTime TEXT NOT NULL,
    isCompleted INTEGER NOT NULL,
    createdAt INTEGER NOT NULL
);
```

### Entity Fields Description

| Field Name | Type | Key / Constraint | Description |
|---|---|---|---|
| `id` | INTEGER | Primary Key (Auto-increment) | Unique task record identifier |
| `userId` | TEXT | Foreign Scope Key | Scopes task record to the authenticated student |
| `title` | TEXT | Required | Title of the academic task |
| `description` | TEXT | Optional | Additional notes, guidelines, or instructions |
| `subject` | TEXT | Required | Subject or course name |
| `category` | TEXT | Required | Assignment, Project, Exam, or Personal |
| `priority` | TEXT | Required | Low, Medium, or High |
| `dueDate` | INTEGER | Required | Due date timestamp in milliseconds |
| `dueTime` | TEXT | Required | Formatted due time string (e.g., 17:00) |
| `isCompleted` | INTEGER | Required (Boolean: 0/1) | Completion status of the task |
| `createdAt` | INTEGER | Required | Creation timestamp in milliseconds |

---

## Tech Stack & Libraries

- Language: Kotlin
- UI Framework: Jetpack Compose, Material 3
- Architecture: MVVM (Model-View-ViewModel), Unidirectional Data Flow
- Navigation: Navigation Compose
- Local Storage: Room Database, KSP (Kotlin Symbol Processing)
- Remote Auth: Firebase Authentication (Email/Password, Anonymous)
- Concurrency: Kotlin Coroutines, Flow, StateFlow
- Unit Testing: JUnit 4

---

## Getting Started & Build Instructions

1. Clone the repository:
   ```bash
   git clone https://github.com/Chiru-5/StudentTaskManager.git
   ```
2. Open the project in Android Studio.
3. Sync Gradle dependencies:
   ```bash
   ./gradlew build
   ```
4. Run the application on an Android Emulator or physical device (Minimum SDK: API 26 / Android 8.0).
