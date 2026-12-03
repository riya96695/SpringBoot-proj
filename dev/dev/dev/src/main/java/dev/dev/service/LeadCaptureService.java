package dev.dev.service;

import dev.dev.dto.LeadResponse;
import dev.dev.dto.LeadSubmissionRequest;
import dev.dev.entity.LeadStage;
import dev.dev.entity.PropertyType;
import dev.dev.entity.SolarLead;
import dev.dev.repository.SolarLeadRepository;
import dwig.dwig.entity.RoofEstimate;
import dwig.dwig.service.SolarEstimationService;
import java.util.Locale;
import java.util.NoSuchElementException;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Validates, links to Dwig RoofEstimate records, and persists customer solar leads.
 */
@Service
public class LeadCaptureService {

    private final SolarLeadRepository solarLeadRepository;
    private final SolarEstimationService solarEstimationService;
    private final SpamProtectionService spamProtectionService;

    public LeadCaptureService(
            SolarLeadRepository solarLeadRepository,
            SolarEstimationService solarEstimationService,
            SpamProtectionService spamProtectionService) {
        this.solarLeadRepository = solarLeadRepository;
        this.solarEstimationService = solarEstimationService;
        this.spamProtectionService = spamProtectionService;
    }

    @Transactional
    public LeadResponse submitLead(LeadSubmissionRequest request, String clientIp) {
        spamProtectionService.validateSubmission(request, clientIp);

        SolarLead lead = new SolarLead();
        lead.setLeadCode("LD-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase(Locale.ROOT));
        lead.setCustomerName(request.getCustomerName().trim());
        lead.setEmail(request.getEmail().trim().toLowerCase(Locale.ROOT));
        lead.setPhone(request.getPhone().trim());
        lead.setCity(request.getCity().trim());
        lead.setPincode(trimToNull(request.getPincode()));
        lead.setAddress(trimToNull(request.getAddress()));
        lead.setPropertyType(request.getPropertyType() != null ? request.getPropertyType() : PropertyType.RESIDENTIAL);
        lead.setMonthlyElectricityBill(request.getMonthlyElectricityBill());
        lead.setRoofAreaSqM(request.getRoofAreaSqM());
        lead.setCustomerNotes(trimToNull(request.getCustomerNotes()));
        lead.setStage(LeadStage.NEW);
        lead.setSubmissionIp(trimToNull(clientIp));

        if (request.getEstimateCode() != null && !request.getEstimateCode().isBlank()) {
            String code = request.getEstimateCode().trim().toUpperCase(Locale.ROOT);
            RoofEstimate estimate = solarEstimationService.findOptionalByCode(code)
                    .orElseThrow(() -> new IllegalArgumentException("Referenced solar estimate code was not found: " + code));
            lead.setRoofEstimate(estimate);
            lead.setEstimateCode(estimate.getEstimateCode());
            lead.setEstimatedCapacityKw(estimate.getSystemCapacityKw());
            lead.setEstimatedInstallationCost(estimate.getEstimatedInstallationCost());
            lead.setEstimatedAnnualSavings(estimate.getEstimatedAnnualSavings());
            if (lead.getRoofAreaSqM() == null) {
                lead.setRoofAreaSqM(estimate.getRoofAreaSqM());
            }
        }

        SolarLead saved = solarLeadRepository.save(lead);
        return toResponse(saved);
    }

    @Transactional(readOnly = true)
    public LeadResponse getByLeadCode(String leadCode) {
        if (leadCode == null || leadCode.isBlank()) {
            throw new IllegalArgumentException("Lead code is required.");
        }
        SolarLead lead = solarLeadRepository.findByLeadCode(leadCode.trim().toUpperCase(Locale.ROOT))
                .orElseThrow(() -> new NoSuchElementException("Lead code not found: " + leadCode));
        return toResponse(lead);
    }

    @Transactional(readOnly = true)
    public LeadResponse getById(Long id) {
        SolarLead lead = solarLeadRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Lead not found: " + id));
        return toResponse(lead);
    }

    public LeadResponse toResponse(SolarLead entity) {
        LeadResponse dto = new LeadResponse();
        dto.setId(entity.getId());
        dto.setLeadCode(entity.getLeadCode());
        dto.setCustomerName(entity.getCustomerName());
        dto.setEmail(entity.getEmail());
        dto.setPhone(entity.getPhone());
        dto.setCity(entity.getCity());
        dto.setPincode(entity.getPincode());
        dto.setAddress(entity.getAddress());
        dto.setPropertyType(entity.getPropertyType());
        dto.setMonthlyElectricityBill(entity.getMonthlyElectricityBill());
        dto.setRoofAreaSqM(entity.getRoofAreaSqM());
        dto.setCustomerNotes(entity.getCustomerNotes());
        dto.setEstimateCode(entity.getEstimateCode());
        dto.setEstimatedCapacityKw(entity.getEstimatedCapacityKw());
        dto.setEstimatedInstallationCost(entity.getEstimatedInstallationCost());
        dto.setEstimatedAnnualSavings(entity.getEstimatedAnnualSavings());
        dto.setStage(entity.getStage());
        dto.setStageDisplayName(entity.getStage().getDisplayName());
        dto.setAssignedSalesRep(entity.getAssignedSalesRep());
        dto.setNextFollowUpDate(entity.getNextFollowUpDate());
        dto.setSpamFlagged(entity.isSpamFlagged());
        dto.setCreatedAt(entity.getCreatedAt());
        dto.setUpdatedAt(entity.getUpdatedAt());
        return dto;
    }

    private static String trimToNull(String val) {
        if (val == null) {
            return null;
        }
        String trimmed = val.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }
}
