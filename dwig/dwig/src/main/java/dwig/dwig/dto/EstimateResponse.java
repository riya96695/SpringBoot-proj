package dwig.dwig.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Calculated solar estimation summary returned by Dwig's estimation API and consumed across modules.
 */
public class EstimateResponse {

    private Long id;
    private String estimateCode;
    private String polygonGeoJson;
    private Double centerLat;
    private Double centerLng;
    private Double roofAreaSqM;
    private Double usableAreaSqM;
    private Integer panelCount;
    private Double systemCapacityKw;
    private Double estimatedMonthlyKwh;
    private Double estimatedAnnualKwh;
    private BigDecimal estimatedInstallationCost;
    private BigDecimal estimatedMonthlySavings;
    private BigDecimal estimatedAnnualSavings;
    private Double paybackYears;
    private Double co2OffsetKgPerYear;
    private String roofType;
    private Double shadingFactor;
    private String pricingRuleName;
    private LocalDateTime createdAt;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getEstimateCode() {
        return estimateCode;
    }

    public void setEstimateCode(String estimateCode) {
        this.estimateCode = estimateCode;
    }

    public String getPolygonGeoJson() {
        return polygonGeoJson;
    }

    public void setPolygonGeoJson(String polygonGeoJson) {
        this.polygonGeoJson = polygonGeoJson;
    }

    public Double getCenterLat() {
        return centerLat;
    }

    public void setCenterLat(Double centerLat) {
        this.centerLat = centerLat;
    }

    public Double getCenterLng() {
        return centerLng;
    }

    public void setCenterLng(Double centerLng) {
        this.centerLng = centerLng;
    }

    public Double getRoofAreaSqM() {
        return roofAreaSqM;
    }

    public void setRoofAreaSqM(Double roofAreaSqM) {
        this.roofAreaSqM = roofAreaSqM;
    }

    public Double getUsableAreaSqM() {
        return usableAreaSqM;
    }

    public void setUsableAreaSqM(Double usableAreaSqM) {
        this.usableAreaSqM = usableAreaSqM;
    }

    public Integer getPanelCount() {
        return panelCount;
    }

    public void setPanelCount(Integer panelCount) {
        this.panelCount = panelCount;
    }

    public Double getSystemCapacityKw() {
        return systemCapacityKw;
    }

    public void setSystemCapacityKw(Double systemCapacityKw) {
        this.systemCapacityKw = systemCapacityKw;
    }

    public Double getEstimatedMonthlyKwh() {
        return estimatedMonthlyKwh;
    }

    public void setEstimatedMonthlyKwh(Double estimatedMonthlyKwh) {
        this.estimatedMonthlyKwh = estimatedMonthlyKwh;
    }

    public Double getEstimatedAnnualKwh() {
        return estimatedAnnualKwh;
    }

    public void setEstimatedAnnualKwh(Double estimatedAnnualKwh) {
        this.estimatedAnnualKwh = estimatedAnnualKwh;
    }

    public BigDecimal getEstimatedInstallationCost() {
        return estimatedInstallationCost;
    }

    public void setEstimatedInstallationCost(BigDecimal estimatedInstallationCost) {
        this.estimatedInstallationCost = estimatedInstallationCost;
    }

    public BigDecimal getEstimatedMonthlySavings() {
        return estimatedMonthlySavings;
    }

    public void setEstimatedMonthlySavings(BigDecimal estimatedMonthlySavings) {
        this.estimatedMonthlySavings = estimatedMonthlySavings;
    }

    public BigDecimal getEstimatedAnnualSavings() {
        return estimatedAnnualSavings;
    }

    public void setEstimatedAnnualSavings(BigDecimal estimatedAnnualSavings) {
        this.estimatedAnnualSavings = estimatedAnnualSavings;
    }

    public Double getPaybackYears() {
        return paybackYears;
    }

    public void setPaybackYears(Double paybackYears) {
        this.paybackYears = paybackYears;
    }

    public Double getCo2OffsetKgPerYear() {
        return co2OffsetKgPerYear;
    }

    public void setCo2OffsetKgPerYear(Double co2OffsetKgPerYear) {
        this.co2OffsetKgPerYear = co2OffsetKgPerYear;
    }

    public String getRoofType() {
        return roofType;
    }

    public void setRoofType(String roofType) {
        this.roofType = roofType;
    }

    public Double getShadingFactor() {
        return shadingFactor;
    }

    public void setShadingFactor(Double shadingFactor) {
        this.shadingFactor = shadingFactor;
    }

    public String getPricingRuleName() {
        return pricingRuleName;
    }

    public void setPricingRuleName(String pricingRuleName) {
        this.pricingRuleName = pricingRuleName;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}
