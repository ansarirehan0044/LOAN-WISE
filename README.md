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

