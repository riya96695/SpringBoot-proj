package priyanka.priyanka.dto;

import dev.dev.entity.LeadStage;
import dev.dev.entity.PropertyType;

/**
 * Search and filter parameters for Priyanka's sales dashboard.
 */
public class LeadFilterCriteria {

    private String keyword;
    private LeadStage stage;
    private PropertyType propertyType;
    private Boolean estimateLinked;
    private boolean includeSpam = false;

    public String getKeyword() {
        return keyword;
    }

    public void setKeyword(String keyword) {
        this.keyword = keyword;
    }

    public LeadStage getStage() {
        return stage;
    }

    public void setStage(LeadStage stage) {
        this.stage = stage;
    }

    public PropertyType getPropertyType() {
        return propertyType;
    }

    public void setPropertyType(PropertyType propertyType) {
        this.propertyType = propertyType;
    }

    public Boolean getEstimateLinked() {
        return estimateLinked;
    }

    public void setEstimateLinked(Boolean estimateLinked) {
        this.estimateLinked = estimateLinked;
    }

    public boolean isIncludeSpam() {
        return includeSpam;
    }

    public void setIncludeSpam(boolean includeSpam) {
        this.includeSpam = includeSpam;
    }
}
