# LoanWise — Underwriting Engine v3

**LoanWise** is a full-stack Project-Based Learning (PBL) loan eligibility underwriting and portfolio management application built with **Core Java 21**, **JDBC**, **MySQL 8**, and an interactive **HTML/CSS/JavaScript** frontend.

---

## 1. Problem Statement & Objective

### Problem Statement
Manual retail loan pre-screening often relies on opaque rules or basic Debt-to-Income (DTI) checks that ignore household rent, dependent cost-of-living, bank bounce hygiene, liquid asset coverage, collateral haircuts, and co-applicant credit quality. Furthermore, standalone static calculators do not persist applicant profiles, loan facilities, underwriting snapshots, EMI schedules, or status audit trails.

### Objective
Build a transparent, deterministic loan underwriting system (`v3`) backed by a relational MySQL 8 database and a framework-free Core Java 21 REST API server so applicant profiles, loan applications, underwriting decisions, EMI calculations, and lifecycle audit histories are stored, queried, updated, and managed reliably.

---

## 2. Main Features

- **6-Step Underwriting Wizard:** Captures applicant identity & ETB/NTB bank relationship, salaried/self-employed/unemployed income details, household FOIR & co-applicant inputs, loan facility & collateral details, and bureau/cash-flow metrics.
- **Deterministic Underwriting Engine v3:** Computes 10 weighted factor scores, flat penalties, ETB multipliers/bonuses, haircut LTV, FOIR with dependent COL, and 12 hard-stop caps with full methodology transparency.
- **MySQL Persistence & Portfolio Management:** Create, view, edit, and delete applicants and loan applications directly from the UI, with automatic persistence across all 8 database tables.
- **Improvement Plan & What-If / EMI Simulator:** Quantifies actionable score-improvement levers, offers live slider recomputation with year-wise amortization, and saves EMI scenarios to MySQL.
- **Append-Only Application History:** Tracks status transitions (`SUBMITTED`, `UNDER_REVIEW`, `SCORED`, `APPROVED`, `REJECTED`) and key actions in a chronological audit log.
- **Profile-Specific Document Checklist & Visual Desk UI:** Generates tailored KYC/income/collateral checklists and preserves the existing rule-based visual Desk panel.

---

## 3. Technology Stack

| Layer | Technology |
|---|---|
| **Frontend** | HTML5, CSS3, Vanilla JavaScript (`frontend/wise.html`, `frontend/js/api.js`) |
| **Backend Runtime** | Core Java 21 (Microsoft OpenJDK `21.0.12.1`) |
| **HTTP Server** | Built-in `com.sun.net.httpserver.HttpServer` (no Spring Boot) |
| **JSON Processing** | Custom zero-dependency Core Java parser/serializer (`JsonUtil.java`) |
| **Database Connectivity** | JDBC (`java.sql.*`) with `mysql-connector-j-26.10.0.jar` (no DAO/ORM) |
| **Database** | MySQL 8 (`InnoDB`, `utf8mb4`, `JSON`, `CHECK` constraints) |

---

## 4. System Architecture

```text
Browser (http://127.0.0.1:5500/wise.html + js/api.js)
        │  REST / JSON over HTTP (CORS enabled)
        ▼
Core Java HttpServer (http://localhost:8080/api)
        │  ApiRouter -> BaseApiHandler -> 8 Module Handlers
        ▼
Service Layer (loanwise.service.*)
        │  Validation Services + Direct PreparedStatement JDBC
        ▼
DatabaseConnection (loanwise.config) ──▶ MySQL 8 (`loanwise`, 8 tables)
```

---

## 5. Database Overview (`database/loanwise.sql`)

| Table | Purpose | Key Relationships |
|---|---|---|
| `applicants` | Borrower profile & ETB metadata | `1 → N` with `loan_applications` |
| `loan_applications` | Requested facility, collateral & status | FK `applicant_id → applicants` |
| `employment_details` | Salaried / self-employed income metrics | `UNIQUE` FK `application_id → loan_applications` |
| `financial_details` | Household FOIR & co-applicant details | `UNIQUE` FK `application_id → loan_applications` |
| `bureau_cashflow_details` | Bureau score, DPD, card utilization, ABB & liquidity | FK `application_id → loan_applications` |
| `underwriting_results` | `v3` score, category & JSON breakdowns | FK `application_id → loan_applications` |
| `emi_calculations` | EMI, total interest & total payment | FK `application_id → loan_applications` |
| `application_history` | Append-only status & action audit log | FK `application_id → loan_applications` |

---

## 6. Java Backend & REST API Overview

- **Models (`loanwise.model`):** 8 POJOs matching the 8 SQL tables (`Applicant`, `LoanApplication`, `EmploymentDetails`, `FinancialDetails`, `BureauCashflowDetails`, `UnderwritingResult`, `EmiCalculation`, `ApplicationHistory`).
- **Validators (`loanwise.service.*ValidationService`):** Enforce required fields, numeric bounds, enum values, and co-applicant rules.
- **JDBC Services (`loanwise.service.*Service`):** 8 service classes executing parameterized `PreparedStatement` queries directly via `DatabaseConnection.getConnection()`.
- **REST APIs (`loanwise.api.*`):**
  - `/api/health`
  - `/api/applicants`
  - `/api/loan-applications`
  - `/api/employment`
  - `/api/financial`
  - `/api/bureau-cashflow`
  - `/api/underwriting`
  - `/api/emi`
  - `/api/application-history` (append-only)

---

## 7. Project Folder Structure

```text
LoanWise/
├── frontend/
│   ├── wise.html
│   ├── wise.html.bak
│   └── js/
│       └── api.js
├── backend/
│   ├── src/
│   │   └── loanwise/
│   │       ├── Main.java
│   │       ├── config/          (DatabaseConnection, DatabaseConnectionTest)
│   │       ├── model/           (8 model classes)
│   │       ├── service/         (8 JDBC services + 6 validators + helpers + tests)
│   │       └── api/             (ApiServer, config, router, handlers, util)
│   ├── lib/                     (mysql-connector-j-26.10.0.jar)
│   ├── config/
│   ├── API_ARCHITECTURE.md
│   ├── API_TEST_REPORT.md
│   ├── FRONTEND_INTEGRATION_REPORT.md
│   ├── README.md
│   ├── compile.bat
│   └── run.bat
├── database/
│   └── loanwise.sql
├── README.md
├── PROJECT_SETUP_AND_EXECUTION.md
├── PROJECT_DEMONSTRATION_GUIDE.md
├── VIVA_QUESTIONS_AND_ANSWERS.md
└── FINAL_PROJECT_AUDIT.md
```

---

## 8. Quick Execution Instructions

See **[PROJECT_SETUP_AND_EXECUTION.md](PROJECT_SETUP_AND_EXECUTION.md)** for full setup details (including placing `mysql-connector-j-*.jar` in `backend/lib/`).

```powershell
# 1. Configure database environment variables (or copy backend/.env.example to backend/.env)
$env:LOANWISE_DB_URL = "jdbc:mysql://localhost:3306/loanwise"
$env:LOANWISE_DB_USER = "root"
$env:LOANWISE_DB_PASSWORD = "your_mysql_password"

# 2. Compile backend
cd "C:\Users\Lenovo\Desktop\New folder\LoanWise\backend"
.\compile.bat

# 3. Start Java REST API server (Terminal 1)
.\run.bat api

# 4. Start frontend HTTP server (Terminal 2)
jwebserver -b 127.0.0.1 -p 5500 -d "C:\Users\Lenovo\Desktop\New folder\LoanWise\frontend"

# 5. Open in browser
Start-Process "http://127.0.0.1:5500/wise.html"
```
