/* LoanWise Frontend API Client (Core Java 21 REST Backend) */
(function (global) {
  "use strict";

  const API_BASE_URL = "http://localhost:8080/api";

  class ApiError extends Error {
    constructor(status, code, message, details) {
      super(details || message || "API request failed");
      this.name = "ApiError";
      this.status = status;
      this.code = code || "API_ERROR";
      this.details = details || message || "Unexpected API error";
    }
  }

  async function request(method, path, body) {
    const url = API_BASE_URL + path;
    const options = {
      method: method,
      headers: {
        "Accept": "application/json"
      }
    };
    if (body !== undefined && body !== null && (method === "POST" || method === "PUT")) {
      options.headers["Content-Type"] = "application/json";
      options.body = JSON.stringify(body);
    }

    let response;
    try {
      response = await fetch(url, options);
    } catch (networkErr) {
      throw new ApiError(
        0,
        "SERVER_UNAVAILABLE",
        "Backend server unavailable",
        "Cannot reach LoanWise API at " + API_BASE_URL + ". Ensure the Java server is running (run.bat api)."
      );
    }

    let payload = null;
    const text = await response.text();
    if (text && text.trim()) {
      try {
        payload = JSON.parse(text);
      } catch (parseErr) {
        throw new ApiError(response.status, "INVALID_RESPONSE", "Invalid server response", text);
      }
    }

    if (!response.ok || (payload && payload.success === false)) {
      const errCode = payload && payload.error && payload.error.code ? payload.error.code : "HTTP_" + response.status;
      const errDetails = payload && payload.error && payload.error.details ? payload.error.details : (payload && payload.message ? payload.message : "HTTP error " + response.status);
      const errMsg = payload && payload.message ? payload.message : errDetails;
      throw new ApiError(response.status, errCode, errMsg, errDetails);
    }

    return payload ? payload.data : null;
  }

  function round2(val) {
    const n = Number(val);
    return Number.isFinite(n) ? Number(n.toFixed(2)) : 0;
  }

  function safeParseJsonArray(raw) {
    if (Array.isArray(raw)) return raw;
    if (!raw || typeof raw !== "string") return [];
    try {
      const parsed = JSON.parse(raw);
      return Array.isArray(parsed) ? parsed : [];
    } catch (e) {
      return [];
    }
  }

  function toApplicantPayload(d) {
    const isEtb = d.customerType === "etb";
    return {
      name: (d.name || "").trim(),
      age: Number(d.age),
      city: (d.city || "").trim(),
      cityTier: d.cityTier || "metro",
      customerType: d.customerType || "ntb",
      etbVintageYears: isEtb ? round2(d.etbVintageYears) : 0,
      etbProducts: isEtb && Array.isArray(d.etbProducts) && d.etbProducts.length ? d.etbProducts : null
    };
  }

  function toLoanApplicationPayload(applicantId, d, status) {
    return {
      applicantId: Number(applicantId),
      loanType: d.loanType || "personal",
      loanAmount: round2(d.loanAmount),
      tenureYears: round2(d.tenureYears),
      interestRate: round2(d.interestRate),
      collateralType: d.collateralType || "none",
      collateralValue: round2(d.collateralValue),
      applicationStatus: status || "SUBMITTED"
    };
  }

  function toEmploymentPayload(applicationId, d) {
    const empType = d.employmentType || "salaried";
    return {
      applicationId: Number(applicationId),
      employmentType: empType,
      employerCategory: empType === "salaried" ? (d.employerCategory || "mnc") : null,
      currentJobYears: round2(d.currentJobYears),
      totalWorkTenureYears: round2(d.totalWorkTenureYears),
      monthlyIncome: round2(d.monthlyIncome),
      otherIncome: round2(d.otherIncome),
      businessVintageYears: round2(d.businessVintageYears),
      annualTurnover: round2(d.annualTurnover),
      netProfitMargin: round2(d.netProfitMargin),
      itrGrowthYoy: round2(d.itrGrowthYoy)
    };
  }

  function toFinancialPayload(applicationId, d) {
    const hasCo = Boolean(d.hasCoApplicant);
    const co = d.coApplicant || {};
    return {
      applicationId: Number(applicationId),
      monthlyRent: round2(d.monthlyRent),
      dependents: Number(d.dependents) || 0,
      existingEmi: round2(d.existingEMI),
      creditCardEmi: round2(d.creditCardEMI),
      otherFixedObligations: round2(d.otherFixedObligations),
      activeLoansCount: Number(d.activeLoansCount) || 0,
      defaultHistory: d.defaultHistory || "none",
      hasCoApplicant: hasCo,
      coApplicantMonthlyIncome: hasCo ? round2(co.monthlyIncome) : 0,
      coApplicantCreditScore: hasCo ? Number(co.creditScore) : null,
      coApplicantDefaultHistory: hasCo ? (co.defaultHistory || "none") : "none"
    };
  }

  function toBureauPayload(applicationId, d) {
    return {
      applicationId: Number(applicationId),
      creditScore: Number(d.creditScore),
      creditInquiries6m: Number(d.creditInquiries6m) || 0,
      maxDpd12m: Number(d.maxDpd12m) || 0,
      maxDpd24m: Number(d.maxDpd24m) || 0,
      creditCardLimit: round2(d.creditCardLimit),
      creditCardOutstanding: round2(d.creditCardOutstanding),
      averageBankBalance: round2(d.averageBankBalance),
      emiBounces6m: Number(d.emiBounces6m) || 0,
      savingsBalance: round2(d.savingsBalance),
      mutualFunds: round2(d.mutualFunds),
      fixedDeposits: round2(d.fixedDeposits)
    };
  }

  function toUnderwritingPayload(applicationId, r) {
    return {
      applicationId: Number(applicationId),
      underwritingVersion: r.version || "v3",
      score: Number(r.score),
      category: r.category,
      chanceText: r.chanceText || "",
      coApplicantStatus: r.coApplicantStatus || "none",
      metricsJson: r.metrics || {},
      factorsJson: r.factors || [],
      penaltiesJson: r.penalties || [],
      hardStopsJson: r.hardStops || [],
      policyNotesJson: r.policyNotes || []
    };
  }

  function toEmiPayload(applicationId, d, r) {
    return {
      applicationId: Number(applicationId),
      loanAmount: round2(d.loanAmount),
      interestRate: round2(d.interestRate),
      tenureYears: round2(d.tenureYears),
      emi: round2(r.metrics.emiNew),
      totalInterest: round2(r.metrics.totalInterest),
      totalPayment: round2(r.metrics.totalPayment)
    };
  }

  function toHistoryPayload(applicationId, actionDescription, previousStatus, newStatus) {
    return {
      applicationId: Number(applicationId),
      actionDescription: actionDescription,
      previousStatus: previousStatus || null,
      newStatus: newStatus
    };
  }

  function emptyDbIds() {
    return {
      applicantId: null,
      applicationId: null,
      employmentId: null,
      financialId: null,
      bureauId: null,
      resultId: null,
      calculationId: null,
      applicationStatus: "SUBMITTED"
    };
  }

  const LoanWiseApi = {
    BASE_URL: API_BASE_URL,
    ApiError: ApiError,
    emptyDbIds: emptyDbIds,

    // Generic HTTP helpers
    get: function (path) { return request("GET", path); },
    post: function (path, body) { return request("POST", path, body); },
    put: function (path, body) { return request("PUT", path, body); },
    del: function (path) { return request("DELETE", path); },

    health: function () { return request("GET", "/health"); },

    // Module endpoints
    listApplicants: function () { return request("GET", "/applicants"); },
    getApplicant: function (id) { return request("GET", "/applicants/" + id); },
    createApplicant: function (data) { return request("POST", "/applicants", data); },
    updateApplicant: function (id, data) { return request("PUT", "/applicants/" + id, data); },
    deleteApplicant: function (id) { return request("DELETE", "/applicants/" + id); },

    listLoanApplications: function () { return request("GET", "/loan-applications"); },
    getLoanApplication: function (id) { return request("GET", "/loan-applications/" + id); },
    getLoanApplicationsByApplicant: function (applicantId) { return request("GET", "/loan-applications/applicant/" + applicantId); },
    createLoanApplication: function (data) { return request("POST", "/loan-applications", data); },
    updateLoanApplication: function (id, data) { return request("PUT", "/loan-applications/" + id, data); },
    deleteLoanApplication: function (id) { return request("DELETE", "/loan-applications/" + id); },

    listEmployment: function () { return request("GET", "/employment"); },
    getEmployment: function (id) { return request("GET", "/employment/" + id); },
    getEmploymentByApplication: function (appId) { return request("GET", "/employment/application/" + appId); },
    createEmployment: function (data) { return request("POST", "/employment", data); },
    updateEmployment: function (id, data) { return request("PUT", "/employment/" + id, data); },
    deleteEmployment: function (id) { return request("DELETE", "/employment/" + id); },

    listFinancial: function () { return request("GET", "/financial"); },
    getFinancial: function (id) { return request("GET", "/financial/" + id); },
    getFinancialByApplication: function (appId) { return request("GET", "/financial/application/" + appId); },
    createFinancial: function (data) { return request("POST", "/financial", data); },
    updateFinancial: function (id, data) { return request("PUT", "/financial/" + id, data); },
    deleteFinancial: function (id) { return request("DELETE", "/financial/" + id); },

    listBureau: function () { return request("GET", "/bureau-cashflow"); },
    getBureau: function (id) { return request("GET", "/bureau-cashflow/" + id); },
    getBureauByApplication: function (appId) { return request("GET", "/bureau-cashflow/application/" + appId); },
    createBureau: function (data) { return request("POST", "/bureau-cashflow", data); },
    updateBureau: function (id, data) { return request("PUT", "/bureau-cashflow/" + id, data); },
    deleteBureau: function (id) { return request("DELETE", "/bureau-cashflow/" + id); },

    listUnderwriting: function () { return request("GET", "/underwriting"); },
    getUnderwriting: function (id) { return request("GET", "/underwriting/" + id); },
    getUnderwritingByApplication: function (appId) { return request("GET", "/underwriting/application/" + appId); },
    createUnderwriting: function (data) { return request("POST", "/underwriting", data); },
    updateUnderwriting: function (id, data) { return request("PUT", "/underwriting/" + id, data); },
    deleteUnderwriting: function (id) { return request("DELETE", "/underwriting/" + id); },

    listEmi: function () { return request("GET", "/emi"); },
    getEmi: function (id) { return request("GET", "/emi/" + id); },
    getEmiByApplication: function (appId) { return request("GET", "/emi/application/" + appId); },
    createEmi: function (data) { return request("POST", "/emi", data); },
    updateEmi: function (id, data) { return request("PUT", "/emi/" + id, data); },
    deleteEmi: function (id) { return request("DELETE", "/emi/" + id); },

    listHistory: function () { return request("GET", "/application-history"); },
    getHistory: function (id) { return request("GET", "/application-history/" + id); },
    getHistoryByApplication: function (appId) { return request("GET", "/application-history/application/" + appId); },
    createHistory: function (data) { return request("POST", "/application-history", data); },

    /**
     * Saves or updates a complete loan application bundle across all 8 backend APIs.
     */
    saveFullApplication: async function (d, underwritingResult, existingIds) {
      const ids = Object.assign(emptyDbIds(), existingIds || {});
      const isNewApp = !ids.applicationId;
      const prevStatus = isNewApp ? null : (ids.applicationStatus || "SUBMITTED");
      const nextStatus = underwritingResult.category === "Rejected" ? "REJECTED" : "SCORED";

      // 1. Applicant
      const applicantPayload = toApplicantPayload(d);
      const savedApplicant = ids.applicantId
        ? await this.updateApplicant(ids.applicantId, applicantPayload)
        : await this.createApplicant(applicantPayload);
      ids.applicantId = savedApplicant.applicantId;

      // 2. Loan application
      const loanPayload = toLoanApplicationPayload(ids.applicantId, d, nextStatus);
      const savedApp = ids.applicationId
        ? await this.updateLoanApplication(ids.applicationId, loanPayload)
        : await this.createLoanApplication(loanPayload);
      ids.applicationId = savedApp.applicationId;
      ids.applicationStatus = savedApp.applicationStatus;

      // 3. Employment details (1-to-1 per application)
      const empPayload = toEmploymentPayload(ids.applicationId, d);
      const savedEmp = ids.employmentId
        ? await this.updateEmployment(ids.employmentId, empPayload)
        : await this.createEmployment(empPayload);
      ids.employmentId = savedEmp.employmentId;

      // 4. Financial details (1-to-1 per application)
      const finPayload = toFinancialPayload(ids.applicationId, d);
      const savedFin = ids.financialId
        ? await this.updateFinancial(ids.financialId, finPayload)
        : await this.createFinancial(finPayload);
      ids.financialId = savedFin.financialId;

      // 5. Bureau & cash-flow
      const burPayload = toBureauPayload(ids.applicationId, d);
      const savedBur = ids.bureauId
        ? await this.updateBureau(ids.bureauId, burPayload)
        : await this.createBureau(burPayload);
      ids.bureauId = savedBur.bureauId;

      // 6. Underwriting result
      const uwPayload = toUnderwritingPayload(ids.applicationId, underwritingResult);
      const savedUw = ids.resultId
        ? await this.updateUnderwriting(ids.resultId, uwPayload)
        : await this.createUnderwriting(uwPayload);
      ids.resultId = savedUw.resultId;

      // 7. EMI calculation
      const emiPayload = toEmiPayload(ids.applicationId, d, underwritingResult);
      const savedEmi = ids.calculationId
        ? await this.updateEmi(ids.calculationId, emiPayload)
        : await this.createEmi(emiPayload);
      ids.calculationId = savedEmi.calculationId;

      // 8. Append-only application history
      const actionMsg = isNewApp
        ? "File submitted & underwritten (" + underwritingResult.score + "/100 - " + underwritingResult.category + ")"
        : "File updated & re-underwritten (" + underwritingResult.score + "/100 - " + underwritingResult.category + ")";
      await this.createHistory(toHistoryPayload(ids.applicationId, actionMsg, prevStatus, nextStatus));

      const history = await this.getHistoryByApplication(ids.applicationId);
      return { ids: ids, history: history || [] };
    },

    /**
     * Loads a saved loan application and all linked records into frontend state format.
     */
    loadApplicationBundle: async function (applicationId) {
      const app = await this.getLoanApplication(applicationId);
      const applicant = await this.getApplicant(app.applicantId);

      const safeGet = async (fn) => {
        try { return await fn(); } catch (e) { if (e.status === 404) return null; throw e; }
      };

      const [emp, fin, bur, uw, emi, history] = await Promise.all([
        safeGet(() => this.getEmploymentByApplication(applicationId)),
        safeGet(() => this.getFinancialByApplication(applicationId)),
        safeGet(() => this.getBureauByApplication(applicationId)),
        safeGet(() => this.getUnderwritingByApplication(applicationId)),
        safeGet(() => this.getEmiByApplication(applicationId)),
        safeGet(() => this.getHistoryByApplication(applicationId))
      ]);

      const data = {
        name: applicant.name || "",
        age: Number(applicant.age) || 18,
        city: applicant.city || "",
        cityTier: applicant.cityTier || "metro",
        customerType: applicant.customerType || "ntb",
        etbVintageYears: Number(applicant.etbVintageYears) || 0,
        etbProducts: safeParseJsonArray(applicant.etbProducts),
        employmentType: emp ? (emp.employmentType || "salaried") : "salaried",
        employerCategory: emp && emp.employerCategory ? emp.employerCategory : "mnc",
        currentJobYears: emp ? (Number(emp.currentJobYears) || 0) : 0,
        totalWorkTenureYears: emp ? (Number(emp.totalWorkTenureYears) || 0) : 0,
        monthlyIncome: emp ? (Number(emp.monthlyIncome) || 0) : 0,
        otherIncome: emp ? (Number(emp.otherIncome) || 0) : 0,
        businessVintageYears: emp ? (Number(emp.businessVintageYears) || 0) : 0,
        annualTurnover: emp ? (Number(emp.annualTurnover) || 0) : 0,
        netProfitMargin: emp ? (Number(emp.netProfitMargin) || 0) : 0,
        itrGrowthYoy: emp ? (Number(emp.itrGrowthYoy) || 0) : 0,
        monthlyRent: fin ? (Number(fin.monthlyRent) || 0) : 0,
        dependents: fin ? (Number(fin.dependents) || 0) : 0,
        existingEMI: fin ? (Number(fin.existingEmi) || 0) : 0,
        creditCardEMI: fin ? (Number(fin.creditCardEmi) || 0) : 0,
        otherFixedObligations: fin ? (Number(fin.otherFixedObligations) || 0) : 0,
        activeLoansCount: fin ? (Number(fin.activeLoansCount) || 0) : 0,
        defaultHistory: fin ? (fin.defaultHistory || "none") : "none",
        hasCoApplicant: fin ? Boolean(fin.hasCoApplicant) : false,
        coApplicant: {
          monthlyIncome: fin ? (Number(fin.coApplicantMonthlyIncome) || 0) : 0,
          creditScore: fin && fin.coApplicantCreditScore != null ? Number(fin.coApplicantCreditScore) : 700,
          defaultHistory: fin ? (fin.coApplicantDefaultHistory || "none") : "none"
        },
        loanType: app.loanType || "personal",
        loanAmount: Number(app.loanAmount) || 0,
        tenureYears: Number(app.tenureYears) || 1,
        interestRate: Number(app.interestRate) || 0,
        collateralType: app.collateralType || "none",
        collateralValue: Number(app.collateralValue) || 0,
        creditScore: bur ? (Number(bur.creditScore) || 700) : 700,
        creditInquiries6m: bur ? (Number(bur.creditInquiries6m) || 0) : 0,
        maxDpd12m: bur ? (Number(bur.maxDpd12m) || 0) : 0,
        maxDpd24m: bur ? (Number(bur.maxDpd24m) || 0) : 0,
        creditCardLimit: bur ? (Number(bur.creditCardLimit) || 0) : 0,
        creditCardOutstanding: bur ? (Number(bur.creditCardOutstanding) || 0) : 0,
        averageBankBalance: bur ? (Number(bur.averageBankBalance) || 0) : 0,
        emiBounces6m: bur ? (Number(bur.emiBounces6m) || 0) : 0,
        savingsBalance: bur ? (Number(bur.savingsBalance) || 0) : 0,
        mutualFunds: bur ? (Number(bur.mutualFunds) || 0) : 0,
        fixedDeposits: bur ? (Number(bur.fixedDeposits) || 0) : 0
      };

      const dbIds = {
        applicantId: applicant.applicantId,
        applicationId: app.applicationId,
        employmentId: emp ? emp.employmentId : null,
        financialId: fin ? fin.financialId : null,
        bureauId: bur ? bur.bureauId : null,
        resultId: uw ? uw.resultId : null,
        calculationId: emi ? emi.calculationId : null,
        applicationStatus: app.applicationStatus || "SUBMITTED"
      };

      return { data: data, dbIds: dbIds, history: history || [] };
    },

    toEmiPayload: toEmiPayload,
    toHistoryPayload: toHistoryPayload,
    toLoanApplicationPayload: toLoanApplicationPayload
  };

  global.LoanWiseApi = LoanWiseApi;
})(window);
