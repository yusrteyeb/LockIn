# LockIn: Architecture

> *Plan your day, lock in, get better.*
> An Android app for students, written in Java with XML layouts. It talks to a Spring Boot REST API that stores its data in MySQL.

---

## 1. Scope (mini project: clean, working, nothing extra)

| # | Feature (from the project brief) | What we build |
|---|---|---|
| 1 | **Gestion du planning** | Planning events (Course / Revision / Exam) with a date, a start and end time and a place. The list is grouped by day. |
| 2 | **Gestion des tâches** | Tasks with a priority, a due date, a status and an estimated number of pomodoros. Each task can belong to a subject. |
| 3 | **Mode Focus** | A Pomodoro timer (Focus 25 / Short break 5 / Long break 15) with rounds and auto-start. Each finished session is linked to a task. |
| 4 | **Statistiques** | Day/Week/Month: rounds done vs goal, total focus time, a bar chart breakdown, completed tasks. The stats can be filtered by subject. |
| 5 | **Distractions** | If the user leaves the app during a focus session (`onStop` while the timer is running), the app counts a distraction and posts an alert: "Come back, your session is still running". |
| 6 | **Rappels & notifications** | Reminders before planning events and task due dates, plus a notification when a focus or break timer ends. They use `AlarmManager`, a `BroadcastReceiver` and a `NotificationChannel`. |

Out of scope: social features, offline sync, reading which other apps are open (that needs the special `PACKAGE_USAGE_STATS` permission), the iOS and web versions.

---

## 2. Global view

```
┌──────────────────────────┐        HTTP / JSON         ┌───────────────────────────┐        JPA        ┌─────────┐
│  Android app (Java/XML)  │  ───────────────────────►  │  Spring Boot REST API     │  ─────────────►   │  MySQL  │
│  Activities + Retrofit   │  Authorization: Bearer <t> │  Controller→Service→Repo  │                   │ lockin  │
└──────────────────────────┘  ◄───────────────────────  └───────────────────────────┘  ◄─────────────    └─────────┘
          │                                                                                                
          └── local only: SharedPreferences (token, Pomodoro settings, running timer state),                
              AlarmManager + Notifications                                                                   
```

* The emulator reaches the backend at `http://10.0.2.2:8080/`. On a physical phone, use the PC's LAN IP instead.
* **Auth (kept simple on purpose):** on register or login the server creates a random token (UUID) and stores it in the user row. The app saves the token in SharedPreferences and sends it with every call. A Spring `HandlerInterceptor` resolves the token to the current user. Passwords are hashed with BCrypt (only the `spring-security-crypto` library, not the whole Spring Security).

---

## 3. Repository layout

```
yusur pro/
├── docs/
│   ├── ARCHITECTURE.md        ← this file
│   └── TICKETS.md             ← the backlog, in order
├── lockin-backend/            ← Spring Boot (Maven, Java 17)
└── lockin-android/            ← Android Studio project (Java, XML)
```

---

## 4. Backend: `lockin-backend`

**Stack:** Spring Boot 4.2, Java 17, Maven, Spring Web, Spring Data JPA, Validation, MySQL Driver, spring-security-crypto. No Lombok, so the code compiles in any IDE without a plugin. DTOs are Java `record`s.

### 4.1 Packages (layered)

```
com.lockin.api
├── LockinApiApplication.java
├── config/
│   ├── WebConfig.java               // registers AuthInterceptor on /api/** except /api/auth/**
│   └── AuthInterceptor.java         // Bearer token → request attribute "currentUserId"
├── auth/
│   ├── AuthController.java          // POST /api/auth/register, /login, /logout ; GET /api/auth/me
│   ├── AuthService.java
│   └── dto/ RegisterRequest, LoginRequest, AuthResponse, UserDto
├── user/        User.java, UserRepository.java
├── subject/     Subject.java, SubjectRepository, SubjectService, SubjectController, dto/
├── task/        Task.java, Priority.java, TaskStatus.java, TaskRepository, TaskService, TaskController, dto/
├── planning/    PlanningEvent.java, EventType.java, PlanningEventRepository, PlanningService, PlanningController, dto/
├── focus/       FocusSession.java, SessionType.java, FocusSessionRepository, FocusService, FocusController, dto/
├── stats/       StatsRange.java (DAY/WEEK/MONTH buckets), StatsService.java, StatsController.java,
│                dto/ StatsResponse, BreakdownItem, OverviewResponse, SubjectProgress
└── common/
    ├── NotFoundException.java, BadRequestException.java, UnauthorizedException.java, ErrorResponse.java
    └── GlobalExceptionHandler.java  // @RestControllerAdvice → {"error": "..."} + correct HTTP status
```

The code is packaged **by feature**, and each feature package contains the layers *Controller → Service → Repository → Entity*. Controllers only handle HTTP. Business rules live in the services. Entities never leave the service: they are mapped to DTOs first.

### 4.2 Data model (MySQL, tables generated by JPA `ddl-auto=update`)

```
users            (id PK, full_name, email UNIQUE, password_hash, api_token UNIQUE, created_at)
subjects         (id PK, user_id FK, name, color_hex)
tasks            (id PK, user_id FK, subject_id FK NULL, title, description, priority ENUM(LOW,MEDIUM,HIGH),
                  due_date DATE NULL, status ENUM(TODO,IN_PROGRESS,DONE), estimated_pomodoros INT,
                  completed_pomodoros INT, created_at, completed_at NULL)
planning_events  (id PK, user_id FK, subject_id FK NULL, title, type ENUM(COURSE,REVISION,EXAM),
                  event_date DATE, start_time TIME, end_time TIME, location NULL, reminder_minutes INT)
focus_sessions   (id PK, user_id FK, task_id FK NULL, type ENUM(FOCUS,SHORT_BREAK,LONG_BREAK),
                  planned_minutes INT, actual_seconds INT, completed BOOL, distractions INT,
                  started_at DATETIME, ended_at DATETIME)
```

How the design maps onto this model:
* "Projects" on Home → **subjects** (Maths, Java…).
* "Recent" → recent **tasks**. "3/4 Completed" = `completed_pomodoros / estimated_pomodoros`.
* "Weekly progress" ring → for the 3 subjects with the most tasks: tasks done this week / (open tasks + tasks done this week).
* Stats "Rounds 16/20" → completed FOCUS sessions / (daily goal × days in the range). The daily goal is a local setting.

### 4.3 REST API (all JSON, every route except `/api/auth/*` needs `Authorization: Bearer <token>`)

| Method | Route | Purpose |
|---|---|---|
| POST | `/api/auth/register` | `{fullName,email,password}` → `{token,user}` |
| POST | `/api/auth/login` | `{email,password}` → `{token,user}` |
| POST | `/api/auth/logout` | clears the token |
| GET | `/api/auth/me` | current user |
| GET/POST | `/api/subjects` | list / create |
| PUT/DELETE | `/api/subjects/{id}` | update / delete |
| GET | `/api/tasks?status=&subjectId=` | list (filters optional), sorted by due date then priority |
| POST | `/api/tasks` | create |
| GET/PUT/DELETE | `/api/tasks/{id}` | read / update / delete |
| PATCH | `/api/tasks/{id}/status` | `{status}` quick toggle (sets/clears `completed_at`) |
| GET | `/api/events?from=YYYY-MM-DD&to=YYYY-MM-DD` | planning for a date range |
| POST | `/api/events` | create |
| PUT/DELETE | `/api/events/{id}` | update / delete |
| POST | `/api/sessions` | record a finished or abandoned session. A completed FOCUS session with a `taskId` increments `completed_pomodoros` (and moves TODO → IN_PROGRESS) |
| GET | `/api/sessions?from=&to=` | history |
| GET | `/api/stats?range=DAY\|WEEK\|MONTH&subjectId=` | `{range, from, to, days, focusRounds, focusMinutes, tasksCompleted, distractions, breakdown:[{label, minutes}]}` |
| GET | `/api/stats/overview` | Home data: `{subjectsProgress:[{subjectId,name,colorHex,doneTasks,totalTasks,percent}], todayFocusRounds, todayFocusMinutes}` |

Ranges are the current day, week (Mon→Sun) and calendar month. Breakdown buckets: DAY → 6 blocks of 4 h (`00h`…`20h`), WEEK → `MON`…`SUN`, MONTH → `W1`…`W5`. The labels are codes that the app translates.

JSON formats: date `yyyy-MM-dd`, time `HH:mm`, date-time `yyyy-MM-dd'T'HH:mm:ss` (seconds always present).

Errors: `400` validation (with a field message), `401` missing or invalid token, `404` not found or not owned by the user. A user can never read another user's rows, because every repository query filters by `user`.

### 4.4 Configuration

`application.properties` holds the datasource `jdbc:mysql://localhost:3306/lockin?createDatabaseIfNotExist=true`, `spring.jpa.hibernate.ddl-auto=update` and `server.port=8080`. The DB credentials default to `root` with an empty password and can be overridden with the `DB_USER` / `DB_PASSWORD` environment variables. Tests (`mvnw test`) run on in-memory H2.

---

## 5. Android app: `lockin-android`

**Stack:** Java, XML layouts, `minSdk 24`, `targetSdk` = latest, AppCompat + Material Components (Material 3), RecyclerView, ConstraintLayout/LinearLayout, Retrofit 2 + Gson.

It follows what the course covers:
* **Activities with Intents** for navigation (no fragments and no Navigation component).
* **Lifecycle callbacks** do real work: the focus timer restores itself in `onResume`, and distractions are detected in `onStop`.
* **Resources externalised**: `strings.xml` in **fr (default) / en / ar**, plus `colors.xml`, `dimens.xml` and `themes.xml`. `supportsRtl="true"` is set for Arabic.
* **Toasts and dialogs** for feedback, and `DatePickerDialog` / `TimePickerDialog` for planning.

### 5.1 Packages

```
com.lockin.app
├── LockInApp.java                       // Application: creates notification channels
├── data/
│   ├── model/        User, AuthResponse, Subject, Task, PlanningEvent, FocusSession, Stats, BreakdownItem, Overview …
│   ├── remote/       ApiClient (Retrofit singleton), LockInApi (interface), AuthInterceptor (adds token), LocalNetwork,
│   │                 ApiCallback<T> (wraps Retrofit Callback: onSuccess / onError(message), handles 401 → logout)
│   └── local/        SessionManager (token + user, SharedPreferences),
│                     SettingsManager (durations, rounds/cycle, auto-start, daily goal),
│                     TimerStateStore (running timer: type, endAtMillis, taskId, round, distractions)
├── ui/
│   ├── base/         BaseActivity (edge-to-edge insets, login guard, top bar),
│   │                 BaseNavActivity (bottom bar, highlights the current tab, starts the other tabs with
│   │                 Intent + FLAG_ACTIVITY_REORDER_TO_FRONT, no animation)
│   ├── auth/         LoginActivity, RegisterActivity
│   ├── home/         HomeActivity, SubjectChipAdapter
│   ├── tasks/        TaskListActivity, TaskAdapter (shared with Home), TaskActions, TaskFormActivity (add/edit)
│   ├── subjects/     SubjectFormDialog (name + colour picker, edit/delete menu), SubjectSpinner
│   ├── planning/     PlanningActivity (week strip + day list), EventAdapter, EventFormActivity
│   ├── focus/        FocusActivity, PomodoroEngine (pure logic, unit-tested), SettingsDialog
│   ├── stats/        StatisticsActivity
│   └── widget/       RingProgressView (custom View: gradient arc), MultiRingView (3 rings, Home),
│                     BarChartView (custom View: rounded gradient bars + labels), SegmentedControl
├── notification/
│   ├── NotificationHelper   // channels "reminders", "focus"; builds notifications
│   ├── ReminderScheduler    // schedules or cancels alarms for events, tasks and the focus end
│   └── ReminderReceiver     // BroadcastReceiver: shows the notification
└── util/             DateUtils, Validators, ColorUtils, Labels (enum → translated text / colour)
```

### 5.2 Screens and navigation

```
LoginActivity ⇄ RegisterActivity
      │ (token saved)
      ▼
┌──────── Bottom bar: Home · Planning · Focus · Statistics ────────┐
│ HomeActivity        → TaskListActivity → TaskFormActivity       │
│                     → SubjectFormDialog                          │
│                     → (tap subject) StatisticsActivity(subjectId)│
│ PlanningActivity    → EventFormActivity                          │
│ FocusActivity       (task picker spinner)                        │
│ StatisticsActivity  (Day / Week / Month toggle)                  │
└──────────────────────────────────────────────────────────────────┘
```

The app starts on `LoginActivity`. If a token is already saved, it goes straight to Home.

### 5.3 Focus mode: how it keeps working across the lifecycle

1. **Start:** compute `endAt = now + duration`, save it in `TimerStateStore`, schedule an alarm at `endAt` (`ReminderScheduler`) and start a `CountDownTimer` for the UI.
2. **`onResume`:** read `TimerStateStore`. If a session is running, recompute the remaining time from `endAt` and restart the UI timer. The timer survives rotation, the app going to the background and even the process being killed.
3. **`onStop` while running** (the user left the app and the activity isn't finishing): `distractions++` and post the alert "Session in progress, come back to LockIn".
4. **Finish** (the timer reaches 0 or the alarm fires): `POST /api/sessions` (completed=true). `PomodoroEngine` then picks the next phase (after 4 focus rounds → long break, otherwise a short break). If auto-start is on, the next phase starts right away.
5. **Quit:** `POST /api/sessions` (completed=false, actual time spent), clear the state and cancel the alarm.

### 5.4 Design system (from the mock-up)

| Token (`colors.xml`) | Value | Use |
|---|---|---|
| `bg_main` | `#1F2025` | window background |
| `bg_card` | `#2A2B31` | cards, bottom bar |
| `bg_card_alt` | `#33343B` | inputs, chips |
| `accent_cyan` | `#4DF0E0` | gradient start, active tab |
| `accent_blue` | `#56C8FF` | gradient end |
| `accent_indigo` | `#4F7CF7` | subject colour 1 |
| `accent_green` | `#7CF0B4` | subject colour 2 |
| `text_primary` | `#FFFFFF` | titles |
| `text_secondary` | `#8E8F98` | subtitles, hints |
| `danger` | `#FF6B6B` | high priority, errors |

`dimens.xml` defines `text_title 28sp`, `text_timer 56sp`, `text_subtitle 18sp`, `text_body 15sp`, `text_small 12sp`, `text_button 18sp`, `radius_card 24dp`, `radius_button 32dp`, `spacing_s 8dp`, `spacing_m 16dp`, `spacing_l 24dp`.

Drawables:
* `bg_card.xml` (rounded rect)
* `bg_gradient_button.xml` (cyan→blue gradient)
* `bg_outline_button.xml`
* `bg_segment.xml` / `bg_segment_selected.xml` (Focus / Short / Long and Day / Week / Month toggles)
* vector icons (home, planning, clock, chart, plus, check, back)

Theme: `Theme.Material3.Dark.NoActionBar`, with the status bar colour set to `bg_main`.

### 5.5 Permissions (AndroidManifest)

| Permission | Why |
|---|---|
| `INTERNET` | calls to the backend |
| `ACCESS_LOCAL_NETWORK` (runtime, Android 17+) | Android 17 silently drops connections to private addresses (`10.0.2.2`, `192.168.x.x`) without it. It is asked on Login and on Home, and shown to the user as "Nearby devices". |
| `POST_NOTIFICATIONS` (runtime, Android 13+) | reminders, distraction alerts, timer end |
| `USE_EXACT_ALARM` + `SCHEDULE_EXACT_ALARM` (up to API 32) | reminders on time (inexact alarms can be up to 1 h late) |

Plain HTTP is allowed only for `10.0.2.2` / `localhost` (and the LAN IP you add) through `network_security_config.xml`.

---

## 6. Clean-code rules for the whole project

* No hard-coded strings, colours or sizes in layouts or Java. Everything goes through `@string`, `@color` and `@dimen`.
* No hard-coded data. Every list comes from the API. Settings come from SharedPreferences.
* One responsibility per class. Activities only bind views and call the API: logic such as Pomodoro phases or date maths lives in plain Java classes.
* The base URL is in a single place (`BuildConfig.API_BASE_URL`, set in `build.gradle`).
* Every network call shows a loading state and turns errors into a readable Toast. An expired token sends the user back to Login.
* Backend: validate inputs (`@Valid`, `@NotBlank`, `@Min`), never return entities, and check ownership on every request.
