package loanwise.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Represents an applicant profile and existing-to-bank relationship metadata.
 * Maps to the `applicants` table in database/loanwise.sql.
 */
public class Applicant {
    private long applicantId;
    private String name;
    private int age;
    private String city;
    private String cityTier;
    private String customerType;
    private BigDecimal etbVintageYears;
    private String etbProducts;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public Applicant() {
        this.city = "";
        this.cityTier = "metro";
        this.customerType = "ntb";
        this.etbVintageYears = BigDecimal.ZERO;
    }

    public Applicant(long applicantId, String name, int age, String city, String cityTier,
                     String customerType, BigDecimal etbVintageYears, String etbProducts) {
        this.applicantId = applicantId;
        this.name = name;
        this.age = age;
        this.city = city;
        this.cityTier = cityTier;
        this.customerType = customerType;
        this.etbVintageYears = etbVintageYears;
        this.etbProducts = etbProducts;
    }

    public long getApplicantId() {
        return applicantId;
    }

    public void setApplicantId(long applicantId) {
        this.applicantId = applicantId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public int getAge() {
        return age;
    }

    public void setAge(int age) {
        this.age = age;
    }

    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        this.city = city;
    }

    public String getCityTier() {
        return cityTier;
    }

    public void setCityTier(String cityTier) {
        this.cityTier = cityTier;
    }

    public String getCustomerType() {
        return customerType;
    }

    public void setCustomerType(String customerType) {
        this.customerType = customerType;
    }

    public BigDecimal getEtbVintageYears() {
        return etbVintageYears;
    }

    public void setEtbVintageYears(BigDecimal etbVintageYears) {
        this.etbVintageYears = etbVintageYears;
    }

    public String getEtbProducts() {
        return etbProducts;
    }

    public void setEtbProducts(String etbProducts) {
        this.etbProducts = etbProducts;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }

    @Override
    public String toString() {
        return "Applicant{applicantId=" + applicantId + ", name='" + name + "', age=" + age
                + ", city='" + city + "', cityTier='" + cityTier + "', customerType='" + customerType + "'}";
    }
}
