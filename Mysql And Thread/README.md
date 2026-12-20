# BobFemme — Java Swing Clicker with MySQL and Threads

A desktop clicker game built with **Java Swing**, **JDBC (MySQL/MariaDB)**, and **Java threads**, created as part of the **Object-Oriented Programming (PBO)** course. The assignment combines three areas in one application: a Swing GUI, a persistent database, and background threads that keep the interface responsive while doing database work.

Players must register an account and log in before playing. Every account has its own click count, click power, auto-clicker rate, and notification preferences, all stored in the `HirsyaPBO` database. Clicking the character image earns clicks, clicks can be spent on upgrades, and the top 10 players are shown on an auto-refreshing leaderboard.

## Screenshots

| Login | Register |
|-------|----------|
| ![Login screen](assets/LoginBobFemme.png) | ![Register screen](assets/RegisterBobFemme.png) |

| Main game | Purchase confirmation |
|-----------|-----------------------|
| ![Main game window](assets/BobFemmeHome.png) | ![Upgrade confirmation dialog](assets/BobFemmeWarning.png) |

| Feedback toast | Notification settings |
|----------------|-----------------------|
| ![Purchase feedback toast](assets/BobFemmeFeedbackNotif.png) | ![Notification settings dialog](assets/BobFemmeSettings.png) |

## Project Structure

| File | Role |
|------|------|
| `BobFemme.java` | Entry point and data layer: JDBC connection, `register`, `login`, `loadStats`, `saveStats`, `leaderboard`, and the `Stats` model. |
| `Theme.java` | Shared colour palette, fonts, image loading, and custom Swing components (`GradientPanel`, `CardPanel`, `RoundPanel`, `RoundedBorder`, `RoundButton`). |
| `LoginFrame.java` | Login and register window. Uses `CardLayout` to switch forms and `SwingWorker` for database calls. |
| `GameFrame.java` | Main game window: click area, upgrade shop, leaderboard, toast feedback, background threads, and the nested `Dialogs` class for confirmation/settings dialogs. |
| `bobfemme.sql` | Database schema script that can be imported directly through phpMyAdmin. |
| `assets/femme-idle.jpg` | Idle image shown on the click button. |
| `assets/femme-clicked.jpg` | Clicked image shown briefly after each click. |
| `assets/icon.jpg` | Application window icon (used by frames and dialogs). |
| `assets/*.png` | Screenshots used in this README. |
| `README.md` | This report. |

## Database Setup

The application connects to database `HirsyaPBO` with the credentials defined at the top of `BobFemme.java`. The easiest way to create the schema is to import **`bobfemme.sql`** through phpMyAdmin (select the file in the **Import** tab and click **Go**); the script creates the `HirsyaPBO` database if needed and recreates both tables. Alternatively, run the same statements manually:

```sql
CREATE TABLE accounts (
  id INT AUTO_INCREMENT PRIMARY KEY,
  username VARCHAR(50) UNIQUE NOT NULL,
  password VARCHAR(255) NOT NULL,
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE stats (
  account_id INT PRIMARY KEY,
  clicks BIGINT NOT NULL DEFAULT 0,
  click_power INT NOT NULL DEFAULT 1,
  auto_per_sec INT NOT NULL DEFAULT 0,
  last_seen TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  confirm_upgrade TINYINT(1) NOT NULL DEFAULT 1,
  show_feedback TINYINT(1) NOT NULL DEFAULT 1,
  CONSTRAINT fk_stats_account FOREIGN KEY (account_id) REFERENCES accounts(id) ON DELETE CASCADE
);
```

- `accounts` stores the login credentials; `username` is unique so the same name cannot be registered twice.
- `stats` stores per-account game progress and notification preferences. The foreign key uses `ON DELETE CASCADE`, so deleting an account also deletes its stats.
- `confirm_upgrade` and `show_feedback` default to `1` (enabled) for every new account.

## How to Run

Requires a JDK (Java 9 or newer, because of the diamond operator on anonymous `SwingWorker` classes), a running MySQL/MariaDB server with the tables above, and the MySQL JDBC driver (`mysql-connector-j.jar`, available at `/usr/share/java/mysql-connector-j.jar` on this machine).

```bash
cd "Mysql And Thread"
javac -cp /usr/share/java/mysql-connector-j.jar *.java
java -cp ".:/usr/share/java/mysql-connector-j.jar" BobFemme
```

Run the commands **from this folder**, because images are loaded with the relative path `assets/<file>`:

```text
Mysql And Thread/
├── assets/
│   ├── BobFemmeFeedbackNotif.png
│   ├── BobFemmeHome.png
│   ├── BobFemmeSettings.png
│   ├── BobFemmeWarning.png
│   ├── LoginBobFemme.png
│   ├── RegisterBobFemme.png
│   ├── femme-clicked.jpg
│   ├── femme-idle.jpg
│   └── icon.jpg
├── BobFemme.java
├── GameFrame.java
├── LoginFrame.java
├── Theme.java
├── bobfemme.sql
└── README.md
```

If the program is started from another directory, `Theme.loadImage` falls back to `Mysql And Thread/assets/<file>`, but running from this folder is still the intended setup.

## Gameplay and Features

- **Account system** — register a new account, then log in. Each account keeps its own click count, upgrades, and notification settings in the database.
- **Clicker** — clicking the femme image adds `click_power` clicks. The image swaps to `femme-clicked.jpg` for 120 ms, then returns to `femme-idle.jpg`.
- **Upgrade Shop**
  - **Strong Finger** — adds `+1` click per click. Cost: `10 × click_power`.
  - **Auto Clicker** — adds `+1` automatic click per second. Cost: `25 × (auto_per_sec + 1)`.
- **Purchase confirmation** — buying an upgrade opens a modal dialog showing the price, current clicks, and remaining clicks after purchase, with **Batal** / **Beli** buttons. The checkbox *"Jangan tampilkan konfirmasi ini lagi"* disables the dialog for that account after a confirmed purchase.
- **Clear feedback** — a toast banner appears at the top of the game window for about 3.2 seconds:
  - success purchase (item name, new effect, remaining clicks),
  - insufficient clicks (how many are needed and how many are missing),
  - database save failure and reconnection.
- **Notification settings** — the **Pengaturan** button opens a dialog with two checkboxes: *"Konfirmasi sebelum membeli upgrade"* and *"Tampilkan notifikasi feedback"*. Both choices are saved per account, so the user can freely turn confirmations and toasts on or off.
- **Leaderboard** — Top 10 accounts ordered by clicks, refreshed automatically every 5 seconds. The current player's row is highlighted.
- **Auto-save** — progress and preferences are batched and written to the database by a background thread every second when something changed, and flushed immediately on logout or window close.

## GUI Component Mapping

The table below maps the GUI criteria to the actual classes in this project.

| Criterion | Component / Class | Where |
|-----------|-------------------|-------|
| Frame (top-level container) | `LoginFrame`, `GameFrame` | `LoginFrame.java`, `GameFrame.java` |
| Dialog (modal) | `Dialogs.confirmUpgrade`, `Dialogs.showSettings` (`JDialog`) | `GameFrame.java` (nested `Dialogs`) |
| Intermediate container | `JPanel` wrappers, `Theme.CardPanel`, `Theme.RoundPanel`, `Theme.GradientPanel`, `JScrollPane` | `LoginFrame.java`, `GameFrame.java`, `Theme.java` |
| Layout manager | `BorderLayout` | Cards, top bar, right column, dialogs |
| Layout manager | `BoxLayout` (`Y_AXIS`) | Login/register forms, stats labels, dialog options |
| Layout manager | `GridLayout` | Upgrade shop grid, dialog info grid |
| Layout manager | `GridBagLayout` | Centering cards in gradient roots |
| Layout manager | `FlowLayout` | Top-bar buttons, stats pills, dialog buttons |
| Layout manager | `CardLayout` | Switching Login/Register forms in `LoginFrame` |
| Atomic component | `JTextField`, `JPasswordField` | Login and register forms |
| Atomic component | `JButton` / `Theme.RoundButton` | Login, Register, Beli, Batal, Simpan, Pengaturan, Logout |
| Atomic component | `JLabel` / `ImageIcon` | Branding, stats, click image, status bar, toast |
| Atomic component | `JTable` (`DefaultTableModel`) | Leaderboard |
| Atomic component | `JCheckBox` | Skip-confirmation and settings checkboxes |
| Event listener | `ActionListener` (lambdas) | Buttons, text fields (Enter to submit), click image |
| Event listener | `WindowAdapter` / `ComponentAdapter` | Flush + shutdown on close, toast reposition on resize |
| Event listener | `javax.swing.Timer` | Click image reset (120 ms), toast auto-hide (3200 ms) |
| Background task | `SwingWorker` | Login/register database calls in `LoginFrame` |
| Background task | `ScheduledExecutorService` | Game ticker and leaderboard refresh in `GameFrame` |
| Custom painting | `paintComponent` overrides | `GradientPanel`, `CardPanel`, `RoundPanel`, `RoundButton` |

## Threading Model

### 1. `SwingWorker` in `LoginFrame`

- **Login** — `doInBackground()` calls `BobFemme.login` and `BobFemme.loadStats`, then returns `{id, stats}`. `done()` runs on the EDT, re-enables the button, shows an error message if the id is `-1`, or opens `GameFrame` on success.
- **Register** — `doInBackground()` calls `BobFemme.register`. `done()` shows either the success message and switches to the login card, or reports a duplicate username/database error.

### 2. `ScheduledExecutorService` in `GameFrame`

Two daemon threads named `bobfemme-worker` are created with `Executors.newScheduledThreadPool(2, ...)`:

- **`tick()` every 1 second**
  - Inside `synchronized (lock)`: adds `auto_per_sec` to `clicks` if an Auto Clicker is owned, snapshots all state (`clicks`, `click_power`, `auto_per_sec`, `confirm_upgrade`, `show_feedback`), and clears the `dirty` flag if a save will run.
  - Outside the lock: calls `BobFemme.saveStats(...)` on the worker thread so JDBC never blocks the UI.
  - If the save fails, `dirty` is set back to `true` (retried on the next tick) and an error toast is shown once per failure streak. When saving succeeds again, a "Tersambung kembali" toast is shown.
  - Refreshes labels through `SwingUtilities.invokeLater(this::refreshLabels)`.
- **`refreshLeaderboard()` every 5 seconds**
  - Queries `BobFemme.leaderboard(10)` on the worker thread, then updates `DefaultTableModel` on the EDT via `SwingUtilities.invokeLater`.

### 3. Shared state and synchronization

- `clicks`, `clickPower`, `autoPerSec`, `confirmUpgrade`, `showFeedback`, and `dirty` are guarded by the `lock` object because they are accessed from both the EDT (clicks, purchases, settings) and the worker thread (ticker, autosave).
- Swing components are only touched on the EDT: direct updates from event handlers, or `SwingUtilities.invokeLater` from background threads.
- Each database operation opens and closes its own `Connection` using try-with-resources, so connections are never shared between threads.

### 4. Lifecycle

- **Logout / window close** — `shutdown()` hides any toast, calls `scheduler.shutdownNow()`, and `flush()`es the latest state to the database before disposing the frame. Logout then opens a fresh `LoginFrame`.
- The executor threads are daemon threads, so they cannot keep the JVM alive after the windows are closed.

## Class Details

### `BobFemme.java`

The data layer and entry point. Contains no Swing UI code apart from launching `LoginFrame`.

- **Connection** — `URL`, `USER`, `PASS` constants and `getConnection()`, which returns `DriverManager.getConnection(...)`.
- **`register(String username, String password)`** — inserts into `accounts` with `Statement.RETURN_GENERATED_KEYS`, reads the new id, inserts a default row into `stats`, and commits. The whole operation runs inside a transaction (`setAutoCommit(false)`); any failure rolls back both inserts and returns `false` (including duplicate usernames from the `UNIQUE` constraint).
- **`login(String username, String password)`** — `SELECT id` from `accounts`; returns the account id or `-1`.
- **`Stats` (static nested class)** — holds `clicks`, `clickPower`, `autoPerSec`, `confirmUpgrade`, and `showFeedback`; the two boolean fields default to `true`.
- **`loadStats(int accountId)`** — reads the five stats columns into a `Stats` object, or returns `null` when missing.
- **`saveStats(...)`** — updates clicks, upgrades, and both preference flags in one `UPDATE`; returns `boolean` so the ticker knows whether to retry.
- **`leaderboard(int limit)`** — joins `accounts` and `stats`, orders by `clicks DESC`, and returns `List<String[]>` of `{username, clicks}`.
- **`main(String[])`** — starts the GUI with `SwingUtilities.invokeLater(() -> new LoginFrame().setVisible(true))`.

### `Theme.java`

Central place for the visual identity derived from the femme assets.

- **Palette** — background gradient `#FFF6FA → #F7D6E4`, card `#FFFDFE`, soft pink `#FBE4EE`, magenta accent `#D63384` / `#AD2569`, dark plum text `#3B2233`, muted `#8B6B7D`, border `#ECC6D7`, danger `#C0395B`, success `#3E8E6E`.
- **`font(int style, int size)`** — returns a `SansSerif` font.
- **`loadImage(String path, int size)` / `loadIcon(...)`** — loads an image from `assets/...` (with fallback to `Mysql And Thread/assets/...`) and scales it to a square `BufferedImage`.
- **`applyAppIcon(Window window)`** — loads `assets/icon.jpg` at 128×128 and calls `setIconImage`; used by `LoginFrame`, `GameFrame`, and both dialogs.
- **`styleField`, `styleTable`, `styleCheckBox`, `linkButton`** — shared styling helpers for inputs, tables, checkboxes, and link-style buttons.
- **Custom components**
  - `GradientPanel` — paints the pastel gradient background.
  - `CardPanel` — rounded white card with a pink border.
  - `RoundPanel` — rounded panel with an arbitrary fill colour (pills, toast, upgrade items).
  - `RoundedBorder` — rounded outline border.
  - `RoundButton` — rounded button with hover/pressed/disabled states painted manually.

### `LoginFrame.java`

The first window, fixed at 940×600 and non-resizable.

- **Layout** — a `GradientPanel` root holding one `CardPanel` split into a branding panel (femme image, "BobFemme" title, tagline) and a form area.
- **Forms** — `cards` uses `CardLayout` with two panels: `login` and `register`. Link buttons switch between them.
- **Login validation** — rejects empty username/password, then disables the button and shows "Memeriksa...". A `SwingWorker` performs `login` + `loadStats`; errors are shown inline in `lblLoginStatus`.
- **Register validation** — rejects empty fields, passwords shorter than 3 characters, and mismatched confirmation. A `SwingWorker` calls `register`; on success it prefills the login username, clears the register form, shows a success message, and switches to the login card.
- **Event handlers** — the password field and confirm field also submit on Enter.

### `GameFrame.java`

The main game window (1060×720, minimum 980×680) plus the nested `Dialogs` class.

- **State fields** — `accountId`, `username`, `lock`, `clicks`, `clickPower`, `autoPerSec`, `confirmUpgrade`, `showFeedback`, `dirty`, `saveErrorShown`, toast fields, and the scheduler.
- **Top bar** — BobFemme logo, username chip, **Pengaturan** button, **Logout** button.
- **Click card** — title, clickable image button (`btnClick`), total clicks label, per-click and auto-per-second pills. `handleClick()` adds `clickPower`, marks `dirty`, swaps to the clicked icon, and restarts the 120 ms reset timer.
- **Upgrade card** — two items built by `buildUpgradeItem(...)`: name, description, note, and a buy button. Button text is refreshed with the current cost.
- **Leaderboard card** — `JTable` with a custom renderer that centres rank/clicks, highlights the logged-in user's row with soft pink and bold magenta text, and sizes the columns.
- **Status bar** — bottom-right label showing "Tersimpan otomatis" or a red database error.
- **Purchase flow** — `buyPower()` / `buyAuto()` check affordability first (showing an insufficient-clicks toast), then call `askConfirm(...)`. If confirmation is enabled, `Dialogs.confirmUpgrade` is shown; checking "Jangan tampilkan konfirmasi ini lagi" sets `confirmUpgrade = false` and marks the state dirty. After the purchase, a detailed success toast and status text are shown.
- **Settings flow** — `openSettings()` opens `Dialogs.showSettings`; the result updates `confirmUpgrade` and `showFeedback`, marks `dirty`, and shows a confirmation toast when feedback is enabled.
- **Toast feedback** — `showToast(title, message, success)` builds a rounded banner with a badge, title, and message, positions it at the top centre of the layered pane, and hides it after 3.2 seconds. It respects the `showFeedback` preference and can be called safely from any thread.
- **`Dialogs` (private static nested class)**
  - `confirmUpgrade(...)` — modal dialog with item title, effect description, price/current/remaining click rows, skip checkbox, **Batal** / **Beli** buttons, and Escape-to-cancel.
  - `showSettings(...)` — modal dialog with the two notification checkboxes, hints, **Batal** / **Simpan** buttons, and Escape-to-cancel.
- **Cleanup** — `flush()` writes the latest snapshot, `shutdown()` stops the scheduler and flushes, and `logout()` reopens `LoginFrame`.

## Notes on Approach

- **Separation of concerns** — `BobFemme` handles JDBC and SQL, `Theme` handles appearance, and the two frame classes handle interaction and threading. The only database access from the GUI goes through `BobFemme` methods.
- **Transactions for registration** — creating an account requires two inserts; wrapping them in a transaction guarantees no account exists without a matching `stats` row.
- **Batched persistence** — manual clicks are not written to MySQL on every click. A `dirty` flag tells the 1-second ticker when to save, which keeps clicking smooth and reduces database round-trips.
- **Thread safety** — all shared game state is guarded by a single `lock`; background threads never touch Swing components directly and always hand updates back to the EDT.
- **Preferences in the database** — notification choices are stored per account in `stats`, so they follow the user across logins and devices instead of living only in memory.
- **Consistent visual theme** — colours and rounded components are extracted from the femme artwork and reused across frames, dialogs, tables, and toasts.
- **Assets are relative** — images are resolved from `assets/` relative to the working directory, so the program should be launched from this folder (or from an IDE run configuration whose working directory is this folder).
- **Known limitation** — passwords are stored as plain text in `accounts.password` to keep the assignment minimal; a production version should hash them (for example with SHA-256 or BCrypt) before storing and comparing.
