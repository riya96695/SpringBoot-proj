package dev.dev.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import dev.dev.dto.LeadResponse;
import dev.dev.dto.LeadSubmissionRequest;
import dev.dev.entity.LeadStage;
import dev.dev.entity.PropertyType;
import dev.dev.entity.SolarLead;
import dev.dev.repository.SolarLeadRepository;
import dwig.dwig.entity.RoofEstimate;
import dwig.dwig.service.SolarEstimationService;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class LeadCaptureServiceTest {

    @Mock
    private SolarLeadRepository solarLeadRepository;

    @Mock
    private SolarEstimationService solarEstimationService;

    private LeadCaptureService leadCaptureService;

    @BeforeEach
    void setUp() {
        SpamProtectionService spamProtectionService = new SpamProtectionService(solarLeadRepository);
        leadCaptureService = new LeadCaptureService(
                solarLeadRepository, solarEstimationService, spamProtectionService);
    }

    @Test
    void persistsEstimateBackedLeadAndCopiesSolarMetrics() {
        RoofEstimate estimate = new RoofEstimate();
        estimate.setId(55L);
        estimate.setEstimateCode("EST-9988AABB");
        estimate.setRoofAreaSqM(120.0);
        estimate.setSystemCapacityKw(8.8);
        estimate.setEstimatedInstallationCost(new BigDecimal("475600.00"));
        estimate.setEstimatedAnnualSavings(new BigDecimal("108500.00"));

        when(solarEstimationService.findOptionalByCode("EST-9988AABB")).thenReturn(Optional.of(estimate));
        when(solarLeadRepository.save(any(SolarLead.class))).thenAnswer(inv -> {
            SolarLead saved = inv.getArgument(0);
            saved.setId(10L);
            saved.setCreatedAt(LocalDateTime.now());
            saved.setUpdatedAt(LocalDateTime.now());
            return saved;
        });

        LeadSubmissionRequest req = new LeadSubmissionRequest();
        req.setCustomerName("Meera Nair");
        req.setEmail("meera@example.com");
        req.setPhone("9876543210");
        req.setCity("Pune");
        req.setPropertyType(PropertyType.RESIDENTIAL);
        req.setEstimateCode("est-9988aabb");
        req.setFormLoadedAtMs(System.currentTimeMillis() - 4_000L);

        LeadResponse resp = leadCaptureService.submitLead(req, "127.0.0.1");

        assertTrue(resp.getLeadCode().startsWith("LD-"));
        assertEquals("EST-9988AABB", resp.getEstimateCode());
        assertEquals(8.8, resp.getEstimatedCapacityKw());
        assertEquals(120.0, resp.getRoofAreaSqM());
        assertEquals(LeadStage.NEW, resp.getStage());
    }

    @Test
    void rejectsUnknownEstimateCode() {
        when(solarEstimationService.findOptionalByCode("EST-MISSING")).thenReturn(Optional.empty());

        LeadSubmissionRequest req = new LeadSubmissionRequest();
        req.setCustomerName("Meera Nair");
        req.setEmail("meera@example.com");
        req.setPhone("9876543210");
        req.setCity("Pune");
        req.setEstimateCode("EST-MISSING");

        assertThrows(IllegalArgumentException.class,
                () -> leadCaptureService.submitLead(req, "127.0.0.1"));
    }
}
