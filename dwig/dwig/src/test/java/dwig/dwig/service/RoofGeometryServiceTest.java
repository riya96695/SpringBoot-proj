package dwig.dwig.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.fasterxml.jackson.databind.ObjectMapper;
import dwig.dwig.dto.GeoPointDto;
import dwig.dwig.service.RoofGeometryService.GeometrySummary;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class RoofGeometryServiceTest {

    private RoofGeometryService roofGeometryService;

    @BeforeEach
    void setUp() {
        roofGeometryService = new RoofGeometryService(new ObjectMapper());
    }

    @Test
    void computesGeodesicAreaAndCentroidForPolygonPoints() {
        // Approx 20m x 15m rooftop polygon near Bengaluru (12.9716, 77.5946)
        List<GeoPointDto> points = List.of(
                new GeoPointDto(12.971600, 77.594600),
                new GeoPointDto(12.971600, 77.594784),
                new GeoPointDto(12.971735, 77.594784),
                new GeoPointDto(12.971735, 77.594600)
        );

        GeometrySummary summary = roofGeometryService.analyze(points, null, null);

        assertTrue(summary.roofAreaSqM() > 250.0 && summary.roofAreaSqM() < 350.0,
                "Expected ~300 sq.m area, got " + summary.roofAreaSqM());
        assertNotNull(summary.centerLat());
        assertNotNull(summary.centerLng());
        assertTrue(summary.polygonGeoJson().contains("\"Polygon\""));
    }

    @Test
    void parsesGeoJsonPolygonAndDropsClosingDuplicatePoint() {
        String geoJson = """
                {
                  "type": "Feature",
                  "geometry": {
                    "type": "Polygon",
                    "coordinates": [[
                      [77.594600, 12.971600],
                      [77.594784, 12.971600],
                      [77.594784, 12.971735],
                      [77.594600, 12.971735],
                      [77.594600, 12.971600]
                    ]]
                  }
                }
                """;

        GeometrySummary summary = roofGeometryService.analyze(null, geoJson, null);
        assertTrue(summary.roofAreaSqM() > 250.0 && summary.roofAreaSqM() < 350.0);
    }

    @Test
    void supportsManualAreaFallback() {
        GeometrySummary summary = roofGeometryService.analyze(null, null, 120.0);
        assertEquals(120.0, summary.roofAreaSqM());
    }

    @Test
    void rejectsFewerThanThreeVerticesOrOutOfRangeArea() {
        List<GeoPointDto> twoPoints = List.of(
                new GeoPointDto(12.9716, 77.5946),
                new GeoPointDto(12.9717, 77.5947)
        );
        assertThrows(IllegalArgumentException.class,
                () -> roofGeometryService.analyze(twoPoints, null, null));
        assertThrows(IllegalArgumentException.class,
                () -> roofGeometryService.analyze(null, null, 2.0));
        assertThrows(IllegalArgumentException.class,
                () -> roofGeometryService.analyze(null, null, null));
    }
}
