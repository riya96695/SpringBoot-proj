package riya.riya.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;

/**
 * Admin form payload for creating a solar installation case study.
 */
public class CaseStudyCreateRequest {

    @NotBlank(message = "Title is required.")
    @Size(max = 160)
    private String title;

    @NotBlank(message = "City is required.")
    @Size(max = 80)
    private String city;

    @NotBlank(message = "Property category is required.")
    @Size(max = 40)
    private String propertyCategory = "Residential";

    @NotNull
    @Positive
    private Double systemCapacityKw;

    @NotNull
    @Positive
    private BigDecimal annualSavingsInr;

    @NotNull
    @Positive
    private Double paybackYears;

    @NotBlank(message = "Highlight metric is required.")
    @Size(max = 120)
    private String highlightMetric;

    @NotBlank(message = "Summary is required.")
    private String summary;

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        this.city = city;
    }

    public String getPropertyCategory() {
        return propertyCategory;
    }

    public void setPropertyCategory(String propertyCategory) {
        this.propertyCategory = propertyCategory;
    }

    public Double getSystemCapacityKw() {
        return systemCapacityKw;
    }

    public void setSystemCapacityKw(Double systemCapacityKw) {
        this.systemCapacityKw = systemCapacityKw;
    }

    public BigDecimal getAnnualSavingsInr() {
        return annualSavingsInr;
    }

    public void setAnnualSavingsInr(BigDecimal annualSavingsInr) {
        this.annualSavingsInr = annualSavingsInr;
    }

    public Double getPaybackYears() {
        return paybackYears;
    }

    public void setPaybackYears(Double paybackYears) {
        this.paybackYears = paybackYears;
    }

    public String getHighlightMetric() {
        return highlightMetric;
    }

    public void setHighlightMetric(String highlightMetric) {
        this.highlightMetric = highlightMetric;
    }

    public String getSummary() {
        return summary;
    }

    public void setSummary(String summary) {
        this.summary = summary;
    }
}
