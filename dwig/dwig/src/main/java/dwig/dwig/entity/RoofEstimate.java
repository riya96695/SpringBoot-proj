package dwig.dwig.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Persisted rooftop solar estimation record produced from polygon geometry and a PricingRule.
 */
@Entity
@Table(name = "roof_estimates")
public class RoofEstimate {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 40)
    private String estimateCode;

    @Column(columnDefinition = "TEXT")
    private String polygonGeoJson;

    private Double centerLat;

    private Double centerLng;

    @Column(nullable = false)
    private Double roofAreaSqM;

    @Column(nullable = false)
    private Double usableAreaSqM;

    @Column(nullable = false)
    private Integer panelCount;

    @Column(nullable = false)
    private Double systemCapacityKw;

    @Column(nullable = false)
    private Double estimatedMonthlyKwh;

    @Column(nullable = false)
    private Double estimatedAnnualKwh;

    @Column(nullable = false, precision = 14, scale = 2)
    private BigDecimal estimatedInstallationCost;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal estimatedMonthlySavings;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal estimatedAnnualSavings;

    @Column(nullable = false)
    private Double paybackYears;

    @Column(nullable = false)
    private Double co2OffsetKgPerYear;

    @Column(nullable = false, length = 30)
    private String roofType = "FLAT";

    @Column(nullable = false)
    private Double shadingFactor = 1.0;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "pricing_rule_id", nullable = false)
    private PricingRule pricingRule;

    @Column(nullable = false)
    private LocalDateTime createdAt;

    @PrePersist
    void onCreate() {
        this.createdAt = LocalDateTime.now();
    }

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

    public PricingRule getPricingRule() {
        return pricingRule;
    }

    public void setPricingRule(PricingRule pricingRule) {
        this.pricingRule = pricingRule;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}
