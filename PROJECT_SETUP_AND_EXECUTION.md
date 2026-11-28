# LoanWise — Project Setup and Execution Guide (Windows PowerShell)

Step-by-step instructions to set up, compile, start, verify, and stop the **LoanWise Underwriting Engine v3** full-stack application on Windows.

---

## 1. Required Software & Versions

| Software | Verified Version / Requirement | Purpose |
|---|---|---|
| **Java JDK** | Microsoft OpenJDK 21 (`21.0.12.1` or any Java 21 JDK) | Compiles and runs the Core Java HTTP server (`ApiServer`) and frontend static server (`jwebserver`) |
| **MySQL Server** | MySQL 8.x | Relational database (`loanwise`) storing all 8 tables |
| **MySQL Connector/J** | `mysql-connector-j-26.10.0.jar` (already in `backend/lib/`) | JDBC Type-4 driver connecting Java to MySQL 8 |
| **Web Browser** | Microsoft Edge / Google Chrome / Firefox | Displays `frontend/wise.html` |

---

## 2. Verify Java 21 Installation

Open **Windows PowerShell** and run:

```powershell
java -version
javac -version
jwebserver -version
```

Expected output shows Java `21.x.x`. If `javac` is not recognized, install Microsoft OpenJDK 21 and add `<JDK_HOME>\bin` to your Windows `PATH` environment variable.

---

## 3. Verify MySQL 8 Installation

Check that the MySQL 8 service is running in PowerShell:

```powershell
mysql --version
Get-Service -Name "*MySQL*"
```

If the MySQL service is stopped, start it via Windows Services (`services.msc`) or an elevated PowerShell prompt:

```powershell
Start-Service MySQL80
```

*(Note: Your MySQL service name may be `MySQL80` or `MySQL` depending on your installation.)*

---

## 4. Create the Database & Execute `database/loanwise.sql`

Navigate to the project directory and run the schema script in MySQL:

```powershell
cd "C:\Users\Lenovo\Desktop\New folder\LoanWise"
Get-Content "database\loanwise.sql" -Raw | mysql -u root -p
```

Or inside the MySQL client (`mysql -u root -p`):

```sql
SOURCE C:/Users/Lenovo/Desktop/New folder/LoanWise/database/loanwise.sql;
SHOW DATABASES;
USE loanwise;
SHOW TABLES;
```

Confirm all **8 tables** exist:
1. `applicants`
2. `loan_applications`
3. `employment_details`
4. `financial_details`
5. `bureau_cashflow_details`
6. `underwriting_results`
7. `emi_calculations`
8. `application_history`

---

## 5. Install MySQL Connector/J & Configure Credentials

### 5.1 Download MySQL Connector/J
Because third-party binary JARs are excluded from Git via `.gitignore`, download the official **Platform Independent ZIP Archive** from https://dev.mysql.com/downloads/connector/j/, extract it, and place `mysql-connector-j-<version>.jar` inside:

```text
C:\Users\Lenovo\Desktop\New folder\LoanWise\backend\lib\
```

### 5.2 Configure Database Environment Variables
`DatabaseConnection.java` reads credentials from environment variables (`LOANWISE_DB_URL`, `LOANWISE_DB_USER`, `LOANWISE_DB_PASSWORD`) and never stores hardcoded passwords.

Set them in your PowerShell session before starting the API server:

```powershell
$env:LOANWISE_DB_URL = "jdbc:mysql://localhost:3306/loanwise"
$env:LOANWISE_DB_USER = "root"
$env:LOANWISE_DB_PASSWORD = "your_mysql_password"
```

Alternatively, copy `backend\.env.example` to `backend\.env` (git-ignored) and fill in your local values. Never commit `.env` or real passwords.

---

## 6. Compile the Java Backend

From PowerShell:

```powershell
cd "C:\Users\Lenovo\Desktop\New folder\LoanWise\backend"
.\compile.bat
```

Expected output:
```text
Compilation succeeded. Output written to out\
```

---

## 7. Start the Java API Server (Terminal 1)

From `C:\Users\Lenovo\Desktop\New folder\LoanWise\backend`:

```powershell
.\run.bat api
```

Expected startup banner:
```text
====================================================
LoanWise API Server started
Base URL   : http://localhost:8080/api
Health URL : http://localhost:8080/api/health
Press Ctrl+C to stop gracefully.
====================================================
```

Keep Terminal 1 open while using the application.

---

## 8. Verify the API Health Endpoint

In a second PowerShell window, verify the API responds:

```powershell
Invoke-RestMethod -Uri "http://localhost:8080/api/health"
```

Expected response shows `success: True` and `data.status: "UP"`.

---

## 9. Start the Frontend HTTP Server (Terminal 2)

From `C:\Users\Lenovo\Desktop\New folder\LoanWise`:

```powershell
jwebserver -b 127.0.0.1 -p 5500 -d "C:\Users\Lenovo\Desktop\New folder\LoanWise\frontend"
```

Keep Terminal 2 open while using the application.

---

## 10. Open the Application in the Browser

Open your browser (or launch from PowerShell):

```powershell
Start-Process "http://127.0.0.1:5500/wise.html"
```

- **Frontend URL:** `http://127.0.0.1:5500/wise.html`
- **API Base URL:** `http://localhost:8080/api`
- **API Health URL:** `http://localhost:8080/api/health`

Look for the green **`API Online · :8080`** badge under **Saved files in MySQL**.

---

## 11. Stop Both Servers

- In **Terminal 1** (Java API server): press `Ctrl + C` — the JVM shutdown hook stops `HttpServer` cleanly (`LoanWise API Server stopped gracefully.`).
- In **Terminal 2** (`jwebserver`): press `Ctrl + C`.

---

## 12. Common Errors & Solutions

| Symptom | Cause | Solution |
|---|---|---|
| `API Offline` badge or `Cannot reach LoanWise API at http://localhost:8080/api` | Java API server is not running | Start Terminal 1 with `.\run.bat api` inside `backend\`. |
| `Address already in use: bind` on port `8080` or `5500` | Another process is already using port `8080` or `5500` | Find and stop the conflicting process (`Get-NetTCPConnection -LocalPort 8080`) or close the previous terminal. |
| `Database error (SQLState: 08S01)` | MySQL 8 service is not running | Start MySQL (`Start-Service MySQL80` or via `services.msc`). |
| `Database error (SQLState: 28000)` | Wrong or missing `LOANWISE_DB_*` credentials | Set `$env:LOANWISE_DB_USER` and `$env:LOANWISE_DB_PASSWORD` in PowerShell (or in git-ignored `backend\.env`) and restart `.\run.bat api`. |
| `Database error (SQLState: 42000)` / Unknown database `loanwise` | `database/loanwise.sql` has not been executed | Run `database/loanwise.sql` in MySQL 8, then retry. |
| Opening `wise.html` via `file:///` instead of `http://127.0.0.1:5500/wise.html` | Browser security restrictions on `file://` origin | Always serve `frontend/` via `jwebserver` and open `http://127.0.0.1:5500/wise.html`. |
