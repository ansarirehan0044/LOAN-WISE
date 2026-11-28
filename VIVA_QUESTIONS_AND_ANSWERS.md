# LoanWise — Viva Questions and Answers (55 Questions)

Prepared specifically for the **LoanWise Underwriting Engine v3** project (Core Java 21 + JDBC + MySQL 8 + REST APIs + HTML/JS Frontend).

---

## Section A: Core Java & OOP Concepts

**1. Which Java version does LoanWise use, and why?**  
LoanWise uses **Java 21 (Microsoft OpenJDK 21)** for long-term support, modern switch expressions, built-in `HttpServer`, and `jwebserver` for serving static frontend files.

**2. How are Object-Oriented Programming (OOP) principles used in LoanWise?**  
- **Encapsulation:** Model classes (`Applicant`, `LoanApplication`, etc.) keep fields `private` with public getters/setters.  
- **Abstraction:** `BaseApiHandler` abstracts HTTP method routing, CORS, and exception handling away from individual handlers.  
- **Inheritance:** All 9 handlers (`ApplicantHandler`, `HealthCheckHandler`, etc.) extend `BaseApiHandler`.  
- **Polymorphism:** Each subclass overrides `doGet()`, `doPost()`, `doPut()`, and `doDelete()`, invoked polymorphically by `BaseApiHandler.handle()`.

**3. Why did you use `BigDecimal` instead of `double` for money and interest rates?**  
`double` uses binary floating-point representation and can cause rounding inaccuracies (like `0.1 + 0.2 != 0.3`). `BigDecimal` gives exact decimal precision matching MySQL's `DECIMAL(15,2)` and `DECIMAL(5,2)` columns.

**4. Why is `DatabaseConnection` declared `public final class` with a private constructor?**  
Because it is a pure utility class providing static `getConnection()`. Making it `final` with a private constructor prevents unnecessary instantiation or subclassing.

**5. Why are `ValidationHelper` and `JdbcHelper` package-private (`final class` with no `public` modifier)?**  
They are internal helper utilities used only by classes inside `loanwise.service`, keeping the public API of the package clean.

**6. What is the purpose of `try-with-resources` in your Java code?**  
`try-with-resources` automatically closes `AutoCloseable` resources (`Connection`, `PreparedStatement`, `ResultSet`, `InputStream`, `OutputStream`) when the block exits, preventing memory and connection leaks even when exceptions occur.

**7. Why does `LoanApplication` use `LocalDateTime` for `applicationDate`?**  
`LocalDateTime` (from `java.time`) cleanly maps to MySQL's `DATETIME` via `Timestamp.valueOf(...)` and `ts.toLocalDateTime()`, and formats cleanly to ISO-8601 strings in `JsonUtil`.

**8. Why did you use `Integer` (wrapper) instead of `int` (primitive) for `coApplicantCreditScore` in `FinancialDetails`?**  
Because `co_applicant_credit_score` is nullable in `financial_details` (when `has_co_applicant` is `false`). Primitive `int` cannot hold `null`, whereas `Integer` can.

---

## Section B: JDBC, `PreparedStatement`, `ResultSet` & Exceptions

**9. Which JDBC driver is used in LoanWise and where is it placed?**  
`mysql-connector-j-26.10.0.jar`, placed in `backend/lib/` and included on the classpath via `-cp ".;lib/*"` and `-cp "out;lib/*"`.

**10. How does `DatabaseConnection.getConnection()` connect to MySQL securely?**  
It reads `LOANWISE_DB_URL`, `LOANWISE_DB_USER`, and `LOANWISE_DB_PASSWORD` from environment variables (with an optional git-ignored `.env` fallback) instead of hardcoding passwords, then calls `DriverManager.getConnection(url, user, password)` and throws a sanitized `SQLException` on failure.

**11. Why do all 8 services use `PreparedStatement` instead of `Statement`?**  
`PreparedStatement` precompiles SQL and binds parameters safely with `?` placeholders, preventing SQL injection and automatically handling quotes, decimals, dates, and `NULL`s.

**12. How do services retrieve auto-increment primary keys after an `INSERT`?**  
By passing `Statement.RETURN_GENERATED_KEYS` to `conn.prepareStatement(INSERT_SQL, Statement.RETURN_GENERATED_KEYS)`, then calling `stmt.getGeneratedKeys()` and reading `keys.getLong(1)`.

**13. How are SQL `NULL` values handled when inserting or updating optional columns?**  
- `ApplicantService`: `stmt.setNull(7, Types.VARCHAR)` when `etb_products` is null/blank.  
- `EmploymentService`: `stmt.setNull(3, Types.VARCHAR)` when `employer_category` is null/blank.  
- `FinancialService`: `stmt.setNull(11, Types.SMALLINT)` when `co_applicant_credit_score` is `null`.  
- `ApplicationHistoryService`: `stmt.setNull(3, Types.VARCHAR)` when `previous_status` is null/blank.

**14. How do you read a nullable integer like `co_applicant_credit_score` from `ResultSet`?**  
Using `rs.getObject("co_applicant_credit_score")`, checking `!= null`, and converting `((Number) obj).intValue()`. Using `rs.getInt()` directly would return `0` for SQL `NULL`.

**15. Why do services wrap `SQLException` with `sanitizeSqlException(...)`?**  
To preserve `SQLState` and `ErrorCode` for debugging while ensuring database credentials or sensitive internal details are never exposed in logs or HTTP responses.

**16. Why does your project not use a DAO package?**  
By architectural requirement, SQL operations are implemented directly inside the 8 service classes (`loanwise.service`) using JDBC to keep the Core Java codebase concise and straightforward.

**17. How did you verify JDBC connectivity before writing CRUD services?**  
Using `DatabaseConnectionTest.java`, which opened a connection via `DatabaseConnection.getConnection()`, checked `connection.isValid(5)`, printed `connection.getCatalog()` (`loanwise`), and verified `connection.isClosed()` after `try-with-resources`.

---

## Section C: MySQL 8, Schema Design & Normalization

**18. Why are there 8 tables in `database/loanwise.sql`?**  
Each table represents one distinct domain entity from the underwriting workflow: `applicants`, `loan_applications`, `employment_details`, `financial_details`, `bureau_cashflow_details`, `underwriting_results`, `emi_calculations`, and `application_history`.

**19. What is the difference between a primary key and a foreign key in LoanWise?**  
A primary key uniquely identifies each row inside a table (e.g., `applicant_id` in `applicants`), while a foreign key links a child row to a parent row (e.g., `loan_applications.applicant_id` referencing `applicants.applicant_id`).

**20. Why do `employment_details` and `financial_details` reference `application_id` instead of `applicant_id`?**  
Because an applicant's income, job, rent, or EMIs can change over time. Linking them to `application_id` ensures every loan application preserves an accurate snapshot at the time it was submitted.

**21. Why is there a `UNIQUE` constraint on `application_id` in `employment_details` and `financial_details`?**  
It enforces a strict 1-to-1 relationship so each loan application has at most one employment record and one financial record.

**22. How does your database satisfy normalization (1NF, 2NF, 3NF)?**  
- **1NF:** Atomic columns per entity (structured arrays like `factors_json` are stored as dedicated `JSON` payloads in `underwriting_results`).  
- **2NF:** All non-key columns depend entirely on their table's surrogate primary key (`applicant_id`, `application_id`, etc.).  
- **3NF:** Borrower identity lives only in `applicants`, facility details in `loan_applications`, employment in `employment_details`, and obligations in `financial_details`—eliminating transitive duplication.

**23. What does `ON DELETE CASCADE` do in `loanwise.sql`?**  
When an `applicants` row or `loan_applications` row is deleted, MySQL automatically deletes all dependent child rows (`loan_applications`, `employment_details`, `financial_details`, `bureau_cashflow_details`, `underwriting_results`, `emi_calculations`, and `application_history`).

**24. What `CHECK` constraints exist in `loanwise.sql`?**  
`age BETWEEN 18 AND 70`, `loan_amount > 0`, `tenure_years > 0`, `credit_score BETWEEN 300 AND 900`, `co_applicant_credit_score IS NULL OR BETWEEN 300 AND 900`, and `score BETWEEN 0 AND 100`.

**25. Why are `metrics_json`, `factors_json`, `penalties_json`, `hard_stops_json`, and `policy_notes_json` stored as `JSON` columns?**  
Because an underwriting decision produces nested structures (10 factor scores, variable-length penalties, hard-stops, and policy notes). MySQL 8 validates `JSON` syntax automatically and stores the complete audit snapshot.

**26. Why do `JSON` columns in `loanwise.sql` not have literal `DEFAULT '[]'` values?**  
In MySQL 8, `JSON` columns do not allow literal string defaults (which causes Error 1101). Instead, `etb_products` is `JSON NULL`, and `underwriting_results` JSON columns are `JSON NOT NULL` populated at insert time.

**27. Why do you add `INDEX`es on foreign key columns like `applicant_id` and `application_id`?**  
Indexes speed up `WHERE applicant_id = ?` and `WHERE application_id = ?` lookups and are required by InnoDB for efficient foreign-key checks and `ON DELETE CASCADE`.

---

## Section D: REST APIs, HTTP, JSON & Error Handling

**28. How does your backend serve HTTP requests without Spring Boot?**  
It uses Java's built-in `com.sun.net.httpserver.HttpServer` inside `ApiServer.java`, listening on `localhost:8080` with an 8-thread `ExecutorService` and a JVM shutdown hook.

**29. What is the standard JSON response format used across all endpoints?**  
`ApiResponse`: `{ "success": true/false, "message": "...", "data": ..., "error": null | { "code": "...", "details": "..." } }`.

**30. Which HTTP methods are used in LoanWise and what does each do?**  
- `GET`: Retrieve all records, one record by ID, or records by parent ID.  
- `POST`: Create a new record (returns `201 Created`).  
- `PUT`: Update an existing record by ID (returns `200 OK`).  
- `DELETE`: Delete a record by ID (returns `200 OK`).  
- `OPTIONS`: Handle browser CORS preflight checks (returns `204 No Content`).

**31. Explain the HTTP status codes returned by `BaseApiHandler` and the handlers.**  
- `200 OK` (read/update/delete success)  
- `201 Created` (create success)  
- `204 No Content` (`OPTIONS` preflight)  
- `400 Bad Request` (malformed JSON, validation error, invalid ID, invalid FK, invalid JSON column value)  
- `404 Not Found` (unknown route or missing record ID)  
- `405 Method Not Allowed` (e.g., `PUT`/`DELETE` on `/api/application-history`)  
- `409 Conflict` (duplicate `application_id` on `/api/employment` or `/api/financial`)  
- `500 Internal Server Error` (unexpected server or DB failure)

**32. How did you handle JSON parsing and serialization without external libraries?**  
With `JsonUtil.java`, a zero-dependency recursive-descent RFC 8259 JSON parser (`parseValue`, `parseObject`) and reflection-based POJO/Map/List serializer (`toJson`), plus `JsonParseException` for malformed JSON.

**33. What bug did live API testing uncover in `BaseApiHandler.java`, and how was it fixed?**  
Sending invalid JSON text (like `"not-valid-json"`) in `metricsJson` caused MySQL 8 to throw `SQLException` with `SQLState: 22001`, which initially returned `500`. Mapping `SQLState` `22001` and `22032` to `400 Bad Request` (`INVALID_JSON_VALUE`) fixed it.

**34. Why did `HttpUtil` need `matchesBaseContext(...)` in `com.sun.net.httpserver.HttpServer`?**  
Because `HttpServer.createContext("/api/applicants", ...)` uses prefix matching and would otherwise also match `/api/applicantsfoo`. `matchesBaseContext` verifies exact equality or a `/` boundary so unknown paths return `404`.

**35. What is CORS and how is it configured in LoanWise?**  
Cross-Origin Resource Sharing allows the frontend (`http://127.0.0.1:5500`) to call the backend (`http://localhost:8080/api`). `HttpUtil.applyStandardHeaders` sets `Access-Control-Allow-Origin: *`, allowed methods (`GET, POST, PUT, DELETE, OPTIONS`), and headers (`Content-Type, Accept`), and handles `OPTIONS` preflight with `204`.

---

## Section E: Frontend Integration & Underwriting Workflow

**36. Why did we create `frontend/js/api.js` instead of putting `fetch()` calls everywhere in `wise.html`?**  
To keep API configuration (`API_BASE_URL`), HTTP error handling (`ApiError`), payload mapping, and endpoint methods centralized and reusable without cluttering `wise.html`.

**37. How are field naming differences between `wise.html` and Java handled?**  
`api.js` translates them cleanly: for example, `state.data.existingEMI` maps to `existingEmi`, `state.data.creditCardEMI` maps to `creditCardEmi`, and `etbProducts` is sent as a JSON array on `POST`/`PUT` and parsed back via `JSON.parse()` on `GET`.

**38. What happens in MySQL when a user clicks "Run underwriting" in Step 6?**  
`LoanWiseApi.saveFullApplication(...)` runs in strict foreign-key order: `Applicant` → `LoanApplication` → `EmploymentDetails` → `FinancialDetails` → `BureauCashflowDetails` → `UnderwritingResult` → `EmiCalculation` → `ApplicationHistory`.

**39. How does the frontend prevent duplicate form submissions?**  
`state.saving` is set to `true` while async API calls are running, disabling the submit/save buttons (`Saving to MySQL…`) and ignoring concurrent clicks until `finally` resets `state.saving = false`.

**40. How does the frontend behave if the Java API server is stopped?**  
`LoanWiseApi.health()` catches the network `TypeError`, sets the badge to `API Offline`, and any save action shows a red banner (`Cannot reach LoanWise API at http://localhost:8080/api...`) without faking success or leaving the wizard.

**41. What is FOIR in LoanWise and how does it differ from simple DTI?**  
**FOIR** (Fixed Obligation to Income Ratio) puts `(existing EMI + credit card EMI + new EMI + monthly rent + dependents × city-tier cost of living + other fixed obligations)` in the numerator divided by assessed/blended income, checked against product ceilings (70% personal/education, 75% auto, 80% home).

**42. What is LACR and ABB/EMI?**  
- **LACR (Liquid Asset Coverage Ratio):** `(Savings + Mutual Funds + FDs) ÷ Loan Amount`.  
- **ABB/EMI:** `6-month Average Bank Balance ÷ Proposed EMI` (3.0× or more is the top band).

**43. How does the co-applicant policy overlay work?**  
Income (`+80%` of co-applicant income) and bureau (`65/35` blend) are blended **only if both parties** have credit score ≥ 550 and `defaultHistory = "none"`. Otherwise averaging is blocked (`coApplicantStatus = "rejected"`).

**44. What is Haircut LTV?**  
Loan-to-Value calculated after discounting collateral by asset-class haircuts (financial 10%, residential 5%, commercial 15%, vehicle 20%) and checking against max LTV limits (90%, 80%, 70%, 65%).

**45. What is a hard-stop rule in LoanWise v3?**  
A policy rule (like default/settled history, DPD > 30 in 12m, > 2 EMI bounces, bureau < 450, FOIR above ceiling, missing collateral, LTV breach, ≥ 6 active loans) that caps the final score (e.g., ≤ 18–32) regardless of the weighted factor score.

**46. How is EMI calculated?**  
Using the reducing-balance annuity formula: `EMI = P × r × (1+r)^n / ((1+r)^n − 1)`, where `r = annualRate / 12 / 100` and `n = years × 12` (or `P / n` if `r = 0`).

**47. What happens when a user clicks "Save EMI scenario to MySQL" in the What-if tab?**  
`handleSaveSimulatorToDb()` sends the current EMI, total interest, and total payment to `POST /api/emi` (or `PUT /api/emi/{id}`) and logs an entry in `/api/application-history`.

**48. Why is `ApplicationHistoryService` append-only?**  
An audit log must preserve an immutable record of past actions and status changes (`SUBMITTED` → `UNDER_REVIEW` → `SCORED` / `APPROVED` / `REJECTED`). Allowing edits or deletes via API would compromise audit integrity, so `PUT` and `DELETE` return `405 Method Not Allowed`.

---

## Section F: Testing, Integrity & Design Decisions

**49. Why is `wise.html` served via `jwebserver` instead of double-clicking the file (`file:///`)?**  
Browsers treat `file://` as an opaque `null` origin and can block or restrict `fetch()` calls to `http://localhost:8080`. Serving `frontend/` via `jwebserver` on `http://127.0.0.1:5500` gives a clean HTTP origin.

**50. Why are records inserted in forward FK order and deleted in reverse FK order during testing?**  
Inserting requires parent rows (`applicants`, then `loan_applications`) to exist first to satisfy foreign keys; deleting child rows (`emi`, `underwriting`, `bureau-cashflow`, `financial`, `employment`) before parents ensures clean, explicit verification of every `DELETE` endpoint.

**51. How did you verify that all 8 REST APIs work end-to-end?**  
Both via automated HTTP tests (`API_TEST_REPORT.md`: 87/87 passed across valid CRUD, invalid inputs, `404`, `405`, `409`, and reverse cleanup) and live headless browser testing (`FRONTEND_INTEGRATION_REPORT.md`: 0 console errors).

**52. Why did the existing Desk chatbot remain disconnected from the backend and AI?**  
Per project scope and syllabus boundaries, the Desk chatbot (`botReply` in `wise.html`) is preserved strictly as a local rule-based visual dashboard element with zero backend/database/AI connections.

**53. What happens in MySQL when you delete a `LoanApplication` via `DELETE /api/loan-applications/{id}`?**  
The `loan_applications` row is deleted, and all child rows referencing that `application_id` (including `employment_details`, `financial_details`, `bureau_cashflow_details`, `underwriting_results`, `emi_calculations`, and `application_history`) are automatically removed by MySQL's `ON DELETE CASCADE`.

**54. How is invalid path input like `GET /api/applicants/abc` handled?**  
`HttpUtil.parsePositiveId()` catches `NumberFormatException` (or `<= 0`) and throws `IllegalArgumentException`, which `BaseApiHandler` turns into `400 Bad Request` (`VALIDATION_ERROR`).

**55. What happens when `PUT /api/applicants/{id}` is called for an ID that does not exist?**  
`ApplicantService.updateApplicant()` returns `false` (`0` rows affected), and `ApplicantHandler` responds with `404 Not Found` (`"Applicant with ID ... not found."`).
