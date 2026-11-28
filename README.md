# LoanWise — Loan Underwriting Engine v3

**LoanWise** is a full-stack loan eligibility and underwriting web application built with **Core Java 21**, **JDBC**, **MySQL 8**, and **HTML/CSS/JavaScript** (no Spring Boot or ORM frameworks).

It lets you enter borrower details, calculate a transparent `v3` credit underwriting score and monthly EMI, and save, view, edit, or delete loan applications in MySQL.

---

## Key Features

- **6-Step Loan Wizard:** Collects applicant profile, employment/income, household expenses & co-applicant info, loan & collateral details, and credit bureau/cash-flow metrics.
- **Transparent `v3` Underwriting Score:** Scores 10 weighted credit factors, applies policy rules/caps, and clearly explains why an application is approved, borderline, or rejected.
- **EMI & What-If Simulator:** Computes monthly EMI, total interest, and year-wise repayment schedule, and lets you test how changes affect eligibility.
- **Full MySQL Persistence:** Stores applicants, loans, financial profiles, underwriting results, EMI calculations, and an append-only status audit log across 8 tables.
- **Portfolio Management:** View saved loan files from the dashboard, reload them into the wizard, edit them, or delete test records.
- **Rule-Based Desk Panel:** Includes a visual-only assistant panel in the dashboard UI (no external AI API).

---

## Tech Stack

| Layer | Technology |
|---|---|
| **Frontend** | HTML5, CSS3, Vanilla JavaScript (`frontend/wise.html`, `frontend/js/api.js`) |
| **Backend** | Core Java 21 + built-in `com.sun.net.httpserver.HttpServer` |
| **JSON** | Custom zero-dependency Java JSON parser/serializer (`JsonUtil.java`) |
| **Database** | MySQL 8 + JDBC (`mysql-connector-j-*.jar`) |

---

## How It Works

```text
Browser (http://127.0.0.1:5500/wise.html)
   │  fetch() JSON over HTTP
   ▼
Core Java API Server (http://localhost:8080/api)
   │  ApiRouter -> 8 Module Handlers -> Services & Validators -> JDBC
   ▼
MySQL 8 Database (`loanwise` - 8 tables)
```

---

## Project Structure

```text
LoanWise/
├── frontend/
│   ├── wise.html              # Main LoanWise UI & Underwriting Engine v3
│   └── js/
│       └── api.js             # Frontend REST API client
├── backend/
│   ├── src/loanwise/
│   │   ├── Main.java
│   │   ├── config/            # DatabaseConnection (reads env vars / .env)
│   │   ├── model/             # 8 Java POJO models
│   │   ├── service/           # 8 JDBC service classes + validators
│   │   └── api/               # HttpServer, router, and 8 REST handlers
│   ├── lib/                   # Place mysql-connector-j-*.jar here (ignored by Git)
│   ├── .env.example           # Sample DB config template
│   ├── compile.bat            # Compiles backend Java sources
│   └── run.bat                # Runs the API server (`run.bat api`)
├── database/
│   └── loanwise.sql           # MySQL 8 schema (8 tables)
├── .gitignore
└── README.md
```

---

## Database Tables (`database/loanwise.sql`)

| Table | What It Stores |
|---|---|
| `applicants` | Borrower name, PAN/phone/city, and bank relationship (ETB/NTB) |
| `loan_applications` | Loan type, requested amount, tenure, collateral, and status |
| `employment_details` | Salaried / self-employed income and work stability details |
| `financial_details` | Household obligations, rent, dependents, and co-applicant info |
| `bureau_cashflow_details` | Credit score, DPD, card utilization, average balance, and bounces |
| `underwriting_results` | Final `v3` score, risk category, and factor breakdown JSON |
| `emi_calculations` | Monthly EMI, interest rate, total interest, and total payable |
| `application_history` | Append-only timeline of status changes and actions |

---

## REST API Endpoints (`http://localhost:8080/api`)

| Endpoint | Purpose |
|---|---|
| `GET /api/health` | Check API server status |
| `/api/applicants` | Create, read, update, delete applicants |
| `/api/loan-applications` | Manage loan applications |
| `/api/employment` | Manage employment records |
| `/api/financial` | Manage financial & household records |
| `/api/bureau-cashflow` | Manage credit bureau & cash-flow data |
| `/api/underwriting` | Save and fetch underwriting results |
| `/api/emi` | Save and fetch EMI calculations |
| `/api/application-history` | Append and read audit history (append-only) |

---

## How to Run Locally (Windows)

### 1. Prerequisites
- **Java 21 JDK** (`java -version`, `javac -version`, `jwebserver -version`)
- **MySQL 8** running on `localhost:3306`
- **MySQL Connector/J** JAR placed inside `backend/lib/` (download the Platform Independent ZIP from [MySQL Downloads](https://dev.mysql.com/downloads/connector/j/) if missing)

### 2. Create the MySQL Database
Run `database/loanwise.sql` in MySQL:

```powershell
cd "C:\Users\Lenovo\Desktop\New folder\LoanWise"
Get-Content "database\loanwise.sql" -Raw | mysql -u root -p
```

### 3. Configure Database Credentials
Never hardcode your password in code. Set environment variables in PowerShell (or copy `backend/.env.example` to a local git-ignored `backend/.env`):

```powershell
$env:LOANWISE_DB_URL = "jdbc:mysql://localhost:3306/loanwise"
$env:LOANWISE_DB_USER = "root"
$env:LOANWISE_DB_PASSWORD = "your_mysql_password"
```

### 4. Compile & Start the Backend (Terminal 1)

```powershell
cd "C:\Users\Lenovo\Desktop\New folder\LoanWise\backend"
.\compile.bat
.\run.bat api
```

You should see `LoanWise API Server started` on `http://localhost:8080/api`. Keep this window open.

### 5. Start the Frontend & Open in Browser (Terminal 2)

```powershell
jwebserver -b 127.0.0.1 -p 5500 -d "C:\Users\Lenovo\Desktop\New folder\LoanWise\frontend"
```

Then open **http://127.0.0.1:5500/wise.html** in your browser. Look for the green **`API Online · :8080`** status badge.

Press `Ctrl + C` in both terminals to stop the servers.

---

## Quick Troubleshooting

| Problem | Quick Fix |
|---|---|
| **`API Offline` badge in UI** | Make sure Terminal 1 is running `.\run.bat api` inside `backend\`. |
| **MySQL connection error (`08S01`)** | Start the MySQL 8 Windows service (`Start-Service MySQL80`). |
| **Access denied (`28000`)** | Check `$env:LOANWISE_DB_USER` and `$env:LOANWISE_DB_PASSWORD` (or `backend/.env`) and restart `.\run.bat api`. |
| **Unknown database `loanwise` (`42000`)** | Run `database/loanwise.sql` in MySQL first. |
