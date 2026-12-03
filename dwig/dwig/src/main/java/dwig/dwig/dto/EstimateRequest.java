package dwig.dwig.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import java.util.List;

/**
 * Request payload for calculating and saving a rooftop solar estimate.
 */
public class EstimateRequest {

    @Valid
    private List<GeoPointDto> polygonPoints;

    private String polygonGeoJson;

    @DecimalMin("5.0")
    @DecimalMax("100000.0")
    private Double manualAreaSqM;

    private String roofType = "FLAT";

    @DecimalMin("0.40")
    @DecimalMax("1.00")
    private Double shadingFactor = 1.0;

    private String region = "DEFAULT";

    public List<GeoPointDto> getPolygonPoints() {
        return polygonPoints;
    }

    public void setPolygonPoints(List<GeoPointDto> polygonPoints) {
        this.polygonPoints = polygonPoints;
    }

    public String getPolygonGeoJson() {
        return polygonGeoJson;
    }

    public void setPolygonGeoJson(String polygonGeoJson) {
        this.polygonGeoJson = polygonGeoJson;
    }

    public Double getManualAreaSqM() {
        return manualAreaSqM;
    }

    public void setManualAreaSqM(Double manualAreaSqM) {
        this.manualAreaSqM = manualAreaSqM;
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

    public String getRegion() {
        return region;
    }

    public void setRegion(String region) {
        this.region = region;
    }
}
