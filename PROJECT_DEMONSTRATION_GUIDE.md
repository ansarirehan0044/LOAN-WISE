# LoanWise — Project Demonstration Guide

A plain-English guide to explain and demonstrate **LoanWise Underwriting Engine v3** during your college project evaluation and viva.

---

## 1. Project Introduction
**LoanWise** is a full-stack loan eligibility underwriting and application management system. It evaluates borrower creditworthiness using a transparent, rule-based underwriting engine (`v3`) and stores complete applicant profiles, loan facilities, underwriting scores, EMI calculations, and status histories in a **MySQL 8** database via a **Core Java 21** REST API backend.

---

## 2. Problem Statement
1. Simple online loan calculators only compute monthly EMI and ignore real bank credit policies such as **FOIR** (Fixed Obligation to Income Ratio including rent and dependent cost of living), **LACR** (Liquid Asset Coverage Ratio), **DPD** (Days Past Due), **EMI bounces**, **collateral haircuts**, and **co-applicant bureau quality**.
2. Many prototype calculators run only in browser memory—once refreshed, all applicant data, underwriting breakdowns, and decision history are lost.

---

## 3. Project Objectives
- Capture structured borrower data through an intuitive 6-step underwriting wizard.
- Score loan eligibility transparently using deterministic underwriting rules (no black-box ML).
- Persist all application entities cleanly in a normalized 8-table MySQL 8 database.
- Build a framework-free Core Java 21 REST backend using JDBC without Spring Boot or DAO boilerplate.
- Support end-to-end CRUD operations, status tracking, and What-if EMI scenario persistence from the frontend.

---

## 4. Existing System vs. Proposed System

| Aspect | Existing / Typical Basic Calculators | Proposed System (LoanWise v3) |
|---|---|---|
| **Eligibility logic** | Basic income vs. EMI check | 10 weighted factors + penalties + ETB bonus + 12 hard-stop caps |
| **Co-applicant rule** | Simple linear average | Policy overlay: blocks averaging if either party has bureau < 550 or a default |
| **Data persistence** | In-memory only (lost on refresh) | Persisted in 8 normalized MySQL 8 tables via JDBC |
| **Audit trail** | None | Append-only `application_history` tracking every status change |
| **Scenario analysis** | Static single calculation | Interactive What-if sliders + saved EMI calculations in MySQL |

---

## 5. Technology Stack & Why Each Technology Was Chosen

- **Core Java 21 (`com.sun.net.httpserver.HttpServer`):** Shows strong fundamentals in OOP, exception handling, concurrency, and built-in HTTP networking without heavy frameworks like Spring Boot.
- **JDBC (`java.sql.*`) + MySQL Connector/J `26.10.0`:** Demonstrates direct database connectivity, `PreparedStatement` parameterization, `ResultSet` mapping, and `try-with-resources` resource management.
- **MySQL 8 (`InnoDB`):** Provides ACID transactions, foreign-key integrity (`ON DELETE CASCADE`), `UNIQUE` constraints, `CHECK` constraints, and native `JSON` columns.
- **HTML / CSS / Vanilla JavaScript:** Fast, responsive single-page interface (`wise.html`) paired with a clean modular `fetch()` client (`js/api.js`).

---

## 6. System Architecture

1. **Presentation Layer (`frontend/wise.html`, `frontend/js/api.js`):** Renders the landing directory, 6-step wizard, dashboard tabs, and sends JSON over HTTP to the Java API.
2. **API Layer (`loanwise.api.*`):** `ApiServer` listens on `http://localhost:8080/api`, `ApiRouter` routes requests, `BaseApiHandler` handles CORS and JSON error envelopes, and 8 module handlers deserialize requests via `JsonUtil`.
3. **Service & Validation Layer (`loanwise.service.*`):** Validates inputs and executes SQL directly using `PreparedStatement` and `DatabaseConnection.getConnection()` (no DAO layer).
4. **Data Layer (`database/loanwise.sql`):** MySQL 8 database `loanwise` with 8 relational tables.

---

## 7. Database Design (8 Tables)

1. **`applicants`:** Core borrower info (`applicant_id` PK, `name`, `age`, `city`, `city_tier`, `customer_type`, `etb_vintage_years`, `etb_products` JSON).
2. **`loan_applications`:** Loan request details (`application_id` PK, `applicant_id` FK, `loan_type`, `loan_amount`, `tenure_years`, `interest_rate`, `collateral_type`, `collateral_value`, `application_status`). One applicant can have multiple applications.
3. **`employment_details`:** Per-application income & employment (`employment_id` PK, `UNIQUE` FK `application_id`). Supports salaried, self-employed, and unemployed profiles.
4. **`financial_details`:** Per-application household obligations & co-applicant info (`financial_id` PK, `UNIQUE` FK `application_id`).
5. **`bureau_cashflow_details`:** Bureau score (300–900), 6m inquiries, 12m/24m DPD, card utilization, ABB, EMI bounces, and liquid assets (`bureau_id` PK, FK `application_id`).
6. **`underwriting_results`:** Stores score (0–100), category (`Excellent`–`Rejected`), `chance_text`, and JSON breakdowns (`metrics_json`, `factors_json`, `penalties_json`, `hard_stops_json`, `policy_notes_json`).
7. **`emi_calculations`:** Stores `loan_amount`, `interest_rate`, `tenure_years`, `emi`, `total_interest`, and `total_payment` (`calculation_id` PK, FK `application_id`).
8. **`application_history`:** Append-only audit log (`history_id` PK, FK `application_id`, `action_description`, `previous_status`, `new_status`, `action_timestamp`).

---

## 8. Eight Java Service Modules (`loanwise.service`)

1. `ApplicantService` — CRUD on `applicants` (`addApplicant`, `getApplicantById`, `getAllApplicants`, `updateApplicant`, `deleteApplicant`).
2. `LoanApplicationService` — CRUD + `getLoanApplicationsByApplicantId` on `loan_applications`.
3. `EmploymentService` — CRUD + `getEmploymentDetailsByApplicationId` on `employment_details` (checks FK & `UNIQUE`).
4. `FinancialService` — CRUD + `getFinancialDetailsByApplicationId` on `financial_details` (checks FK & `UNIQUE`).
5. `BureauCashflowService` — CRUD + `getBureauCashflowByApplicationId` on `bureau_cashflow_details`.
6. `UnderwritingService` — Save, read, update, delete on `underwriting_results`.
7. `EmiCalculationService` — Save, read, update, delete on `emi_calculations`.
8. `ApplicationHistoryService` — Append-only (`addApplicationHistory`, `getApplicationHistoryById`, `getHistoryByApplicationId`, `getAllApplicationHistory`).

---

## 9. Eight REST API Modules (`http://localhost:8080/api`)

- `/api/applicants` (`GET`, `POST`, `PUT /{id}`, `DELETE /{id}`)
- `/api/loan-applications` (`GET`, `POST`, `GET /applicant/{applicantId}`, `PUT /{id}`, `DELETE /{id}`)
- `/api/employment` (`GET`, `POST`, `GET /application/{applicationId}`, `PUT /{id}`, `DELETE /{id}`)
- `/api/financial` (`GET`, `POST`, `GET /application/{applicationId}`, `PUT /{id}`, `DELETE /{id}`)
- `/api/bureau-cashflow` (`GET`, `POST`, `GET /application/{applicationId}`, `PUT /{id}`, `DELETE /{id}`)
- `/api/underwriting` (`GET`, `POST`, `GET /application/{applicationId}`, `PUT /{id}`, `DELETE /{id}`)
- `/api/emi` (`GET`, `POST`, `GET /application/{applicationId}`, `PUT /{id}`, `DELETE /{id}`)
- `/api/application-history` (`GET`, `POST`, `GET /application/{applicationId}`; `PUT`/`DELETE` return `405`)
- Plus `/api/health` (`GET` health check).

---

## 10. Communication & JDBC Flow (Live Demo Walkthrough)

1. **Page Load:** `wise.html` calls `GET /api/health`, `GET /api/applicants`, and `GET /api/loan-applications` to show `API Online · :8080` and saved database records.
2. **Submit Wizard:** Clicking **Run underwriting** computes the deterministic `v3` result in JS, then `LoanWiseApi.saveFullApplication(...)` sequentially saves `Applicant` → `LoanApplication` → `EmploymentDetails` → `FinancialDetails` → `BureauCashflowDetails` → `UnderwritingResult` → `EmiCalculation` → `ApplicationHistory` using the returned database-generated IDs.
3. **JDBC Inside Services:** Each service calls `DatabaseConnection.getConnection()`, runs `PreparedStatement` inside `try-with-resources`, reads generated keys via `Statement.RETURN_GENERATED_KEYS`, maps `ResultSet` rows to model objects, and closes connections automatically.
4. **What-If & EMI:** Moving sliders recomputes EMI and score in real time; clicking **Save EMI scenario to MySQL** saves/updates `/api/emi` and appends a history event.
5. **Status Update & History:** Changing status on the Decision tab updates `/api/loan-applications/{id}` and logs a transition in `/api/application-history`.
6. **Edit & Delete:** Clicking **Edit** on a saved row hydrates all 6 wizard steps from MySQL; clicking **Delete** removes the record from MySQL and refreshes the UI.

---

## 11. Validation, Error Handling & Security Measures

- **Two-Layer Validation:** Frontend form checks + Java `*ValidationService` classes + MySQL `CHECK`, `FOREIGN KEY`, `NOT NULL`, and `UNIQUE` constraints.
- **SQL Injection Prevention:** 100% `PreparedStatement` parameterized queries (`?`).
- **Standardized Error Envelope:** `BaseApiHandler` returns `400` (bad JSON/validation/FK/invalid JSON column), `404` (not found), `405` (append-only `PUT`/`DELETE` on history), `409` (duplicate `application_id` on employment/financial), and sanitized `500` (never exposing DB passwords).

---

## 12. Testing Performed & Limitations

- **Unit/Model Foundation:** `Main.java` validates all 8 models and 6 validators (`All validations passed: true`).
- **JDBC Service E2E Test (`BackendEndToEndTest`):** **93/93 checks passed** against MySQL 8.
- **Live REST API Suite (`API_TEST_REPORT.md`):** **87/87 HTTP tests passed** across all 8 modules.
- **Live Browser Integration (`FRONTEND_INTEGRATION_REPORT.md`):** Full create, load, status update, EMI save, edit, delete, and offline-server checks passed with **0 console errors**.
- **Limitations & Future Scope:** Single-user local demo (no login/RBAC, intentionally excluded), visual-only Desk chatbot (no AI/LLM by design), future scope could add multi-user roles, PDF report export, and server-side underwriting recalculation.
