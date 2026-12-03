package dwig.dwig.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import com.fasterxml.jackson.databind.ObjectMapper;
import dwig.dwig.dto.EstimateRequest;
import dwig.dwig.dto.EstimateResponse;
import dwig.dwig.entity.PricingRule;
import dwig.dwig.entity.RoofEstimate;
import dwig.dwig.repository.RoofEstimateRepository;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class SolarEstimationServiceTest {

    @Mock
    private PricingRuleService pricingRuleService;

    @Mock
    private RoofEstimateRepository roofEstimateRepository;

    private SolarEstimationService solarEstimationService;

    @BeforeEach
    void setUp() {
        RoofGeometryService geometryService = new RoofGeometryService(new ObjectMapper());
        solarEstimationService = new SolarEstimationService(
                geometryService, pricingRuleService, roofEstimateRepository);
    }

    @Test
    void calculatesSolarCapacityYieldAndPaybackFromManualArea() {
        PricingRule rule = new PricingRule();
        rule.setId(1L);
        rule.setRuleName("Standard Residential Rooftop 2026");
        rule.setRegion("DEFAULT");
        rule.setPanelWattageWatts(550.0);
        rule.setPanelAreaSqM(2.58);
        rule.setUsableRoofRatio(0.75);
        rule.setPeakSunHoursPerDay(4.8);
        rule.setSystemEfficiency(0.82);
        rule.setCostPerKw(new BigDecimal("52000.00"));
        rule.setBaseInstallationFee(new BigDecimal("18000.00"));
        rule.setElectricityTariffPerKwh(new BigDecimal("8.50"));
        rule.setCo2KgPerKwh(0.82);

        when(pricingRuleService.getActiveRule("DEFAULT")).thenReturn(rule);
        when(roofEstimateRepository.save(any(RoofEstimate.class))).thenAnswer(inv -> {
            RoofEstimate saved = inv.getArgument(0);
            saved.setId(101L);
            saved.setCreatedAt(LocalDateTime.now());
            return saved;
        });

        EstimateRequest request = new EstimateRequest();
        request.setManualAreaSqM(100.0);
        request.setRoofType("FLAT");
        request.setShadingFactor(1.0);
        request.setRegion("DEFAULT");

        EstimateResponse response = solarEstimationService.calculateAndSave(request);

        assertEquals(100.0, response.getRoofAreaSqM());
        assertEquals(75.0, response.getUsableAreaSqM());
        assertEquals(29, response.getPanelCount()); // floor(75 / 2.58) = 29
        assertEquals(15.95, response.getSystemCapacityKw()); // 29 * 0.55 = 15.95 kW
        assertTrue(response.getEstimateCode().startsWith("EST-"));
        assertTrue(response.getEstimatedInstallationCost().compareTo(BigDecimal.ZERO) > 0);
        assertTrue(response.getPaybackYears() > 0.0);
        assertNotNull(response.getPricingRuleName());
    }
}
