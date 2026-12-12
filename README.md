# 🍽️ Hostel-Mess — Online Food Managing System

A full-stack **Hostel Mess Management System** where students order or skip meals,
the kitchen sees exact head counts and updates cooking status, and the warden/admin
manages users and views reports. Built to reduce food waste in hostel messes.

**Team OneD · B.Tech CSE Major Project · SDBCT Indore**

| Layer | Technology |
|---|---|
| Frontend | HTML5, CSS3, Vanilla JavaScript (single page app, no build step) |
| Backend | Java 17, Spring Boot 3, Spring Web (REST), Spring Data JPA / Hibernate |
| Security | Spring Security, JWT (stateless), BCrypt password hashing, role-based access |
| Database | MySQL 8 (production) · H2 (zero-setup local run & tests) |
| API docs | OpenAPI 3 / Swagger UI |
| DevOps | Docker (multi-stage), Docker Compose, Render blueprint |
| Testing | JUnit 5, Spring Boot Test, MockMvc |

---

## ✨ Features

### 👨‍🎓 Student
- Login / self-registration (name, room number)
- Today's menu + **7-day planner** — Order or Skip each meal in advance
- Change your mind (Order ⇄ Skip) until the kitchen starts cooking; duplicate responses are impossible
- Live order status: Pending → Cooking → Ready → Served
- ⭐ Rate meals (1–5) with comments
- Meal history, "food saved" counter, notices board, profile & password change

### 👩‍🍳 Kitchen
- Dashboard with **exact plates to cook** per meal, skips, no-responses and average rating
- Progress bar + **one-click bulk status** (mark all Lunch as Ready)
- Weekly **menu planner**
- Order list with meal/status filters, search, per-order status update
- **Export CSV** (opens in Excel) for any date
- Student feedback view, post/delete notices

### 🛡️ Admin (Warden)
- Reports: active students, meals ordered/skipped, skip rate, ratings, **daily stacked chart** (7/14/30 days)
- User management: add students/kitchen/admin, activate/deactivate, reset passwords
- Full access to all kitchen screens

---

## 📁 Project structure

```
hostel-mess-management-system/
├── backend/                         Spring Boot REST API
│   ├── pom.xml
│   └── src/
│       ├── main/java/com/oned/hostelmess/
│       │   ├── config/              App settings, time zone, Swagger
│       │   ├── security/            JWT service + filter, Spring Security config
│       │   ├── model/               JPA entities: User, Menu, MealOrder, Feedback, Notice
│       │   ├── repository/          Spring Data repositories
│       │   ├── service/             Business logic + demo data seeder
│       │   ├── controller/          REST controllers
│       │   ├── dto/                 Request/response objects (validation)
│       │   └── exception/           Uniform JSON error handling
│       ├── main/resources/          application.properties (+ mysql profile)
│       └── test/                    API integration tests
├── frontend/                        HTML/CSS/JS (bundled into the jar, served at "/")
│   ├── index.html
│   ├── css/style.css
│   └── js/ config.js · api.js · app.js
├── database/schema.sql              MySQL schema (reference / manual setup)
├── docs/API.md                      Endpoint list and business rules
├── Dockerfile                       Builds backend + frontend into one image
├── docker-compose.yml               App + MySQL locally with one command
├── render.yaml                      One-click Render deployment
└── .env.example                     Environment variables for production
```

### Architecture

```
 Browser (HTML/CSS/JS) ──fetch + JWT──▶ Spring Boot REST API ──JPA──▶ MySQL
        ▲                                   │
        └──── static files served from the same server (/) ◀┘
```

---

## 🔑 Demo accounts

Created automatically on the first start (when `SEED_DEMO_DATA=true`, the default). Password for all: **`1234`**

| Role | Username |
|---|---|
| Student | `suraj` (also `rahul`, `priya`, `aman`, `neha`, `karan`, `sneha`, `vikas`) |
| Kitchen | `kitchen` |
| Admin | `admin` |

Demo data also includes 3 weeks of menus, 2 weeks of past orders and ratings, and notices, so every screen
(reports, feedback, history) has something to show. **Turn it off for real use** (`SEED_DEMO_DATA=false`): then only an
admin account is created, from `ADMIN_USERNAME` / `ADMIN_PASSWORD` (default `admin` / `admin123` — change it).

---

## 🖥️ Run on your computer

### Option A — Java + Maven (no database install needed)

Requirements: **JDK 17+** and **Maven 3.9+** (`java -version`, `mvn -v`).

```bash
cd backend
mvn spring-boot:run
```

Open **http://localhost:8080** → login with a demo account.
Swagger API docs: **http://localhost:8080/swagger-ui.html**

This uses an H2 file database stored in `backend/data/`. Delete that folder to start fresh.

Run the tests: `mvn test`  ·  Build a jar: `mvn package` → `java -jar target/hostel-mess.jar`

### Option B — with MySQL on your machine

1. Install MySQL 8 and make sure it runs (user `root`).
2. Run with the mysql profile (the database `hostel_mess` is created automatically):

   **Windows PowerShell**
   ```powershell
   cd backend
   $env:SPRING_PROFILES_ACTIVE="mysql"; $env:DB_USERNAME="root"; $env:DB_PASSWORD="your_mysql_password"
   mvn spring-boot:run
   ```
   **Linux / macOS**
   ```bash
   cd backend
   SPRING_PROFILES_ACTIVE=mysql DB_USERNAME=root DB_PASSWORD=your_mysql_password mvn spring-boot:run
   ```

### Option C — Docker (app + MySQL together)

Install Docker Desktop, then from the project root:

```bash
docker compose up --build
```

App: http://localhost:8080 · MySQL is exposed on port 3307 (user `hostel`, password `hostel123`).

---

## 🚀 Make it live (free)

The app is **one Docker service** (backend + frontend together) + **one MySQL database**.

### Step 1 — Put the code on GitHub
1. Create an empty repository on https://github.com/new (e.g. `hostel-mess-management-system`).
2. In the project folder:
   ```bash
   git remote add origin https://github.com/<your-username>/hostel-mess-management-system.git
   git branch -M main
   git push -u origin main
   ```
   (If the folder has no `.git` yet, first run `git init`, `git add .`, `git commit -m "Initial commit"`.)

### Step 2 — Create a free MySQL database (Aiven)
1. Sign up at https://aiven.io → **Create service** → **MySQL** → **Free plan** → choose a region close to you (e.g. India/Singapore).
2. When it is running, open the service **Overview** and note **Host**, **Port**, **User** (`avnadmin`), **Password**, **Database** (`defaultdb`).
3. Your JDBC URL is:
   ```
   jdbc:mysql://HOST:PORT/defaultdb?sslMode=REQUIRED&serverTimezone=UTC
   ```

> Alternatives: **Railway** (MySQL plugin, gives `MYSQLHOST`, `MYSQLPORT`… → build the same URL), **TiDB Cloud Serverless** (MySQL-compatible, free), or any MySQL host.

### Step 3 — Deploy the app on Render
1. Sign up at https://render.com with GitHub.
2. **New + → Blueprint** → select your repo. Render reads `render.yaml` and creates the `hostel-mess` web service.
   *(Or **New + → Web Service** → your repo → Runtime **Docker** → Instance **Free**.)*
3. Set the environment variables (Blueprint asks for them; otherwise go to **Environment**):

   | Key | Value |
   |---|---|
   | `SPRING_PROFILES_ACTIVE` | `mysql` |
   | `DB_URL` | the JDBC URL from Step 2 |
   | `DB_USERNAME` | `avnadmin` |
   | `DB_PASSWORD` | your Aiven password |
   | `JWT_SECRET` | any long random text, 32+ characters (Blueprint generates it) |
   | `SEED_DEMO_DATA` | `true` for the demo/viva, `false` for real use |
   | `APP_TIMEZONE` | `Asia/Kolkata` |

4. Click **Deploy**. The first build takes ~5–8 minutes. When the log shows `Started HostelMessApplication`,
   open `https://<your-service>.onrender.com` 🎉 — health check: `/api/health`, API docs: `/swagger-ui.html`.

> **Note:** Render's free plan sleeps after 15 minutes without traffic; the first request then takes ~50 seconds.
> Open the link a minute before your presentation.

### Optional — frontend on a separate host (Netlify / Vercel / GitHub Pages)
The backend already serves the frontend, so this is not required. If you want it anyway:
1. In `frontend/js/config.js` set `API_BASE: "https://<your-service>.onrender.com"`.
2. Deploy the `frontend/` folder (Netlify: drag & drop the folder on https://app.netlify.com/drop).
3. On Render set `CORS_ORIGINS=https://<your-site>.netlify.app`.

---

## ⚙️ Configuration (environment variables)

| Variable | Default | Meaning |
|---|---|---|
| `PORT` | `8080` | HTTP port (set automatically by most hosts) |
| `SPRING_PROFILES_ACTIVE` | *(none → H2)* | `mysql` to use MySQL |
| `DB_URL`, `DB_USERNAME`, `DB_PASSWORD` | H2 / local MySQL | Database connection |
| `JWT_SECRET` | dev value | **Must be changed in production** (32+ chars) |
| `JWT_EXPIRATION_HOURS` | `24` | Login session length |
| `CORS_ORIGINS` | `*` | Allowed frontend origins (comma separated) |
| `APP_TIMEZONE` | `Asia/Kolkata` | Defines "today" for the mess |
| `BOOKING_DAYS_AHEAD` | `6` | How many days ahead students can plan |
| `MEAL_CUTOFF_ENABLED` | `false` | Lock today's meal after its cutoff time |
| `CUTOFF_BREAKFAST` / `_LUNCH` / `_DINNER` | `07:00` / `11:00` / `18:00` | Cutoff times |
| `SEED_DEMO_DATA` | `true` | Create demo users and sample data on first start |
| `ADMIN_USERNAME` / `ADMIN_PASSWORD` | `admin` / `admin123` | First admin when demo data is off |

---

## 🎤 Demo flow (for the viva)

1. Login as **suraj** → see today's menu, notices and the 7-day strip.
2. **Order** Breakfast and Lunch, **Skip** Dinner. Press Order again — no duplicate is created. Switch Dinner to Order.
3. Pick a future day and plan meals in advance. Open **History** to see past meals and ratings.
4. Logout → login as **kitchen** → Dashboard shows the exact plates to cook (your order is counted).
5. Click **All Cooking** for Lunch → login back as suraj: Lunch shows *Cooking* and can no longer be skipped.
6. Kitchen → **Menu Planner**: change today's Breakfast → suraj sees the new menu.
7. Kitchen → **Orders** → filter, search, **Export CSV**. **Feedback** → pick yesterday's date to see ratings.
8. Login as **admin** → **Reports** chart and **Users** (add a student, deactivate one, reset a password).
9. Show **/swagger-ui.html** to explain the REST API, and `database/schema.sql` for the database design.

---

## 🔒 Security highlights
- Passwords stored only as **BCrypt** hashes
- **Stateless JWT** authentication; token signed with HMAC-SHA256
- **Role-based authorization** on every endpoint (`STUDENT`, `KITCHEN`, `ADMIN`)
- Server-side validation of every request; uniform JSON error responses
- Database **unique constraints** prevent duplicate orders/ratings
- HTML output is escaped on the frontend (XSS-safe), CSV export is protected against formula injection

## 🔮 Future scope
- Monthly mess bill generation and online payment
- Email / push notifications before cutoff
- QR-code based meal collection at the counter
- Inventory and grocery planning from order history
- Android app using the same REST API
