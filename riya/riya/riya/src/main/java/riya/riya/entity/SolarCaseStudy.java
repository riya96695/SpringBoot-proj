package riya.riya.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.math.BigDecimal;

/**
 * Published rooftop solar installation showcase item managed via CMS.
 */
@Entity
@Table(name = "solar_case_studies")
public class SolarCaseStudy {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 100)
    private String slug;

    @Column(nullable = false, length = 160)
    private String title;

    @Column(nullable = false, length = 80)
    private String city;

    @Column(nullable = false, length = 40)
    private String propertyCategory;

    @Column(nullable = false)
    private Double systemCapacityKw;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal annualSavingsInr;

    @Column(nullable = false)
    private Double paybackYears;

    @Column(nullable = false, length = 120)
    private String highlightMetric;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String summary;

    @Column(nullable = false)
    private boolean published = true;

    @Column(nullable = false)
    private int displayOrder = 0;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getSlug() {
        return slug;
    }

    public void setSlug(String slug) {
        this.slug = slug;
    }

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

    public boolean isPublished() {
        return published;
    }

    public void setPublished(boolean published) {
        this.published = published;
    }

    public int getDisplayOrder() {
        return displayOrder;
    }

    public void setDisplayOrder(int displayOrder) {
        this.displayOrder = displayOrder;
    }
}
