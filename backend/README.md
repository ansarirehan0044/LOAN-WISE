# LoanWise Java Backend Foundation

Core Java object-oriented foundation for the **LoanWise — Underwriting Engine v3** PBL project.  
This module currently provides pure POJO model classes, input validation services, and a standalone `Main` verification entry point with **no JDBC, database, HTTP/API, or AI dependencies**.

---

## 1. Package & Folder Organization

```text
backend/
├── compile.bat                     # Windows script to compile with lib/* on classpath
├── config/                         # Reserved for future DB/app configuration files
├── lib/                            # Place MySQL Connector/J JAR here (see lib/README.txt)
│   └── README.txt                  # JDBC driver placement instructions
├── README.md                       # Backend architecture and JDBC setup guide
├── run.bat                         # Windows script to run Main with out;lib/* classpath
└── src/
    └── loanwise/
        ├── Main.java               # Standalone instantiation & validation demo
        ├── model/                  # Domain models mapped to database/loanwise.sql
        │   ├── Applicant.java
        │   ├── ApplicationHistory.java
        │   ├── BureauCashflowDetails.java
        │   ├── EmiCalculation.java
        │   ├── EmploymentDetails.java
        │   ├── FinancialDetails.java
        │   ├── LoanApplication.java
        │   └── UnderwritingResult.java
        └── service/                # Input validation services (no underwriting logic)
            ├── ApplicantValidationService.java
            ├── BureauCashflowValidationService.java
            ├── EmiCalculationValidationService.java
            ├── EmploymentValidationService.java
            ├── FinancialValidationService.java
            ├── LoanApplicationValidationService.java
            └── ValidationHelper.java
```

### Package Responsibilities
- **`loanwise`**: Application entry point (`Main.java`).
- **`loanwise.model`**: Plain Java classes representing the 8 entities in `database/loanwise.sql`, complete with fields, constructors, getters/setters, and `toString()`.
- **`loanwise.service`**: Validation classes that verify field ranges, required values, and frontend-supported enums before persistence. Existing underwriting formulas remain untouched in `frontend/wise.html`.

---

## 2. Model Classes (`loanwise.model`)

| Class | Purpose |
|---|---|
| `Applicant` | Stores borrower identity (`name`, `age`, `city`, `cityTier`) and existing bank relationship (`customerType`, `etbVintageYears`, `etbProducts`). |
| `LoanApplication` | Stores facility request and collateral details (`loanType`, `loanAmount`, `tenureYears`, `interestRate`, `collateralType`, `collateralValue`, `applicationDate`, `applicationStatus`). |
| `EmploymentDetails` | Stores per-application employment classification (`salaried`, `self-employed`, `unemployed`), employer tier, tenures, monthly/other income, and self-employed turnover/NPM/ITR metrics. |
| `FinancialDetails` | Stores per-application household FOIR inputs (`monthlyRent`, `dependents`, `existingEmi`, `creditCardEmi`, `otherFixedObligations`, `activeLoansCount`, `defaultHistory`) and optional co-applicant data. |
| `BureauCashflowDetails` | Stores credit bureau metrics (`creditScore`, 6-month inquiries, 12m/24m DPD, credit card limit/outstanding) and cash-flow/liquidity balances (`averageBankBalance`, `emiBounces6m`, `savingsBalance`, `mutualFunds`, `fixedDeposits`). |
| `UnderwritingResult` | Stores deterministic `v3` decision outputs (`score`, `category`, `chanceText`, `coApplicantStatus`, `resultDate`) and structured JSON strings (`metricsJson`, `factorsJson`, `penaltiesJson`, `hardStopsJson`, `policyNotesJson`). |
| `EmiCalculation` | Stores calculated repayment outputs (`loanAmount`, `interestRate`, `tenureYears`, `emi`, `totalInterest`, `totalPayment`, `calculationDate`). |
| `ApplicationHistory` | Stores audit trail entries (`actionDescription`, `previousStatus`, `newStatus`, `actionTimestamp`) across an application's lifecycle. |

---

## 3. Service Classes (`loanwise.service`)

| Class | Purpose |
|---|---|
| `ApplicantValidationService` | Validates `Applicant`: non-blank `name`, `age` (18–70), `cityTier` (`metro`/`tier2`/`tier3`), `customerType` (`etb`/`ntb`), and non-negative `etbVintageYears`. |
| `LoanApplicationValidationService` | Validates `LoanApplication`: `loanType` (`personal`/`home`/`auto`/`education`), positive `loanAmount` and `tenureYears`, non-negative `interestRate`, valid `collateralType`, and non-negative `collateralValue`. |
| `EmploymentValidationService` | Validates `EmploymentDetails`: `employmentType` (`salaried`/`self-employed`/`unemployed`), non-negative `otherIncome`, salaried fields (`employerCategory`, tenures, `monthlyIncome`), and self-employed fields (`businessVintageYears`, `annualTurnover`). |
| `FinancialValidationService` | Validates `FinancialDetails`: non-negative obligations, counts, valid `defaultHistory` (`none`/`settled`/`written_off`), and co-applicant score (300–900), income, and default history. |
| `BureauCashflowValidationService` | Validates `BureauCashflowDetails`: `creditScore` (300–900) and non-negative inquiries, DPD, card balances, ABB, EMI bounces, and liquid asset balances. |
| `EmiCalculationValidationService` | Validates `EmiCalculation`: positive `loanAmount` and `tenureYears`, and non-negative `interestRate`, `emi`, `totalInterest`, and `totalPayment`. |
| `ValidationHelper` | Package-private shared helper methods (`requireNonBlank`, `requireInSet`, `requirePositive`, `requireNonNegative`, `requireNonNegativeInt`, `requireRange`). |

Each public service exposes:
- `List<String> validate(T entity)` — returns a list of error messages (empty when valid).
- `boolean isValid(T entity)` — returns `true` when `validate(entity)` has no errors.

---

## 4. Mapping Between Java Models and MySQL Tables

The 8 Java models in `loanwise.model` map directly to the 8 InnoDB tables in `../database/loanwise.sql`:

| Java Model | MySQL Table | Primary Key | Foreign Key & Cardinality |
|---|---|---|---|
| `Applicant` | `applicants` | `applicant_id` | Root entity (`1` applicant → many `loan_applications`) |
| `LoanApplication` | `loan_applications` | `application_id` | `applicant_id → applicants(applicant_id)` (Many-to-1) |
| `EmploymentDetails` | `employment_details` | `employment_id` | `application_id → loan_applications(application_id)` (`UNIQUE`, 1-to-1 per application) |
| `FinancialDetails` | `financial_details` | `financial_id` | `application_id → loan_applications(application_id)` (`UNIQUE`, 1-to-1 per application) |
| `BureauCashflowDetails` | `bureau_cashflow_details` | `bureau_id` | `application_id → loan_applications(application_id)` (Application-scoped) |
| `UnderwritingResult` | `underwriting_results` | `result_id` | `application_id → loan_applications(application_id)` (1-to-Many) |
| `EmiCalculation` | `emi_calculations` | `calculation_id` | `application_id → loan_applications(application_id)` (1-to-Many) |
| `ApplicationHistory` | `application_history` | `history_id` | `application_id → loan_applications(application_id)` (1-to-Many) |

---

## 5. JDBC Setup & Classpath Guide (Windows / Java 21)

### 5.1 Required JDBC Driver Location
Place the **MySQL Connector/J** JAR file (for MySQL 8, e.g. `mysql-connector-j-8.4.0.jar`) inside:

```text
C:\Users\Lenovo\Desktop\New folder\LoanWise\backend\lib\
```

*(Note: `backend/lib/` is currently prepared with `README.txt` only; no JAR is bundled yet, and no credentials or database connection code are configured.)*

### 5.2 Configured Classpath Locations
The project classpath is preconfigured for `backend/lib/*` in two ways:
- **IDE (`.vscode/settings.json`):** Maps `backend/src` as source root, `backend/out` as output path, and `backend/lib/**/*.jar` as referenced libraries.
- **Windows Scripts:** `backend/compile.bat` and `backend/run.bat` include `lib/*` on the compile and runtime classpaths automatically.

### 5.3 Compile Java Files With the JDBC Driver (Windows)

Run from inside `C:\Users\Lenovo\Desktop\New folder\LoanWise\backend`:

**Option A — Using the prepared script:**
```cmd
compile.bat
```

**Option B — Direct `javac` command (CMD or PowerShell):**
```powershell
if not exist out mkdir out
javac -cp ".;lib/*" -d out src\loanwise\model\*.java src\loanwise\service\*.java src\loanwise\Main.java
```

*(PowerShell note: if using PowerShell to create `out`, run `New-Item -ItemType Directory -Force -Path out | Out-Null` first, then run the same `javac` command.)*

### 5.4 Run Java Files With the JDBC Driver (Windows)

Run from inside `C:\Users\Lenovo\Desktop\New folder\LoanWise\backend`:

**Option A — Using the prepared script:**
```cmd
run.bat
```

**Option B — Direct `java` command (CMD or PowerShell):**
```powershell
java -cp "out;lib/*" loanwise.Main
```

**What this does right now:**
- Compiles all classes in `loanwise.model`, `loanwise.service`, and `loanwise.Main` into `backend/out/` with `backend/lib/*` on the classpath (works both before and after dropping the MySQL Connector/J JAR into `backend/lib/`).
- Runs `loanwise.Main`, which instantiates all 8 model objects with sample data, validates them via the 6 validation services, and prints the result to the console—without opening any database connection or executing SQL.

---

## 6. Future Manual Integration Sequence

When you are ready to connect the backend to MySQL and the frontend, follow this order:

1. **MySQL Database Setup**
   - Install/start MySQL 8 and execute `database/loanwise.sql` to create the `loanwise` schema and its 8 tables.
2. **JDBC Driver Setup**
   - Download the MySQL Connector/J `.jar` file and place it in `backend/lib/`.
   - Include `lib/*` on the compile/runtime classpath (`-cp "out;lib/*"` on Windows or `-cp "out:lib/*"` on Linux/macOS).
3. **JDBC Connection Implementation**
   - Store database URL, username, and password in `backend/config/` (for example, a `db.properties` file, keeping credentials out of version control).
   - Create a dedicated connection utility class (e.g., `loanwise.util.DatabaseConnection`) using `java.sql.DriverManager` / `Connection`.
4. **DAO Implementation**
   - Add a `loanwise.dao` package (e.g., `ApplicantDao`, `LoanApplicationDao`, `EmploymentDetailsDao`, `FinancialDetailsDao`, `BureauCashflowDao`, `UnderwritingResultDao`, `EmiCalculationDao`, `ApplicationHistoryDao`) using `PreparedStatement` and transactions across application submission tables.
5. **API Development**
   - Expose REST/HTTP endpoints (e.g., `com.sun.net.httpserver.HttpServer` or a servlet/controller layer) that deserialize incoming JSON payloads into `loanwise.model` objects, run the `loanwise.service` validators, and persist records via the DAO layer.
6. **Frontend Integration**
   - Connect `frontend/wise.html` (or helper scripts in `frontend/js/`) to the backend API endpoints using `fetch()` while preserving the existing deterministic underwriting engine, UI, and rule-based chatbot.
