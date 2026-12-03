package dwig.dwig.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Configurable solar pricing and photovoltaic estimation assumptions owned by Dwig.
 */
@Entity
@Table(name = "pricing_rules")
public class PricingRule {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    @Column(nullable = false, length = 120)
    private String ruleName;

    @NotBlank
    @Column(nullable = false, length = 60)
    private String region = "DEFAULT";

    @NotNull
    @Positive
    @Column(nullable = false)
    private Double panelWattageWatts = 550.0;

    @NotNull
    @Positive
    @Column(nullable = false)
    private Double panelAreaSqM = 2.58;

    @NotNull
    @DecimalMin("0.20")
    @DecimalMax("1.00")
    @Column(nullable = false)
    private Double usableRoofRatio = 0.75;

    @NotNull
    @DecimalMin("1.0")
    @DecimalMax("10.0")
    @Column(nullable = false)
    private Double peakSunHoursPerDay = 4.8;

    @NotNull
    @DecimalMin("0.50")
    @DecimalMax("0.99")
    @Column(nullable = false)
    private Double systemEfficiency = 0.82;

    @NotNull
    @Positive
    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal costPerKw = new BigDecimal("52000.00");

    @NotNull
    @DecimalMin("0.00")
    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal baseInstallationFee = new BigDecimal("18000.00");

    @NotNull
    @Positive
    @Column(nullable = false, precision = 8, scale = 2)
    private BigDecimal electricityTariffPerKwh = new BigDecimal("8.50");

    @NotNull
    @Positive
    @Column(nullable = false)
    private Double co2KgPerKwh = 0.82;

    @Column(nullable = false)
    private boolean active = true;

    @Column(nullable = false)
    private LocalDateTime updatedAt;

    @PrePersist
    @PreUpdate
    void touchTimestamp() {
        this.updatedAt = LocalDateTime.now();
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getRuleName() {
        return ruleName;
    }

    public void setRuleName(String ruleName) {
        this.ruleName = ruleName;
    }

    public String getRegion() {
        return region;
    }

    public void setRegion(String region) {
        this.region = region;
    }

    public Double getPanelWattageWatts() {
        return panelWattageWatts;
    }

    public void setPanelWattageWatts(Double panelWattageWatts) {
        this.panelWattageWatts = panelWattageWatts;
    }

    public Double getPanelAreaSqM() {
        return panelAreaSqM;
    }

    public void setPanelAreaSqM(Double panelAreaSqM) {
        this.panelAreaSqM = panelAreaSqM;
    }

    public Double getUsableRoofRatio() {
        return usableRoofRatio;
    }

    public void setUsableRoofRatio(Double usableRoofRatio) {
        this.usableRoofRatio = usableRoofRatio;
    }

    public Double getPeakSunHoursPerDay() {
        return peakSunHoursPerDay;
    }

    public void setPeakSunHoursPerDay(Double peakSunHoursPerDay) {
        this.peakSunHoursPerDay = peakSunHoursPerDay;
    }

    public Double getSystemEfficiency() {
        return systemEfficiency;
    }

    public void setSystemEfficiency(Double systemEfficiency) {
        this.systemEfficiency = systemEfficiency;
    }

    public BigDecimal getCostPerKw() {
        return costPerKw;
    }

    public void setCostPerKw(BigDecimal costPerKw) {
        this.costPerKw = costPerKw;
    }

    public BigDecimal getBaseInstallationFee() {
        return baseInstallationFee;
    }

    public void setBaseInstallationFee(BigDecimal baseInstallationFee) {
        this.baseInstallationFee = baseInstallationFee;
    }

    public BigDecimal getElectricityTariffPerKwh() {
        return electricityTariffPerKwh;
    }

    public void setElectricityTariffPerKwh(BigDecimal electricityTariffPerKwh) {
        this.electricityTariffPerKwh = electricityTariffPerKwh;
    }

    public Double getCo2KgPerKwh() {
        return co2KgPerKwh;
    }

    public void setCo2KgPerKwh(Double co2KgPerKwh) {
        this.co2KgPerKwh = co2KgPerKwh;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }
}
