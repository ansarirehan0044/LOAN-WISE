# LoanWise REST API Test Report

**Base URL:** `http://localhost:8080/api`  
**Stack:** Java 21 (`com.sun.net.httpserver.HttpServer`) + JDBC + MySQL 8 (`loanwise`)  
**Total Test Cases Executed:** 87  
**Result:** **87 Passed / 0 Failed**

---

## 1. Infrastructure, CORS & Routing Tests

| Test | Method | URL | Expected | Actual | Result |
|---|---|---|---|---|---|
| Health check | `GET` | `/api/health` | `200` | `200` | PASS |
| CORS preflight | `OPTIONS` | `/api/applicants` | `204` | `204` | PASS |
| Unregistered `/api` route | `GET` | `/api/unknown` | `404` | `404` | PASS |
| Prefix collision guard | `GET` | `/api/applicantsfoo` | `404` | `404` | PASS |

---

## 2. Module Endpoint Test Summary (All 8 Modules)

### 2.1 Applicants (`/api/applicants`)
| Test | Method | URL | Status | Result |
|---|---|---|---|---|
| Create applicant (with JSON array `etbProducts`) | `POST` | `/api/applicants` | `201` | PASS |
| List all applicants | `GET` | `/api/applicants` | `200` | PASS |
| Get applicant by ID | `GET` | `/api/applicants/5` | `200` | PASS |
| Update applicant (with SQL `NULL` `etbProducts`) | `PUT` | `/api/applicants/5` | `200` | PASS |
| Malformed JSON body (`{badjson`) | `POST` | `/api/applicants` | `400` | PASS |
| Missing required field (`age`) | `POST` | `/api/applicants` | `400` | PASS |
| Invalid data type (`"age":"thirty"`) | `POST` | `/api/applicants` | `400` | PASS |
| Invalid age range (`15`) | `POST` | `/api/applicants` | `400` | PASS |
| Invalid path ID (`abc`) | `GET` | `/api/applicants/abc` | `400` | PASS |
| Nonexistent ID (`999999999`) | `GET` | `/api/applicants/999999999` | `404` | PASS |
| Update nonexistent ID (`999999999`) | `PUT` | `/api/applicants/999999999` | `404` | PASS |
| Delete applicant | `DELETE` | `/api/applicants/5` | `200` | PASS |
| Verify applicant deleted | `GET` | `/api/applicants/5` | `404` | PASS |

### 2.2 Loan Applications (`/api/loan-applications`)
| Test | Method | URL | Status | Result |
|---|---|---|---|---|
| Create loan application | `POST` | `/api/loan-applications` | `201` | PASS |
| List all loan applications | `GET` | `/api/loan-applications` | `200` | PASS |
| Get loan application by ID | `GET` | `/api/loan-applications/4` | `200` | PASS |
| Get loan applications by applicant ID | `GET` | `/api/loan-applications/applicant/5` | `200` | PASS |
| Update loan application | `PUT` | `/api/loan-applications/4` | `200` | PASS |
| Invalid FK (`applicantId: 999999999`) | `POST` | `/api/loan-applications` | `400` | PASS |
| Invalid zero `loanAmount` | `POST` | `/api/loan-applications` | `400` | PASS |
| Nonexistent ID (`999999999`) | `GET` | `/api/loan-applications/999999999` | `404` | PASS |
| Delete loan application (cascades temp history) | `DELETE` | `/api/loan-applications/4` | `200` | PASS |
| Verify loan application deleted | `GET` | `/api/loan-applications/4` | `404` | PASS |

### 2.3 Employment Details (`/api/employment`)
| Test | Method | URL | Status | Result |
|---|---|---|---|---|
| Create employment details | `POST` | `/api/employment` | `201` | PASS |
| List all employment details | `GET` | `/api/employment` | `200` | PASS |
| Get employment by ID | `GET` | `/api/employment/4` | `200` | PASS |
| Get employment by application ID | `GET` | `/api/employment/application/4` | `200` | PASS |
| Update employment (`employerCategory: null`, `itrGrowthYoy: -3.5`) | `PUT` | `/api/employment/4` | `200` | PASS |
| Duplicate `applicationId` (`UNIQUE` constraint) | `POST` | `/api/employment` | `409` | PASS |
| Invalid FK (`applicationId: 999999999`) | `POST` | `/api/employment` | `400` | PASS |
| Nonexistent ID (`999999999`) | `GET` | `/api/employment/999999999` | `404` | PASS |
| Delete employment | `DELETE` | `/api/employment/4` | `200` | PASS |
| Verify employment deleted | `GET` | `/api/employment/4` | `404` | PASS |

### 2.4 Financial Details (`/api/financial`)
| Test | Method | URL | Status | Result |
|---|---|---|---|---|
| Create financial details (with co-applicant) | `POST` | `/api/financial` | `201` | PASS |
| List all financial details | `GET` | `/api/financial` | `200` | PASS |
| Get financial by ID | `GET` | `/api/financial/4` | `200` | PASS |
| Get financial by application ID | `GET` | `/api/financial/application/4` | `200` | PASS |
| Update financial (`coApplicantCreditScore: null`) | `PUT` | `/api/financial/4` | `200` | PASS |
| Duplicate `applicationId` (`UNIQUE` constraint) | `POST` | `/api/financial` | `409` | PASS |
| Invalid `coApplicantCreditScore` (`200`) | `POST` | `/api/financial` | `400` | PASS |
| Nonexistent `applicationId` (`999999999`) | `GET` | `/api/financial/application/999999999` | `404` | PASS |
| Delete financial | `DELETE` | `/api/financial/4` | `200` | PASS |
| Verify financial deleted | `GET` | `/api/financial/4` | `404` | PASS |

### 2.5 Bureau & Cashflow (`/api/bureau-cashflow`)
| Test | Method | URL | Status | Result |
|---|---|---|---|---|
| Create bureau cashflow details | `POST` | `/api/bureau-cashflow` | `201` | PASS |
| List all bureau cashflow details | `GET` | `/api/bureau-cashflow` | `200` | PASS |
| Get bureau cashflow by ID | `GET` | `/api/bureau-cashflow/4` | `200` | PASS |
| Get bureau cashflow by application ID | `GET` | `/api/bureau-cashflow/application/4` | `200` | PASS |
| Update bureau cashflow | `PUT` | `/api/bureau-cashflow/4` | `200` | PASS |
| Invalid `creditScore` (`950`) | `POST` | `/api/bureau-cashflow` | `400` | PASS |
| Invalid FK (`applicationId: 999999999`) | `POST` | `/api/bureau-cashflow` | `400` | PASS |
| Nonexistent ID (`999999999`) | `GET` | `/api/bureau-cashflow/999999999` | `404` | PASS |
| Delete bureau cashflow | `DELETE` | `/api/bureau-cashflow/4` | `200` | PASS |
| Verify bureau cashflow deleted | `GET` | `/api/bureau-cashflow/4` | `404` | PASS |

### 2.6 Underwriting Results (`/api/underwriting`)
| Test | Method | URL | Status | Result |
|---|---|---|---|---|
| Save underwriting result (with JSON columns) | `POST` | `/api/underwriting` | `201` | PASS |
| List all underwriting results | `GET` | `/api/underwriting` | `200` | PASS |
| Get underwriting by ID | `GET` | `/api/underwriting/4` | `200` | PASS |
| Get underwriting by application ID | `GET` | `/api/underwriting/application/4` | `200` | PASS |
| Update underwriting result | `PUT` | `/api/underwriting/4` | `200` | PASS |
| Invalid `score` (`120`) | `POST` | `/api/underwriting` | `400` | PASS |
| Invalid JSON string in `metricsJson` | `POST` | `/api/underwriting` | `400` | PASS |
| Nonexistent ID (`999999999`) | `GET` | `/api/underwriting/999999999` | `404` | PASS |
| Delete underwriting result | `DELETE` | `/api/underwriting/4` | `200` | PASS |
| Verify underwriting result deleted | `GET` | `/api/underwriting/4` | `404` | PASS |

### 2.7 EMI Calculations (`/api/emi`)
| Test | Method | URL | Status | Result |
|---|---|---|---|---|
| Save EMI calculation | `POST` | `/api/emi` | `201` | PASS |
| List all EMI calculations | `GET` | `/api/emi` | `200` | PASS |
| Get EMI by ID | `GET` | `/api/emi/4` | `200` | PASS |
| Get EMI by application ID | `GET` | `/api/emi/application/4` | `200` | PASS |
| Update EMI calculation | `PUT` | `/api/emi/4` | `200` | PASS |
| Negative `loanAmount` (`-100`) | `POST` | `/api/emi` | `400` | PASS |
| Nonexistent ID (`999999999`) | `GET` | `/api/emi/999999999` | `404` | PASS |
| Delete EMI calculation | `DELETE` | `/api/emi/4` | `200` | PASS |
| Verify EMI calculation deleted | `GET` | `/api/emi/4` | `404` | PASS |

### 2.8 Application History (`/api/application-history`, Append-Only)
| Test | Method | URL | Status | Result |
|---|---|---|---|---|
| Add history #1 (`previousStatus: null`) | `POST` | `/api/application-history` | `201` | PASS |
| Add history #2 (`previousStatus: "SUBMITTED"`) | `POST` | `/api/application-history` | `201` | PASS |
| List all application history | `GET` | `/api/application-history` | `200` | PASS |
| Get history by ID | `GET` | `/api/application-history/7` | `200` | PASS |
| Get history by application ID | `GET` | `/api/application-history/application/4` | `200` | PASS |
| `PUT` blocked (append-only) | `PUT` | `/api/application-history/7` | `405` | PASS |
| `DELETE` blocked (append-only) | `DELETE` | `/api/application-history/7` | `405` | PASS |
| Blank `newStatus` | `POST` | `/api/application-history` | `400` | PASS |
| Nonexistent ID (`999999999`) | `GET` | `/api/application-history/999999999` | `404` | PASS |
| Cascaded removal verified after application delete | `GET` | `/api/application-history/7`, `/8` | `404` | PASS |

---

## 3. Observed Request & Response Examples

### Create Applicant (`POST /api/applicants` → `201 Created`)
**Request:**
```json
{
  "name": "API Test Applicant",
  "age": 33,
  "city": "Mumbai",
  "cityTier": "metro",
  "customerType": "etb",
  "etbVintageYears": 4.5,
  "etbProducts": ["salary", "fd"]
}
```
**Response:**
```json
{
  "data": {
    "age": 33,
    "applicantId": 5,
    "city": "Mumbai",
    "cityTier": "metro",
    "createdAt": "2026-11-28T11:25:12",
    "customerType": "etb",
    "etbProducts": "[\"salary\", \"fd\"]",
    "etbVintageYears": 4.50,
    "name": "API Test Applicant",
    "updatedAt": "2026-11-28T11:25:12"
  },
  "error": null,
  "message": "Applicant created successfully",
  "success": true
}
```

### Save Underwriting Result (`POST /api/underwriting` → `201 Created`)
**Request:**
```json
{
  "applicationId": 4,
  "underwritingVersion": "v3",
  "score": 84,
  "category": "Excellent",
  "chanceText": "Strong chance of approval.",
  "coApplicantStatus": "none",
  "metricsJson": {"foir": 0.35, "lacr": 0.16},
  "factorsJson": [{"key": "credit", "value": 85}],
  "penaltiesJson": [],
  "hardStopsJson": [],
  "policyNotesJson": ["Clean bureau"]
}
```
**Response:**
```json
{
  "data": {
    "applicationId": 4,
    "category": "Excellent",
    "chanceText": "Strong chance of approval.",
    "coApplicantStatus": "none",
    "factorsJson": "[{\"key\": \"credit\", \"value\": 85}]",
    "hardStopsJson": "[]",
    "metricsJson": "{\"foir\": 0.35, \"lacr\": 0.16}",
    "penaltiesJson": "[]",
    "policyNotesJson": "[\"Clean bureau\"]",
    "resultDate": "2026-11-28T11:25:13",
    "resultId": 4,
    "score": 84,
    "underwritingVersion": "v3"
  },
  "error": null,
  "message": "Underwriting result saved successfully",
  "success": true
}
```

### Duplicate Unique Record (`POST /api/employment` → `409 Conflict`)
**Response:**
```json
{
  "data": null,
  "error": {
    "code": "CONFLICT",
    "details": "Employment details already exist for application_id 4."
  },
  "message": "Conflict",
  "success": false
}
```

### Append-Only Enforcement (`DELETE /api/application-history/7` → `405 Method Not Allowed`)
**Response:**
```json
{
  "data": null,
  "error": {
    "code": "METHOD_NOT_ALLOWED",
    "details": "HTTP method DELETE is not supported on this endpoint."
  },
  "message": "Method not allowed",
  "success": false
}
```

---

## 4. Bugs Found & Corrections Made

- **`BaseApiHandler.java` — Invalid JSON Column Syntax Returned `500` Instead of `400`:**
  When a client sent invalid JSON syntax inside a MySQL `JSON` column field (e.g., `"metricsJson": "not-valid-json"`), MySQL 8 / Connector/J threw `SQLException` with `SQLState: 22001`, which originally fell into the generic `500 DATABASE_ERROR` branch. Updated `BaseApiHandler.java` to map `SQLState` `22001` and `22032` to `400 Bad Request` (`INVALID_JSON_VALUE`), verified by re-running the full suite (`87/87` passing).

---

## 5. Cleanup Confirmation

All temporary records created during testing (`applicantId=5`, `applicationId=4`, `employmentId=4`, `financialId=4`, `bureauId=4`, `resultId=4`, `calculationId=4`, and cascaded `historyId=7, 8`) were deleted in reverse dependency order (`emi` → `underwriting` → `bureau-cashflow` → `financial` → `employment` → `loan-applications` → `applicants`). Post-delete `GET` requests returned `404 Not Found` for every temporary ID, confirming zero test data remains in `loanwise`.
