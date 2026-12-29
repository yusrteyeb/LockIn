# LockIn: Ticket backlog

Do the tickets in order: each one depends on the ones before it. Every ticket lists the **files** it creates and a **Done when** check.
Legend: `ENV` = environment, `BE` = backend, `AND` = Android, `RUN` = run and test.

> **Status (2026-12-08): all tickets done.** The backend passes its API flow test (H2) and runs on MySQL 8.4. The Android app builds with 0 lint errors, passes its unit tests, and RUN-03 was checked on the API 37 emulator: register/login, subjects, tasks, planning, focus round + distraction alert, statistics, rotation, French/English/Arabic (RTL), and logout/login.

---

## Phase 0: Environment

### ENV-01 · Install the tools
* Android Studio (latest) with SDK Platform 34+ and an emulator (Pixel, API 34).
* JDK 17 for the backend (Android Studio bundles its own JDK for Gradle).
* MySQL 8 (or XAMPP/WAMP MySQL) running on `localhost:3306`.
* An IDE for the backend: IntelliJ IDEA Community or VS Code with the Java pack.
* **Done when:** `java -version` shows 17+, `mysql -u root -p` connects, and the emulator boots.

### ENV-02 · Create the backend skeleton
* Generate it with start.spring.io: Maven, Java 17, Spring Boot 4.2.0, group `com.lockin`, artifact `api`, package `com.lockin.api`, dependencies **Spring Web, Spring Data JPA, Validation, MySQL Driver**. Add `spring-security-crypto` to `pom.xml` by hand.
* Folder: `lockin-backend/`
* **Done when:** `mvnw spring-boot:run` starts. It fails on the datasource until BE-01, which is expected.

### ENV-03 · Create the Android project
* Android Studio → New Project → **Empty Views Activity**, Name `LockIn`, package `com.lockin.app`, **Language Java**, Minimum SDK **API 24**, save it in `yusur pro/lockin-android`.
* **Done when:** the template "Hello World" runs on the emulator.

---

## Phase 1: Backend (`lockin-backend`)

### BE-01 · Configuration and database
* Files: `src/main/resources/application.properties`
* Datasource `lockin` (`createDatabaseIfNotExist=true`), `ddl-auto=update`, `show-sql=false`, Jackson date formats, timezone.
* **Done when:** the app starts and the `lockin` database exists in MySQL.

### BE-02 · Entities and enums
* Files: `user/User.java`, `subject/Subject.java`, `task/Task.java`, `task/Priority.java`, `task/TaskStatus.java`, `planning/PlanningEvent.java`, `planning/EventType.java`, `focus/FocusSession.java`, `focus/SessionType.java`
* **Done when:** on startup Hibernate creates the 5 tables described in ARCHITECTURE §4.2.

### BE-03 · Repositories
* Files: `UserRepository`, `SubjectRepository`, `TaskRepository`, `PlanningEventRepository`, `FocusSessionRepository`
* Every query is scoped by user (`findByIdAndUser`, `findAllByUserOrderBy…`), plus date-range queries for events and sessions.
* **Done when:** the project compiles.

### BE-04 · Errors and common helpers
* Files: `common/NotFoundException.java`, `common/BadRequestException.java`, `common/UnauthorizedException.java`, `common/ErrorResponse.java`, `common/GlobalExceptionHandler.java`
* **Done when:** an unknown id returns `404 {"error":"…"}` and an invalid body returns `400` with the field message.

### BE-05 · Authentication
* Files: `auth/AuthController.java`, `auth/AuthService.java`, `auth/dto/*`, `config/AuthInterceptor.java`, `config/WebConfig.java`
* Register (unique email, BCrypt hash), login (password check, new UUID token), `GET /me`. The interceptor returns `401` when the token is missing or wrong.
* **Done when:** register → login → `/me` with the token works (Postman/curl), and `/me` without a token gives `401`.

### BE-06 · Subjects API
* Files: `subject/SubjectService.java`, `subject/SubjectController.java`, `subject/dto/SubjectRequest.java`, `subject/dto/SubjectDto.java`
* **Done when:** CRUD works, and user B gets `404` on user A's subject.

### BE-07 · Tasks API
* Files: `task/TaskService.java`, `task/TaskController.java`, `task/dto/TaskRequest.java`, `task/dto/TaskDto.java`, `task/dto/StatusRequest.java`
* Filters `status` and `subjectId`. `PATCH /status` sets or clears `completedAt`.
* **Done when:** create / list / filter / update / delete / status toggle all work.

### BE-08 · Planning API
* Files: `planning/PlanningService.java`, `planning/PlanningController.java`, `planning/dto/EventRequest.java`, `planning/dto/EventDto.java`
* Rule: `endTime` must be after `startTime`, otherwise `400`.
* **Done when:** `GET /api/events?from=&to=` returns only that range, sorted by date and time.

### BE-09 · Focus sessions API
* Files: `focus/FocusService.java`, `focus/FocusController.java`, `focus/dto/SessionRequest.java`, `focus/dto/SessionDto.java`
* A completed FOCUS session with a `taskId` increments `completedPomodoros` and moves TODO → IN_PROGRESS.
* **Done when:** after posting a session, the linked task shows the incremented count.

### BE-10 · Statistics API
* Files: `stats/StatsRange.java`, `stats/StatsService.java`, `stats/StatsController.java`, `stats/dto/StatsResponse.java`, `stats/dto/BreakdownItem.java`, `stats/dto/OverviewResponse.java`, `stats/dto/SubjectProgress.java`
* Range DAY/WEEK/MONTH with an optional `subjectId`, and the bucketed breakdown. The overview returns the top 3 subjects' completion %.
* **Done when:** the numbers match the sessions and tasks you inserted by hand.

### BE-11 · Backend smoke test
* Files: `lockin-backend/api-tests.http` (manual requests), `src/test/java/com/lockin/api/ApiFlowTest.java` (automated flow on H2), `README.md`
* **Done when:** the whole flow runs top to bottom without errors.

---

## Phase 2: Android foundation (`lockin-android`)

### AND-01 · Gradle, manifest and network config
* Files: `app/build.gradle(.kts)` (Retrofit, Gson converter, Material, RecyclerView, `buildConfigField API_BASE_URL`), `AndroidManifest.xml` (permissions, activities, receiver, `LockInApp`), `res/xml/network_security_config.xml`
* **Done when:** Gradle sync succeeds and `BuildConfig.API_BASE_URL` resolves.

### AND-02 · Resources: colours, dimensions, theme
* Files: `res/values/colors.xml`, `res/values/dimens.xml`, `res/values/themes.xml` (and remove the `values-night` override)
* **Done when:** an empty screen shows the dark `bg_main` background and no default purple remains.

### AND-03 · Resources: strings in 3 languages
* Files: `res/values/strings.xml` (fr, default), `res/values-en/strings.xml`, `res/values-ar/strings.xml`
* Every title, label, hint, button, error message and notification text.
* **Done when:** all three files have the same keys (Android Studio's Translations Editor shows no gaps).

### AND-04 · Drawables and icons
* Files: `res/drawable/bg_card.xml`, `bg_input.xml`, `bg_gradient_button.xml`, `bg_outline_button.xml`, `bg_segment.xml`, `bg_segment_selected.xml`, `bg_chip.xml`, `ic_home.xml`, `ic_planning.xml`, `ic_focus.xml`, `ic_stats.xml`, `ic_add.xml`, `ic_check.xml`, `ic_back.xml`, `ic_book.xml`, `ic_logout.xml`, `bottom_nav_color.xml` (color selector)
* **Done when:** the layout preview shows the styled shapes.

### AND-05 · Data layer: models and local storage
* Files: `data/model/*.java`, `data/local/SessionManager.java`, `data/local/SettingsManager.java`, `data/local/TimerStateStore.java`
* **Done when:** it compiles, and the model field names match the backend DTO JSON.

### AND-06 · Data layer: Retrofit
* Files: `data/remote/ApiClient.java`, `data/remote/LockInApi.java`, `data/remote/AuthInterceptor.java`, `data/remote/ApiCallback.java`
* `ApiCallback` turns HTTP and network errors into a readable message. On a `401` it clears the session and opens Login.
* **Done when:** a test call to `/api/auth/login` from the emulator reaches the backend.

### AND-07 · Custom views
* Files: `ui/widget/RingProgressView.java`, `ui/widget/MultiRingView.java`, `ui/widget/BarChartView.java`, `res/values/attrs.xml`
* **Done when:** the views render in a test layout with sample values set from Java.

### AND-08 · Base navigation
* Files: `ui/base/BaseNavActivity.java`, `res/layout/view_bottom_nav.xml`
* 4 tabs (Home, Planning, Focus, Statistics). The active tab is cyan and bold.
* **Done when:** you can switch between the tabs without stacking duplicate activities.

### AND-09 · Utilities and application class
* Files: `util/DateUtils.java`, `util/Validators.java`, `LockInApp.java`, `notification/NotificationHelper.java` (channels only for now)
* **Done when:** the app launches and the channels appear in the system app settings.

---

## Phase 3: Android features

### AND-10 · Login and Register
* Files: `ui/auth/LoginActivity.java`, `ui/auth/RegisterActivity.java`, `res/layout/activity_login.xml`, `res/layout/activity_register.xml`
* Input validation (email format, password ≥ 6, names letters only). Shows a loading state.
* **Done when:** register → auto-login → Home works, and restarting the app skips Login while the token is valid.

### AND-11 · Home screen
* Files: `ui/home/HomeActivity.java`, `ui/home/SubjectChipAdapter.java`, `ui/home/RecentTaskAdapter.java`, `res/layout/activity_home.xml`, `item_subject_chip.xml`, `item_recent_task.xml`
* Welcome + user name, weekly progress (MultiRingView + legend from `/stats/overview`), horizontal subjects list with a "+" chip, recent tasks with "x/y completed" and a check toggle, logout.
* **Done when:** everything on the screen comes from the API, and toggling a task updates it.

### AND-12 · Subjects
* Files: `ui/subjects/SubjectFormDialog.java`, `res/layout/dialog_subject.xml`
* Name + choice among 6 colours. Long-press a chip → edit or delete.
* **Done when:** a new subject appears on Home without restarting the app.

### AND-13 · Tasks: list and form
* Files: `ui/tasks/TaskListActivity.java`, `ui/tasks/TaskAdapter.java`, `ui/tasks/TaskFormActivity.java`, `res/layout/activity_task_list.xml`, `item_task.xml`, `activity_task_form.xml`
* Filter tabs All / To do / In progress / Done. The form has a title, description, subject `Spinner`, priority `RadioGroup`, due date `DatePickerDialog` and estimated pomodoros (1–10). Edit and delete with a confirmation dialog.
* **Done when:** CRUD works, the filters work and the empty state is shown.

### AND-14 · Planning
* Files: `ui/planning/PlanningActivity.java`, `ui/planning/EventAdapter.java`, `ui/planning/EventFormActivity.java`, `res/layout/activity_planning.xml`, `item_event.xml`, `activity_event_form.xml`
* A week strip (prev/next) loads `/events?from&to`. Each event shows its type badge (Course / Revision / Exam colours). The form has a type `RadioGroup`, date and time pickers, a place and a reminder `Spinner` (none / 10 / 30 / 60 min).
* **Done when:** events show on the right day, and an end time before the start time is rejected.

### AND-15 · Focus mode (Pomodoro)
* Files: `ui/focus/PomodoroEngine.java`, `ui/focus/FocusActivity.java`, `res/layout/activity_focus.xml`
* Focus / Short / Long segmented control, RingProgressView + mm:ss, Auto-start switch, rounds "x/4", task `Spinner` (TODO and IN_PROGRESS tasks), Start/Stop gradient button, Quit outline button. Follows the lifecycle logic in ARCHITECTURE §5.3.
* **Done when:** the timer keeps the right remaining time after rotation and after going to the home screen and back, and completed sessions are posted.

### AND-16 · Distraction alerts
* Files: update `FocusActivity.java` and `NotificationHelper.java`
* `onStop` while running (and not `isFinishing()` or a rotation) → distraction +1 + "come back" notification. Tapping it reopens FocusActivity. The count is sent with the session.
* **Done when:** leaving the app during focus raises the alert, and the stats count the distraction.

### AND-17 · Reminders and notifications
* Files: `notification/ReminderScheduler.java`, `notification/ReminderReceiver.java`, updates in `EventFormActivity`, `TaskFormActivity`, `FocusActivity`, plus the runtime permission request in `HomeActivity`
* Event reminder (N min before), task reminder (09:00 on the due date), focus or break finished. Editing or deleting an item cancels or reschedules its alarm.
* **Done when:** an event created 2 minutes ahead with a 1-minute reminder fires a notification.

### AND-18 · Statistics
* Files: `ui/stats/StatisticsActivity.java`, `res/layout/activity_statistics.xml`
* Day / Week / Month toggle, title (subject name or "All"), Rounds ring (done / goal), Focus time "8h 0m", BarChartView breakdown, tasks completed and distractions cards. It accepts an optional `subjectId` extra.
* **Done when:** the numbers match BE-10 for the same range.

### AND-19 · Settings (small)
* Files: `ui/focus/SettingsDialog.java`, `res/layout/dialog_settings.xml` (opened from a gear icon on Focus)
* Focus, short and long durations, rounds per cycle, daily goal.
* **Done when:** the changed values are used by the timer and by the stats goal.

### AND-20 · Polish pass
* Loading indicators, empty states, error Toasts, RTL check in Arabic, no hard-coded string left (run Android Studio's *Analyze → Inspect Code → Hardcoded text*).
* **Done when:** the inspection is clean and every screen looks right in fr, en and ar.

---

## Phase 4: Run and test in Android Studio

> ⚠️ **Keep the project out of OneDrive.** OneDrive locks Gradle's freshly written `build/` files and turns some into
> cloud placeholders ("Unable to delete directory…", "not a regular file"). Either move `yusur pro` to e.g. `C:\dev\`,
> or when it happens: stop the build, delete `lockin-android\app\build`, and build again.

### RUN-01 · Start the backend
* Start MySQL: double-click `C:\Users\chedl\tools\mysql\start-mysql.bat` (portable MySQL 8.4, root without password, localhost only). Use `stop-mysql.bat` to stop it.
* `cd lockin-backend` → `mvnw spring-boot:run` (or Run `LockinApiApplication` in the IDE).
* **Done when:** `http://localhost:8080/api/auth/me` returns `401`, which means the server is up.

### RUN-02 · Run the app on the emulator
* Open `lockin-android` in Android Studio → Sync → pick the emulator → ▶ Run.
* On first launch, **allow "Nearby devices"** (that's how Android 17 shows local network access), or the app can't reach the backend. Then allow notifications on Home.
* **Done when:** register, then reach Home.

### RUN-03 · Functional test checklist
- [ ] Create 2 subjects, 3 tasks and 2 planning events.
- [ ] Complete a short focus session (set the focus duration to 1 min in settings), check the task's "x/y completed" and the stats.
- [ ] Leave the app during focus → distraction notification.
- [ ] Event reminder notification arrives on time.
- [ ] Rotate the screen during focus → the timer stays correct.
- [ ] Switch the device language to English, then Arabic (Settings → System → Languages) → the texts adapt and Arabic is RTL.
- [ ] Log out, then log in again → the data is still there (stored in MySQL).

### RUN-04 · Physical phone (optional)
* Put the phone and the PC on the same Wi-Fi, set `API_BASE_URL` to `http://<PC-LAN-IP>:8080/api/` in `app/build.gradle.kts`, add that IP to `network_security_config.xml` and allow port 8080 in the Windows firewall.
* **Done when:** the app works on the phone.
