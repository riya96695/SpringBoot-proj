package dev.dev.dto;

import dev.dev.entity.LeadStage;
import dev.dev.entity.PropertyType;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Lead summary DTO returned on lead submission, tracking, and pipeline APIs.
 */
public class LeadResponse {

    private Long id;
    private String leadCode;
    private String customerName;
    private String email;
    private String phone;
    private String city;
    private String pincode;
    private String address;
    private PropertyType propertyType;
    private BigDecimal monthlyElectricityBill;
    private Double roofAreaSqM;
    private String customerNotes;
    private String estimateCode;
    private Double estimatedCapacityKw;
    private BigDecimal estimatedInstallationCost;
    private BigDecimal estimatedAnnualSavings;
    private LeadStage stage;
    private String stageDisplayName;
    private String assignedSalesRep;
    private LocalDate nextFollowUpDate;
    private boolean spamFlagged;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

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

    public String getStageDisplayName() {
        return stageDisplayName;
    }

    public void setStageDisplayName(String stageDisplayName) {
        this.stageDisplayName = stageDisplayName;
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

    public boolean isSpamFlagged() {
        return spamFlagged;
    }

    public void setSpamFlagged(boolean spamFlagged) {
        this.spamFlagged = spamFlagged;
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
