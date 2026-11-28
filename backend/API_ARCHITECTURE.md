# LoanWise API Architecture & Integration Guide

Architecture specification for the **LoanWise — Underwriting Engine v3** Core Java 21 REST API layer.

---

## 1. Backend Architecture

LoanWise uses a lightweight, framework-free Core Java 21 architecture:

```text
Frontend (wise.html)  ──[future HTTP/JSON]──▶  HttpServer (localhost:8080/api)
                                                   │
                                            ApiRouter & BaseApiHandler
                                                   │  (CORS, JSON parse/serialize, error envelope)
                                                   ▼
                                          Existing Service Layer (8 Services)
                                                   │  (Validation + PreparedStatement JDBC)
                                                   ▼
                                         DatabaseConnection ──▶ MySQL 8 (loanwise)
```

### Key Architectural Principles
- **No DAO layer:** SQL operations (`PreparedStatement`, `ResultSet`) live directly inside the 8 service classes in `loanwise.service`.
- **No Spring Boot / external web frameworks:** Uses Java 21's built-in `com.sun.net.httpserver.HttpServer`.
- **Zero external JSON JARs:** Uses pure Core Java `loanwise.api.util.JsonUtil` for parsing and serialization (only `mysql-connector-j-26.10.0.jar` is required in `backend/lib/`).
- **Deterministic frontend engine preserved:** `frontend/wise.html` underwriting formulas and the rule-based chatbot remain intact.

---

## 2. Server Configuration & Base URL

- **Host:** `localhost`
- **Port:** `8080`
- **Base URL:** `http://localhost:8080/api`
- **Content-Type:** `application/json; charset=UTF-8`
- **CORS Headers (Local Frontend Development):**
  - `Access-Control-Allow-Origin: *`
  - `Access-Control-Allow-Methods: GET, POST, PUT, DELETE, OPTIONS`
  - `Access-Control-Allow-Headers: Content-Type, Accept`
  - `Access-Control-Max-Age: 3600`

---

## 3. Package Organization (`loanwise.api`)

```text
backend/src/loanwise/api/
├── ApiServer.java                 # HttpServer startup, thread pool, graceful shutdown
├── config/
│   └── ApiConfig.java             # Host, port, base path, CORS, and header constants
├── handler/
│   ├── BaseApiHandler.java        # Shared CORS, method dispatch, JSON/SQL error handling
│   └── HealthCheckHandler.java    # Infrastructure health check (GET /api/health)
├── router/
│   └── ApiRouter.java             # Central route registration on HttpServer
└── util/
    ├── ApiResponse.java           # Standard JSON response envelope
    ├── HttpUtil.java              # Body reader, path parameter parser, JSON sender
    ├── JsonParseException.java    # Malformed JSON exception
    └── JsonUtil.java              # Pure Core Java JSON parser & serializer
```

---

## 4. Standard Request & Response Format

All API responses use a consistent JSON envelope (`ApiResponse`):

### Success Response
```json
{
  "success": true,
  "message": "Operation completed successfully",
  "data": {},
  "error": null
}
```

### Error Response
```json
{
  "success": false,
  "message": "Validation failed",
  "data": null,
  "error": {
    "code": "BAD_REQUEST",
    "details": "age must be between 18 and 70."
  }
}
```

---

## 5. Endpoint Naming Conventions & HTTP Methods

- Base prefix: `/api`
- Plural lowercase hyphenated resource names:
  - Collection routes: `/api/<resource>` (`GET` list, `POST` create)
  - Item routes: `/api/<resource>/{id}` (`GET` by ID, `PUT` update, `DELETE` delete)
  - Scoped query routes: `/api/<resource>/application/{applicationId}` or `/api/loan-applications/applicant/{applicantId}`

---

## 6. Service-to-API Mapping (All 8 Modules)

| # | Module | Planned Base Endpoint | HTTP Methods & Mapped Service Method |
|---|---|---|---|
| 1 | **Health** *(active)* | `/api/health` | `GET /api/health` → Server liveness check (no DB) |
| 2 | **Applicants** | `/api/applicants` | `POST /api/applicants` → `ApplicantService.addApplicant`<br>`GET /api/applicants` → `getAllApplicants`<br>`GET /api/applicants/{id}` → `getApplicantById`<br>`PUT /api/applicants/{id}` → `updateApplicant`<br>`DELETE /api/applicants/{id}` → `deleteApplicant` |
| 3 | **Loan Applications** | `/api/loan-applications` | `POST /api/loan-applications` → `LoanApplicationService.addLoanApplication`<br>`GET /api/loan-applications` → `getAllLoanApplications`<br>`GET /api/loan-applications/{id}` → `getLoanApplicationById`<br>`GET /api/loan-applications/applicant/{applicantId}` → `getLoanApplicationsByApplicantId`<br>`PUT /api/loan-applications/{id}` → `updateLoanApplication`<br>`DELETE /api/loan-applications/{id}` → `deleteLoanApplication` |
| 4 | **Employment Details** | `/api/employment` | `POST /api/employment` → `EmploymentService.addEmploymentDetails`<br>`GET /api/employment` → `getAllEmploymentDetails`<br>`GET /api/employment/{id}` → `getEmploymentDetailsById`<br>`GET /api/employment/application/{applicationId}` → `getEmploymentDetailsByApplicationId`<br>`PUT /api/employment/{id}` → `updateEmploymentDetails`<br>`DELETE /api/employment/{id}` → `deleteEmploymentDetails` |
| 5 | **Financial Details** | `/api/financial` | `POST /api/financial` → `FinancialService.addFinancialDetails`<br>`GET /api/financial` → `getAllFinancialDetails`<br>`GET /api/financial/{id}` → `getFinancialDetailsById`<br>`GET /api/financial/application/{applicationId}` → `getFinancialDetailsByApplicationId`<br>`PUT /api/financial/{id}` → `updateFinancialDetails`<br>`DELETE /api/financial/{id}` → `deleteFinancialDetails` |
| 6 | **Bureau & Cashflow** | `/api/bureau-cashflow` | `POST /api/bureau-cashflow` → `BureauCashflowService.addBureauCashflowDetails`<br>`GET /api/bureau-cashflow` → `getAllBureauCashflowDetails`<br>`GET /api/bureau-cashflow/{id}` → `getBureauCashflowById`<br>`GET /api/bureau-cashflow/application/{applicationId}` → `getBureauCashflowByApplicationId`<br>`PUT /api/bureau-cashflow/{id}` → `updateBureauCashflowDetails`<br>`DELETE /api/bureau-cashflow/{id}` → `deleteBureauCashflowDetails` |
| 7 | **Underwriting Results** | `/api/underwriting` | `POST /api/underwriting` → `UnderwritingService.saveUnderwritingResult`<br>`GET /api/underwriting` → `getAllUnderwritingResults`<br>`GET /api/underwriting/{id}` → `getUnderwritingResultById`<br>`GET /api/underwriting/application/{applicationId}` → `getUnderwritingResultByApplicationId`<br>`PUT /api/underwriting/{id}` → `updateUnderwritingResult`<br>`DELETE /api/underwriting/{id}` → `deleteUnderwritingResult` |
| 8 | **EMI Calculations** | `/api/emi` | `POST /api/emi` → `EmiCalculationService.saveEmiCalculation`<br>`GET /api/emi` → `getAllEmiCalculations`<br>`GET /api/emi/{id}` → `getEmiCalculationById`<br>`GET /api/emi/application/{applicationId}` → `getEmiCalculationByApplicationId`<br>`PUT /api/emi/{id}` → `updateEmiCalculation`<br>`DELETE /api/emi/{id}` → `deleteEmiCalculation` |
| 9 | **Application History** *(append-only)* | `/api/application-history` | `POST /api/application-history` → `ApplicationHistoryService.addApplicationHistory`<br>`GET /api/application-history` → `getAllApplicationHistory`<br>`GET /api/application-history/{id}` → `getApplicationHistoryById`<br>`GET /api/application-history/application/{applicationId}` → `getHistoryByApplicationId` |

---

## 7. HTTP Status Codes & Error-Handling Strategy

| HTTP Status | Meaning | Trigger Condition |
|---|---|---|
| `200 OK` | Success | `GET`, `PUT`, `DELETE`, `OPTIONS` (or `204 No Content` for preflight) |
| `201 Created` | Created | Successful `POST` returning newly generated ID and saved object |
| `400 Bad Request` | Client Error | Malformed JSON (`JsonParseException`), invalid path ID, or `IllegalArgumentException` from validation services |
| `404 Not Found` | Missing Resource | Record not found for ID, or unregistered route |
| `405 Method Not Allowed` | Unsupported Verb | HTTP method not supported by the handler (e.g., `PUT`/`DELETE` on `/api/application-history`) |
| `409 Conflict` | Constraint Violation | Duplicate `application_id` on `employment_details` or `financial_details` |
| `500 Internal Server Error` | Server / DB Error | `SQLException` or unexpected runtime exception (sanitized; never exposes DB credentials or stack traces) |

---

## 8. Frontend-to-API Mapping (`frontend/wise.html`)

| Wizard Step / Feature in `wise.html` | `state.data` / Output | Target API Endpoint |
|---|---|---|
| Step 1 — Applicant & bank (`name`, `age`, `city`, `cityTier`, `customerType`, `etbVintageYears`, `etbProducts`) | `Applicant` | `POST /api/applicants` |
| Step 2 — Employment & income (`employmentType`, `employerCategory`, tenures, incomes, business metrics) | `EmploymentDetails` | `POST /api/employment` |
| Step 3 — Household FOIR & co-applicant (`monthlyRent`, `dependents`, EMIs, `defaultHistory`, `coApplicant`) | `FinancialDetails` | `POST /api/financial` |
| Step 4 — Facility & security (`loanType`, `loanAmount`, `tenureYears`, `interestRate`, `collateralType`, `collateralValue`) | `LoanApplication` | `POST /api/loan-applications` |
| Step 5 — Bureau & cash-flow (`creditScore`, inquiries, DPDs, card limit/outstanding, ABB, bounces, liquid assets) | `BureauCashflowDetails` | `POST /api/bureau-cashflow` |
| Step 6 — Run underwriting (`runUnderwriting(d)`) | `UnderwritingResult` | `POST /api/underwriting` |
| `computeEMI()` / What-if EMI summary | `EmiCalculation` | `POST /api/emi` |
| Application submission / status audit events | `ApplicationHistory` | `POST /api/application-history` |

---

## 9. Recommended Implementation Sequence

1. **Applicants Handler (`ApplicantHandler`)** — CRUD endpoints on `/api/applicants`.
2. **Loan Applications Handler (`LoanApplicationHandler`)** — CRUD + `/applicant/{applicantId}` on `/api/loan-applications`.
3. **Application Child Handlers** — `EmploymentHandler`, `FinancialHandler`, `BureauCashflowHandler`.
4. **Decision & Output Handlers** — `UnderwritingHandler`, `EmiCalculationHandler`, `ApplicationHistoryHandler` (append-only).
5. **Frontend Integration (`frontend/js/`)** — Optional async persistence hooks from `wise.html` after local underwriting runs.

---

## 10. Compiling and Starting the API Server (Windows PowerShell)

From `C:\Users\Lenovo\Desktop\New folder\LoanWise\backend`:

### Compile
```powershell
.\compile.bat
```

### Start the HTTP Server
```powershell
.\run.bat api
```
Or directly with `java`:
```powershell
java -cp "out;lib/*" loanwise.api.ApiServer
```

### Health Check
Open `http://localhost:8080/api/health` in a browser or run in PowerShell:
```powershell
Invoke-RestMethod -Uri "http://localhost:8080/api/health"
```
Press `Ctrl+C` in the terminal to stop the server gracefully.
