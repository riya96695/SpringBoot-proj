package priyanka.priyanka.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import dev.dev.entity.LeadStage;
import dev.dev.entity.PropertyType;
import dev.dev.entity.SolarLead;
import dev.dev.repository.SolarLeadRepository;
import dev.dev.service.LeadCaptureService;
import dev.dev.service.SpamProtectionService;
import dwig.dwig.service.SolarEstimationService;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import priyanka.priyanka.dto.LeadFilterCriteria;
import priyanka.priyanka.dto.LeadNoteRequest;
import priyanka.priyanka.dto.PipelineDashboardStats;
import priyanka.priyanka.dto.StageUpdateRequest;
import priyanka.priyanka.entity.LeadActivity;
import priyanka.priyanka.entity.LeadActivity.ActivityType;
import priyanka.priyanka.repository.LeadActivityRepository;

@ExtendWith(MockitoExtension.class)
class SalesPipelineServiceTest {

    @Mock
    private SolarLeadRepository solarLeadRepository;

    @Mock
    private LeadActivityRepository leadActivityRepository;

    @Mock
    private SolarEstimationService solarEstimationService;

    private SpamProtectionService spamProtectionService;
    private LeadCaptureService leadCaptureService;
    private SalesPipelineService salesPipelineService;

    @BeforeEach
    void setUp() {
        spamProtectionService = new SpamProtectionService(solarLeadRepository);
        leadCaptureService = new LeadCaptureService(
                solarLeadRepository, solarEstimationService, spamProtectionService);
        salesPipelineService = new SalesPipelineService(
                solarLeadRepository, leadActivityRepository, leadCaptureService, spamProtectionService);
    }

    private SolarLead sampleLead(Long id, String code, LeadStage stage, double kw, String cost) {
        SolarLead lead = new SolarLead();
        lead.setId(id);
        lead.setLeadCode(code);
        lead.setCustomerName("Rohan Kapoor");
        lead.setEmail("rohan@example.com");
        lead.setPhone("+91 9876543210");
        lead.setCity("Bengaluru");
        lead.setPropertyType(PropertyType.RESIDENTIAL);
        lead.setStage(stage);
        lead.setEstimatedCapacityKw(kw);
        lead.setEstimatedInstallationCost(new BigDecimal(cost));
        lead.setCreatedAt(LocalDateTime.now());
        lead.setUpdatedAt(LocalDateTime.now());
        return lead;
    }

    @Test
    void aggregatesPipelineStatsAndConversionRate() {
        SolarLead newLead = sampleLead(1L, "LD-1001", LeadStage.NEW, 5.5, "304000.00");
        SolarLead wonLead = sampleLead(2L, "LD-1002", LeadStage.WON, 10.0, "538000.00");

        when(solarLeadRepository.findAllBySpamFlaggedFalseOrderByCreatedAtDesc())
                .thenReturn(List.of(newLead, wonLead));
        when(solarLeadRepository.countBySpamFlaggedTrue()).thenReturn(1L);

        PipelineDashboardStats stats = salesPipelineService.getDashboardStats();

        assertEquals(2L, stats.totalActiveLeads());
        assertEquals(1L, stats.spamFlaggedLeads());
        assertEquals(15.5, stats.totalEstimatedKw());
        assertEquals(new BigDecimal("842000.00"), stats.totalPipelineValueInr());
        assertEquals(new BigDecimal("538000.00"), stats.wonValueInr());
        assertEquals(50.0, stats.conversionRatePct());
        assertEquals(1L, stats.stageCounts().get(LeadStage.NEW));
        assertEquals(1L, stats.stageCounts().get(LeadStage.WON));
    }

    @Test
    void updatesStageAndRecordsAuditActivity() {
        SolarLead existing = sampleLead(10L, "LD-2001", LeadStage.NEW, 6.0, "330000.00");
        when(solarLeadRepository.findById(10L)).thenReturn(Optional.of(existing));
        when(solarLeadRepository.save(any(SolarLead.class))).thenAnswer(inv -> inv.getArgument(0));
        when(leadActivityRepository.save(any(LeadActivity.class))).thenAnswer(inv -> inv.getArgument(0));

        StageUpdateRequest req = new StageUpdateRequest();
        req.setNewStage(LeadStage.SITE_SURVEY_SCHEDULED);
        req.setAssignedSalesRep("Priyanka");
        req.setNextFollowUpDate(LocalDate.of(2026, 12, 10));
        req.setNote("Site survey booked for Thursday morning.");

        var updated = salesPipelineService.updateStageAndAssignment(10L, req, "priyanka");

        assertEquals(LeadStage.SITE_SURVEY_SCHEDULED, updated.getStage());
        assertEquals("Priyanka", updated.getAssignedSalesRep());

        ArgumentCaptor<LeadActivity> captor = ArgumentCaptor.forClass(LeadActivity.class);
        verify(leadActivityRepository).save(captor.capture());
        assertEquals(ActivityType.STAGE_CHANGE, captor.getValue().getActivityType());
        assertEquals(LeadStage.NEW, captor.getValue().getPreviousStage());
        assertEquals(LeadStage.SITE_SURVEY_SCHEDULED, captor.getValue().getNewStage());
        assertEquals("priyanka", captor.getValue().getActorUsername());
    }

    @Test
    void logsCallNoteAndTogglesSpamSafely() {
        SolarLead existing = sampleLead(20L, "LD-3001", LeadStage.CONTACTED, 4.4, "246800.00");
        when(solarLeadRepository.findById(20L)).thenReturn(Optional.of(existing));
        when(solarLeadRepository.save(any(SolarLead.class))).thenAnswer(inv -> inv.getArgument(0));
        when(leadActivityRepository.save(any(LeadActivity.class))).thenAnswer(inv -> inv.getArgument(0));

        LeadNoteRequest noteReq = new LeadNoteRequest();
        noteReq.setActivityType("CALL_LOGGED");
        noteReq.setNote("Customer confirmed 3-phase meter availability.");

        LeadActivity activity = salesPipelineService.addActivityNote(20L, noteReq, "");
        assertEquals(ActivityType.CALL_LOGGED, activity.getActivityType());
        assertEquals("admin", activity.getActorUsername());

        var flagged = salesPipelineService.toggleSpamFlag(20L, true, "Fake number", "admin");
        assertTrue(flagged.isSpamFlagged());

        var restored = salesPipelineService.toggleSpamFlag(20L, false, null, "admin");
        assertFalse(restored.isSpamFlagged());
    }

    @SuppressWarnings("unchecked")
    @Test
    void exportsCsvAndNeutralizesFormulaInjection() {
        SolarLead formulaLead = sampleLead(30L, "LD-4001", LeadStage.PROPOSAL_SENT, 8.0, "434000.00");
        formulaLead.setCustomerName("=CMD|' /C calc'!A0");
        when(solarLeadRepository.findAll(any(Specification.class), any(Sort.class)))
                .thenReturn(List.of(formulaLead));

        String csv = salesPipelineService.exportLeadsCsv(new LeadFilterCriteria());

        assertNotNull(csv);
        assertTrue(csv.startsWith("Lead Code,Customer Name,Email"));
        assertTrue(csv.contains("\"'=CMD|"));
    }
}
