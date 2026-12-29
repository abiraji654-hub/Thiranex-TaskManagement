# TaskFlow — Task Management Application (Thiranex Internship Task 2)

A complete, beginner-friendly, full-stack **Task Management Web Application** built with:

- **Java 21** & **Spring Boot 3.4.13**
- **Spring Security 6** (Form Login, Logout, BCrypt password hashing, CSRF protection, per-user authorization)
- **Spring Data JPA (Hibernate)** & **MySQL**
- **Thymeleaf**, **HTML5**, **CSS3**, and **Vanilla JavaScript**
- **Maven** (includes the official Maven Wrapper `mvnw.cmd`)

---

## Features

- **User Registration**: Full name, username, email, password, confirm password with validation and duplicate checks.
- **Secure Login & Logout**: Sign in using either your **username or email**. Passwords are encrypted with BCrypt.
- **Create Tasks**: Add tasks using either the **Quick Create modal** on the dashboard or the dedicated `/tasks/new` page.
- **View Tasks**: Browse all tasks in a clean dashboard list or open any task for full details at `/tasks/{id}`.
- **Edit Tasks**: Update title, description, status (`Pending`, `In Progress`, `Completed`), priority (`Low`, `Medium`, `High`), and due date.
- **Mark Complete / Reopen**: One-click toggle circle updates task status and dashboard progress bar immediately.
- **Delete Tasks**: Safe delete with a custom confirmation modal.
- **Search, Filter & Sort**: Search by title/description, filter by status or priority, and sort by due date, priority, newest, or title.
- **Responsive Dashboard**: 4 summary KPI cards, completion progress bar, overdue/today badges, mobile drawer navigation, and dismissible alerts.
- **Data Privacy**: Each user can only view, edit, complete, or delete their own tasks.

---

## Project Structure

```text
TaskManagement/
├── .mvn/wrapper/maven-wrapper.properties
├── mvnw / mvnw.cmd                  # Maven Wrapper (no global Maven install required)
├── pom.xml                          # Project dependencies & build config
├── sql/setup.sql                    # Optional MySQL schema creation script
├── src/
│   ├── main/
│   │   ├── java/com/thiranex/taskmanagement/
│   │   │   ├── TaskManagementApplication.java
│   │   │   ├── config/SecurityConfig.java
│   │   │   ├── controller/          # AuthController, DashboardController, TaskController
│   │   │   ├── dto/                 # RegisterRequest, TaskForm, DashboardStats
│   │   │   ├── exception/           # GlobalExceptionHandler, ResourceNotFoundException
│   │   │   ├── model/               # User, Task, TaskStatus, Priority
│   │   │   ├── repository/          # UserRepository, TaskRepository
│   │   │   └── service/             # UserService, TaskService, CustomUserDetailsService
│   │   └── resources/
│   │       ├── application.properties      # Default MySQL configuration
│   │       ├── application-h2.properties   # Optional quick-preview H2 profile
│   │       ├── static/css/styles.css
│   │       ├── static/js/app.js
│   │       └── templates/           # Thymeleaf views & shared fragments
│   └── test/                        # Automated Spring Boot + MockMvc tests
└── README.md
```

---

## Prerequisites & Setup on Windows

### 1. Java 21 (Already Installed)
Your system already has **Oracle JDK 21.0.12.1** at `C:\Program Files\Java\jdk-21.0.12.1`.

Set `JAVA_HOME` in PowerShell before running `mvnw.cmd` (or permanently in Windows **Environment Variables**):
```powershell
$env:JAVA_HOME = "C:\Program Files\Java\jdk-21.0.12.1"
```

### 2. Install MySQL Server (Required for Persistent Storage)
Install MySQL Server using **one** of these options:
- **Option A (Recommended)**: Download the official **MySQL Installer for Windows** from https://dev.mysql.com/downloads/installer/ (install **MySQL Server** and **MySQL Workbench**). Remember the `root` password you choose.
- **Option B (via `winget`)**:
  ```powershell
  winget install Oracle.MySQL
  ```

After installing MySQL:
1. Make sure the MySQL service is running (`services.msc` → `MySQL80` / `MySQL84` → Running).
2. Update your MySQL password in `src/main/resources/application.properties` (or pass it as an environment variable `$env:DB_PASSWORD`):
   ```properties
   spring.datasource.username=${DB_USERNAME:root}
   spring.datasource.password=${DB_PASSWORD:root}
   ```
3. *(Optional)* Run `sql/setup.sql` in MySQL Workbench. Spring Boot also creates `task_management_db` and all tables automatically when the app starts (`createDatabaseIfNotExist=true` and `spring.jpa.hibernate.ddl-auto=update`).

### 3. Maven (Optional)
This project includes the official **Maven Wrapper** (`mvnw.cmd`), so you **do not** need to install Maven globally. If you still want `mvn` globally later:
```powershell
winget install Apache.Maven
```

---

## Running the Application on Windows

Open PowerShell inside the `TaskManagement` folder:

```powershell
cd "c:\Users\Admin\OneDrive\Desktop\Antigravity folders\TaskManagement"
$env:JAVA_HOME = "C:\Program Files\Java\jdk-21.0.12.1"
```

### Run with MySQL (Default)
```powershell
.\mvnw.cmd spring-boot:run
```
Or pass your MySQL credentials without editing the file:
```powershell
$env:DB_USERNAME = "root"
$env:DB_PASSWORD = "YOUR_MYSQL_PASSWORD"
.\mvnw.cmd spring-boot:run
```

### Optional: Quick Preview Without MySQL (H2 In-Memory Database)
To test the UI immediately before installing MySQL (data resets when stopped):
```powershell
.\mvnw.cmd spring-boot:run "-Dspring-boot.run.profiles=h2"
```

Then open your browser and visit:
**http://localhost:8080**

---

## Running Automated Tests

```powershell
$env:JAVA_HOME = "C:\Program Files\Java\jdk-21.0.12.1"
.\mvnw.cmd test
```

## Manual Testing Checklist

1. Open `http://localhost:8080` → redirects to `/login`.
2. Click **Create one free** → register a new account (test validation with mismatched passwords or short username first).
3. Sign in with your **username** (or **email**) and password → lands on `/dashboard`.
4. Click **New Task** → create 3–4 tasks with different priorities, statuses, and due dates (including a past date to see the **Overdue** badge).
5. Click a task's circular checkbox → verify status changes to **Completed**, strikethrough appears, and the KPI cards & progress bar update.
6. Use the search bar, status dropdown, priority dropdown, and sort dropdown.
7. Click a task title → verify `/tasks/{id}` detail page shows all details and timestamps.
8. Click **Edit Task** → update title/status/description and save.
9. Click **Delete Task** → confirm deletion inside the modal.
10. Click **Log out** → verify you are redirected to `/login?logout=true` and `/dashboard` requires login again.
11. Resize your browser window (or press `F12` → Toggle Device Toolbar) to verify mobile responsiveness and the slide-out sidebar menu.
