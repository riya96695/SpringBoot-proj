package dwig.dwig.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import dwig.dwig.dto.GeoPointDto;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Service;

/**
 * Computes geodesic rooftop polygon area and centroid from drawn coordinates or GeoJSON.
 */
@Service
public class RoofGeometryService {

    private static final double WGS84_EARTH_RADIUS_METERS = 6_378_137.0;
    private static final double MIN_ROOF_AREA_SQM = 5.0;
    private static final double MAX_ROOF_AREA_SQM = 100_000.0;

    private final ObjectMapper objectMapper;

    public RoofGeometryService(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    public GeometrySummary analyze(List<GeoPointDto> points, String geoJson, Double manualAreaSqM) {
        List<GeoPointDto> resolvedPoints = points;
        if ((resolvedPoints == null || resolvedPoints.isEmpty()) && geoJson != null && !geoJson.isBlank()) {
            resolvedPoints = parseGeoJsonPoints(geoJson);
        }

        if (resolvedPoints != null && !resolvedPoints.isEmpty()) {
            if (resolvedPoints.size() < 3) {
                throw new IllegalArgumentException("At least 3 rooftop polygon vertices are required.");
            }
            double computedArea = round2(computeGeodesicAreaSqM(resolvedPoints));
            validateAreaRange(computedArea);
            GeoPointDto centroid = computeCentroid(resolvedPoints);
            String normalizedJson = toPolygonGeoJson(resolvedPoints);
            return new GeometrySummary(computedArea, centroid.getLat(), centroid.getLng(), normalizedJson);
        }

        if (manualAreaSqM != null) {
            double area = round2(manualAreaSqM);
            validateAreaRange(area);
            return new GeometrySummary(area, null, null, null);
        }

        throw new IllegalArgumentException("Provide either rooftop polygon coordinates, GeoJSON, or a roof area in sq.m.");
    }

    public double computeGeodesicAreaSqM(List<GeoPointDto> vertices) {
        int count = vertices.size();
        if (count < 3) {
            return 0.0;
        }
        double sum = 0.0;
        for (int i = 0; i < count; i++) {
            GeoPointDto current = vertices.get(i);
            GeoPointDto next = vertices.get((i + 1) % count);
            double lon1 = Math.toRadians(current.getLng());
            double lat1 = Math.toRadians(current.getLat());
            double lon2 = Math.toRadians(next.getLng());
            double lat2 = Math.toRadians(next.getLat());
            sum += (lon2 - lon1) * (2.0 + Math.sin(lat1) + Math.sin(lat2));
        }
        return Math.abs(sum * WGS84_EARTH_RADIUS_METERS * WGS84_EARTH_RADIUS_METERS / 2.0);
    }

    private GeoPointDto computeCentroid(List<GeoPointDto> vertices) {
        double latSum = 0.0;
        double lngSum = 0.0;
        for (GeoPointDto pt : vertices) {
            latSum += pt.getLat();
            lngSum += pt.getLng();
        }
        return new GeoPointDto(
                round6(latSum / vertices.size()),
                round6(lngSum / vertices.size())
        );
    }

    private List<GeoPointDto> parseGeoJsonPoints(String geoJson) {
        try {
            JsonNode root = objectMapper.readTree(geoJson);
            JsonNode coordsNode = root.has("geometry") ? root.get("geometry").get("coordinates") : root.get("coordinates");
            if (coordsNode == null || !coordsNode.isArray() || coordsNode.isEmpty()) {
                throw new IllegalArgumentException("Invalid GeoJSON polygon coordinates.");
            }
            JsonNode outerRing = coordsNode.get(0);
            List<GeoPointDto> parsed = new ArrayList<>();
            for (JsonNode pair : outerRing) {
                if (pair.isArray() && pair.size() >= 2) {
                    parsed.add(new GeoPointDto(pair.get(1).asDouble(), pair.get(0).asDouble()));
                }
            }
            if (parsed.size() >= 4) {
                GeoPointDto first = parsed.get(0);
                GeoPointDto last = parsed.get(parsed.size() - 1);
                if (Double.compare(first.getLat(), last.getLat()) == 0
                        && Double.compare(first.getLng(), last.getLng()) == 0) {
                    parsed.remove(parsed.size() - 1);
                }
            }
            return parsed;
        } catch (JsonProcessingException ex) {
            throw new IllegalArgumentException("Unable to parse polygon GeoJSON payload.", ex);
        }
    }

    private String toPolygonGeoJson(List<GeoPointDto> vertices) {
        List<double[]> ring = new ArrayList<>();
        for (GeoPointDto pt : vertices) {
            ring.add(new double[] { pt.getLng(), pt.getLat() });
        }
        GeoPointDto first = vertices.get(0);
        ring.add(new double[] { first.getLng(), first.getLat() });

        Map<String, Object> polygon = new LinkedHashMap<>();
        polygon.put("type", "Polygon");
        polygon.put("coordinates", List.of(ring));
        try {
            return objectMapper.writeValueAsString(polygon);
        } catch (JsonProcessingException ex) {
            throw new IllegalStateException("Failed to serialize polygon GeoJSON.", ex);
        }
    }

    private void validateAreaRange(double areaSqM) {
        if (areaSqM < MIN_ROOF_AREA_SQM || areaSqM > MAX_ROOF_AREA_SQM) {
            throw new IllegalArgumentException(
                    "Roof area must be between " + MIN_ROOF_AREA_SQM + " and " + MAX_ROOF_AREA_SQM + " sq.m (calculated: " + areaSqM + ")."
            );
        }
    }

    private static double round2(double val) {
        return Math.round(val * 100.0) / 100.0;
    }

    private static double round6(double val) {
        return Math.round(val * 1_000_000.0) / 1_000_000.0;
    }

    public record GeometrySummary(double roofAreaSqM, Double centerLat, Double centerLng, String polygonGeoJson) {
    }
}
