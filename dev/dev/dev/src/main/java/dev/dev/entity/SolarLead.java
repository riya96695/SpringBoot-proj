package dev.dev.entity;

import dwig.dwig.entity.RoofEstimate;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Customer solar lead optionally linked to a Dwig RoofEstimate.
 */
@Entity
@Table(name = "solar_leads")
public class SolarLead {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 40)
    private String leadCode;

    @Column(nullable = false, length = 120)
    private String customerName;

    @Column(nullable = false, length = 160)
    private String email;

    @Column(nullable = false, length = 30)
    private String phone;

    @Column(nullable = false, length = 80)
    private String city;

    @Column(length = 12)
    private String pincode;

    @Column(length = 250)
    private String address;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private PropertyType propertyType = PropertyType.RESIDENTIAL;

    @Column(precision = 12, scale = 2)
    private BigDecimal monthlyElectricityBill;

    private Double roofAreaSqM;

    @Column(columnDefinition = "TEXT")
    private String customerNotes;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "roof_estimate_id")
    private RoofEstimate roofEstimate;

    @Column(length = 40)
    private String estimateCode;

    private Double estimatedCapacityKw;

    @Column(precision = 14, scale = 2)
    private BigDecimal estimatedInstallationCost;

    @Column(precision = 12, scale = 2)
    private BigDecimal estimatedAnnualSavings;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 32)
    private LeadStage stage = LeadStage.NEW;

    @Column(length = 80)
    private String assignedSalesRep;

    private LocalDate nextFollowUpDate;

    @Column(length = 500)
    private String internalSummary;

    @Column(length = 64)
    private String submissionIp;

    @Column(nullable = false)
    private boolean spamFlagged = false;

    @Column(length = 200)
    private String spamReason;

    @Column(nullable = false)
    private LocalDateTime createdAt;

    @Column(nullable = false)
    private LocalDateTime updatedAt;

    @PrePersist
    void onCreate() {
        LocalDateTime now = LocalDateTime.now();
        this.createdAt = now;
        this.updatedAt = now;
    }

    @PreUpdate
    void onUpdate() {
        this.updatedAt = LocalDateTime.now();
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getLeadCode() {
        return leadCode;
    }

    public void setLeadCode(String leadCode) {
        this.leadCode = leadCode;
    }

    public String getCustomerName() {
        return customerName;
    }

    public void setCustomerName(String customerName) {
        this.customerName = customerName;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        this.city = city;
    }

    public String getPincode() {
        return pincode;
    }

    public void setPincode(String pincode) {
        this.pincode = pincode;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public PropertyType getPropertyType() {
        return propertyType;
    }

    public void setPropertyType(PropertyType propertyType) {
        this.propertyType = propertyType;
    }

    public BigDecimal getMonthlyElectricityBill() {
        return monthlyElectricityBill;
    }

    public void setMonthlyElectricityBill(BigDecimal monthlyElectricityBill) {
        this.monthlyElectricityBill = monthlyElectricityBill;
    }

    public Double getRoofAreaSqM() {
        return roofAreaSqM;
    }

    public void setRoofAreaSqM(Double roofAreaSqM) {
        this.roofAreaSqM = roofAreaSqM;
    }

    public String getCustomerNotes() {
        return customerNotes;
    }

    public void setCustomerNotes(String customerNotes) {
        this.customerNotes = customerNotes;
    }

    public RoofEstimate getRoofEstimate() {
        return roofEstimate;
    }

    public void setRoofEstimate(RoofEstimate roofEstimate) {
        this.roofEstimate = roofEstimate;
    }

    public String getEstimateCode() {
        return estimateCode;
    }

    public void setEstimateCode(String estimateCode) {
        this.estimateCode = estimateCode;
    }

    public Double getEstimatedCapacityKw() {
        return estimatedCapacityKw;
    }

    public void setEstimatedCapacityKw(Double estimatedCapacityKw) {
        this.estimatedCapacityKw = estimatedCapacityKw;
    }

    public BigDecimal getEstimatedInstallationCost() {
        return estimatedInstallationCost;
    }

    public void setEstimatedInstallationCost(BigDecimal estimatedInstallationCost) {
        this.estimatedInstallationCost = estimatedInstallationCost;
    }

    public BigDecimal getEstimatedAnnualSavings() {
        return estimatedAnnualSavings;
    }

    public void setEstimatedAnnualSavings(BigDecimal estimatedAnnualSavings) {
        this.estimatedAnnualSavings = estimatedAnnualSavings;
    }

    public LeadStage getStage() {
        return stage;
    }

    public void setStage(LeadStage stage) {
        this.stage = stage;
    }

    public String getAssignedSalesRep() {
        return assignedSalesRep;
    }

    public void setAssignedSalesRep(String assignedSalesRep) {
        this.assignedSalesRep = assignedSalesRep;
    }

    public LocalDate getNextFollowUpDate() {
        return nextFollowUpDate;
    }

    public void setNextFollowUpDate(LocalDate nextFollowUpDate) {
        this.nextFollowUpDate = nextFollowUpDate;
    }

    public String getInternalSummary() {
        return internalSummary;
    }

    public void setInternalSummary(String internalSummary) {
        this.internalSummary = internalSummary;
    }

    public String getSubmissionIp() {
        return submissionIp;
    }

    public void setSubmissionIp(String submissionIp) {
        this.submissionIp = submissionIp;
    }

    public boolean isSpamFlagged() {
        return spamFlagged;
    }

    public void setSpamFlagged(boolean spamFlagged) {
        this.spamFlagged = spamFlagged;
    }

    public String getSpamReason() {
        return spamReason;
    }

    public void setSpamReason(String spamReason) {
        this.spamReason = spamReason;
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
}
