# LoanWise — GitHub Upload Security Report

**Project Path:** `C:\Users\Lenovo\Desktop\New folder\LoanWise`  
**Audit Date:** 2026-11-28  
**Suggested Repository Name:** `LoanWise-Underwriting-Engine`  
**Suggested Description:** `A Java Core and JDBC based Loan Underwriting Engine with MySQL 8, REST APIs, and an integrated web frontend.`

---

## 1. Security Audit Results

- **Audit Outcome:** **PASS — Safe to commit** (no real passwords, API keys, tokens, certificates, `.env` files, or real user database dumps are staged).
- **Files Scanned:** All `63` non-binary text/source files across `frontend/`, `backend/src/`, `backend/`, and `database/` (including hidden files/directories).
- **Types of Confidential Information Checked:**
  - API keys (`AIza...`, `sk-...`, `AKIA...`, generic `api_key` / `apikey`)
  - Database passwords & JDBC credential strings
  - GitHub / OAuth / authentication tokens (`ghp_...`, `github_pat_...`, `client_secret`, `auth_token`)
  - Private keys & certificates (`*.pem`, `*.key`, `*.p12`, `*.pfx`, `BEGIN ... PRIVATE KEY`)
  - `.env` files, `.properties` files, local backups (`*.bak`), logs (`*.log`), and SQL data dumps
  - Hardcoded secrets in Java, JS, HTML, SQL, and Markdown documentation

---

## 2. Findings & Secret Remediation

1. **Hardcoded MySQL Password Removed (`backend/src/loanwise/config/DatabaseConnection.java`):**
   - **Finding:** Line 14 originally contained a hardcoded local MySQL password literal.
   - **Remediation:** Removed the hardcoded password completely and refactored `DatabaseConnection.java` to resolve configuration via environment variables (`LOANWISE_DB_URL`, `LOANWISE_DB_USER`, `LOANWISE_DB_PASSWORD`) with safe non-sensitive defaults only for `LOANWISE_DB_URL` (`jdbc:mysql://localhost:3306/loanwise`) and `LOANWISE_DB_USER` (`root`), plus an optional fallback to a git-ignored local `.env` file. No password default exists in code.
2. **Environment Template Added (`backend/.env.example`):**
   - Added placeholder-only template (`LOANWISE_DB_URL=jdbc:mysql://localhost:3306/loanwise`, `LOANWISE_DB_USER=your_mysql_username`, `LOANWISE_DB_PASSWORD=your_mysql_password`).
3. **Documentation Updated:**
   - Updated `README.md`, `PROJECT_SETUP_AND_EXECUTION.md`, `FINAL_PROJECT_AUDIT.md`, and `VIVA_QUESTIONS_AND_ANSWERS.md` to document setting `LOANWISE_DB_*` environment variables and downloading MySQL Connector/J manually into `backend/lib/`.

---

## 3. `.gitignore` Configuration & Excluded Files

Created root `.gitignore` excluding:
- **Secrets & Env:** `.env`, `.env.*` (except `!.env.example` and `!backend/.env.example`), `*.properties`, `credentials.json`, `secrets.json`, `*.secrets`
- **Keys & Certificates:** `*.pem`, `*.key`, `*.p12`, `*.pfx`, `*.crt`, `*.cer`, `*.jks`, `*.keystore`
- **Build Outputs & Third-Party JARs:** `*.class`, `out/`, `backend/out/`, `bin/`, `target/`, `build/`, `backend/lib/*.jar` (`mysql-connector-j-26.10.0.jar` is kept locally on disk so `compile.bat` / `run.bat` continue working, and excluded from GitHub)
- **Backups, Logs & Data Dumps:** `*.bak`, `frontend/wise.html.bak`, `*.log`, `*.tmp`, `*.temp`, `*.dump`, `*dump*.sql`, `*backup*.sql`
- **IDE & OS Files:** `.vscode/`, `.idea/`, `*.iml`, `.DS_Store`, `Thumbs.db`, `Desktop.ini`

---

## 4. Git History & Secret-Scanning Status

- **Git Repository Status:** Newly initialized (`git init -b main`). No prior `.git` history existed in `LoanWise/` or its parent folder, so no historical credentials were committed.
- **Secret-Scanning Tools & Limitations:** Automated external scanners (`gitleaks`, `trufflehog`, `gh`) are not installed on this machine. A thorough PowerShell regex and manual file scan was performed across all staged candidate files; only documentation/template placeholders (`your_mysql_password`) matched.
- **Frontend & Chatbot Security Check:** Verified `frontend/wise.html` and `frontend/js/api.js` contain no API keys, no database credentials, no AI endpoints, and preserve the visual-only local Desk chatbot.

---

## 5. Compilation & Staged Files Summary

- **Java Compilation (`backend/compile.bat`):** Exit code `0` (`Compilation succeeded. Output written to out\`).
- **JavaScript Syntax (`node --check`):** `frontend/js/api.js` and `frontend/wise.html` inline JS both exited `0`.
- **Total Files Prepared for Commit:** `64` files (`63` audited project files + `GITHUB_UPLOAD_SECURITY_REPORT.md`):
  - Root documentation & `.gitignore`: `.gitignore`, `README.md`, `PROJECT_SETUP_AND_EXECUTION.md`, `PROJECT_DEMONSTRATION_GUIDE.md`, `VIVA_QUESTIONS_AND_ANSWERS.md`, `FINAL_PROJECT_AUDIT.md`, `GITHUB_UPLOAD_SECURITY_REPORT.md`
  - Frontend: `frontend/wise.html`, `frontend/js/api.js`
  - Database: `database/loanwise.sql` (schema only, zero real user records)
  - Backend: `backend/.env.example`, `backend/compile.bat`, `backend/run.bat`, `backend/lib/README.txt`, `backend/*.md`, and all `.java` sources under `backend/src/loanwise/`

---

## 6. Commit, Remote & Push Status

- **Target Branch:** `main`
- **Commit Message:** `Initial commit: LoanWise Underwriting Engine v3`
- **Commit ID:** Created in local repository (see `git log -1` output)
- **GitHub Remote Status:** Not yet configured (`git remote -v` empty)
- **Push Result:** Pending user confirmation of GitHub repository URL and visibility (`Public` or `Private`)

---

## 7. Remaining Security Recommendations

1. Because your local MySQL password previously existed inside `DatabaseConnection.java` on your workstation (though never committed to Git), configure `LOANWISE_DB_PASSWORD` via PowerShell or a git-ignored `backend/.env` going forward.
2. When adding your GitHub remote, always use a clean HTTPS or SSH URL (never embed a Personal Access Token inside the remote URL) and authenticate via Git Credential Manager / browser sign-in.
3. Never commit `backend/.env` or `backend/lib/*.jar`.
