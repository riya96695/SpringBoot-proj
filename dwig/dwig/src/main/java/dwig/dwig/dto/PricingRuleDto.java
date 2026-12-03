package dwig.dwig.dto;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.math.BigDecimal;

/**
 * DTO for inspecting or updating solar PricingRule settings.
 */
public class PricingRuleDto {

    private Long id;

    @NotBlank
    private String ruleName;

    @NotBlank
    private String region = "DEFAULT";

    @NotNull
    @Positive
    private Double panelWattageWatts;

    @NotNull
    @Positive
    private Double panelAreaSqM;

    @NotNull
    @DecimalMin("0.20")
    @DecimalMax("1.00")
    private Double usableRoofRatio;

    @NotNull
    @DecimalMin("1.0")
    @DecimalMax("10.0")
    private Double peakSunHoursPerDay;

    @NotNull
    @DecimalMin("0.50")
    @DecimalMax("0.99")
    private Double systemEfficiency;

    @NotNull
    @Positive
    private BigDecimal costPerKw;

    @NotNull
    @DecimalMin("0.00")
    private BigDecimal baseInstallationFee;

    @NotNull
    @Positive
    private BigDecimal electricityTariffPerKwh;

    @NotNull
    @Positive
    private Double co2KgPerKwh;

    private boolean active = true;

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
}
