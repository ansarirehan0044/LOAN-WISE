# LoanWise Frontend-Backend Integration Report

**Frontend:** `frontend/wise.html` + `frontend/js/api.js`  
**Backend API Base URL:** `http://localhost:8080/api`  
**Java / DB Stack:** Core Java 21 (`com.sun.net.httpserver.HttpServer`) + JDBC + MySQL 8 (`loanwise`)

---

## 1. Files Created and Modified

- **Created:** `frontend/js/api.js` — Centralized REST client (`LoanWiseApi`) with `API_BASE_URL = "http://localhost:8080/api"`, reusable `get` / `post` / `put` / `del` `fetch()` helpers, `ApiError` handling (HTTP errors, JSON parsing, and server-unavailable detection), payload mappers for all 8 backend modules, `saveFullApplication(...)`, and `loadApplicationBundle(...)`.
- **Backup Preserved:** `frontend/wise.html.bak` — Exact byte-for-byte backup of the original `frontend/wise.html` (SHA-256 `C128062EE6336E8C5098822421688D253878B4D1410788503CF39A41F25CBB35`).
- **Modified:** `frontend/wise.html` — Loaded `js/api.js`, added non-intrusive `.api-notice` / `.api-pill` styles matching the existing palette, wired wizard submission, landing MySQL directory tables (Loan Applications & Applicants), Decision tab record actions + status updates + Application History table, and What-if EMI scenario saving.
- **Created:** `backend/FRONTEND_INTEGRATION_REPORT.md` (this report).

---

## 2. API Endpoints Connected

| Module | Endpoint(s) Connected | Frontend Action |
|---|---|---|
| **Health Check** | `GET /api/health` | Landing page API status badge (`API Online · :8080` / `API Offline`) |
| **Applicants** | `GET /api/applicants`, `GET /api/applicants/{id}`, `POST /api/applicants`, `PUT /api/applicants/{id}`, `DELETE /api/applicants/{id}` | Wizard submit, landing Applicants table, New loan for applicant, Delete applicant |
| **Loan Applications** | `GET /api/loan-applications`, `GET /api/loan-applications/{id}`, `POST /api/loan-applications`, `PUT /api/loan-applications/{id}`, `DELETE /api/loan-applications/{id}` | Wizard submit, landing Loan Applications table, View/Edit bundle, Status update, Delete application |
| **Employment** | `GET /api/employment/application/{applicationId}`, `POST /api/employment`, `PUT /api/employment/{id}` | Wizard Step 2 save/update & bundle load |
| **Financial** | `GET /api/financial/application/{applicationId}`, `POST /api/financial`, `PUT /api/financial/{id}` | Wizard Step 3 save/update & bundle load (`existingEMI` → `existingEmi`, `creditCardEMI` → `creditCardEmi`, nullable `coApplicantCreditScore`) |
| **Bureau & Cashflow** | `GET /api/bureau-cashflow/application/{applicationId}`, `POST /api/bureau-cashflow`, `PUT /api/bureau-cashflow/{id}` | Wizard Step 5 save/update & bundle load |
| **Underwriting** | `GET /api/underwriting/application/{applicationId}`, `POST /api/underwriting`, `PUT /api/underwriting/{id}` | Wizard Step 6 / Decision tab save & update |
| **EMI Calculations** | `GET /api/emi/application/{applicationId}`, `POST /api/emi`, `PUT /api/emi/{id}` | Wizard submit & What-if `"Save EMI scenario to MySQL"` |
| **Application History** | `GET /api/application-history/application/{applicationId}`, `POST /api/application-history` | Append-only audit events on submit, update, status change, and EMI save |

---

## 3. Request & Response Handling

- Requests send `Content-Type: application/json` and `Accept: application/json`.
- Responses parse the backend `{ "success", "message", "data", "error" }` envelope.
- Network failures throw `ApiError` (`SERVER_UNAVAILABLE`) and display clear error notices without navigating away or faking success.
- `state.saving` disables action buttons (`Saving to MySQL…` / `Saving…`) while requests are in flight to prevent duplicate submissions.

---

## 4. End-to-End Browser Testing Results

Tested in a live headless browser against `http://127.0.0.1:5500/wise.html` (`jwebserver`) and `http://localhost:8080/api` (`ApiServer` + MySQL 8 `loanwise`):

1. **Health & Directory Load:** `GET /api/health` returned `200`; `API Online · :8080` badge rendered with `Loan applications (0)` and `Applicants (0)`.
2. **Invalid Input Rejection:** Submitting with empty `Full name` displayed `"Please enter the applicant's full name before saving."` on Step 6 without faking success.
3. **Create Full Bundle:** Loaded `"Strong ETB salaried"`, changed name to `"UI Temp Applicant"` and city to `"Hyderabad"`, submitted Step 6 → created `Applicant #6`, `Application #5`, `Underwriting #5`, plus Employment, Financial, Bureau, EMI, and History `#9` (`Status SCORED`).
4. **Status Update & Application History:** Changed status to `UNDER_REVIEW` → `PUT /api/loan-applications/5` + `POST /api/application-history` updated status card and added row `#10` (`SCORED -> UNDER_REVIEW`).
5. **Save EMI Scenario:** Clicked `"Save EMI scenario to MySQL"` in `What-if & EMI` → saved `EMI Calculation #5 (₹16,488/mo)`.
6. **Edit & Re-underwrite:** Loaded `Application #5` via `"Edit"`, changed city to `"Chennai"`, re-submitted → updated existing DB records (`Applicant #6`, `Application #5`, `Underwriting #5`), appended History `#12`, and refreshed the Applicants table to show `Chennai`.
7. **Delete & Cleanup Verification:** Deleted `Application #5` (removed from `Loan applications (0)`), then deleted `Applicant #6` (removed from `Applicants (0)`). Zero temporary records remain in MySQL.
8. **Server-Unavailable Handling:** Stopped `ApiServer` (`:8080`), reloaded `wise.html` → showed `API Offline` badge; submitting Step 6 displayed `"Cannot reach LoanWise API at http://localhost:8080/api. Ensure the Java server is running (run.bat api)."` without faking success.
9. **Browser Console Errors:** `0` console errors across all online and offline checks. *(UI note: on narrow viewports `<920px`, `.sidebar` with `Exit desk` is hidden by existing responsive CSS in favor of `.mob-tabs`.)*

---

## 5. Compilation & Preservation Verification

- **Java Compilation (`compile.bat`):** Exit code `0` (`Compilation succeeded. Output written to out\`).
- **JS Syntax (`node --check`):** `frontend/js/api.js` and `frontend/wise.html` inline script both exited `0`.
- **Database Schema Preserved:** `database/loanwise.sql` SHA-256 confirmed unchanged (`F9AB3B91315854701E7D1CB83FFD2020D6B7CFF1C0C53A7E6E10CA54148677EE`).
- **Backup Preserved:** `frontend/wise.html.bak` SHA-256 confirmed `C128062EE6336E8C5098822421688D253878B4D1410788503CF39A41F25CBB35`.
- **UI & Chatbot Preservation:** Existing layout, styling, underwriting calculations, and both visual chatbot elements (`Desk` tab and floating `Desk` launcher) remain unchanged; **no AI integration, chatbot backend, or chatbot DB storage was added**.
