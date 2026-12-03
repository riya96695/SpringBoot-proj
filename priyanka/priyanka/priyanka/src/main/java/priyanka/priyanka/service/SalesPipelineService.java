package priyanka.priyanka.service;

import dev.dev.dto.LeadResponse;
import dev.dev.entity.LeadStage;
import dev.dev.entity.SolarLead;
import dev.dev.repository.SolarLeadRepository;
import dev.dev.service.LeadCaptureService;
import dev.dev.service.SpamProtectionService;
import jakarta.persistence.criteria.Predicate;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.NoSuchElementException;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import priyanka.priyanka.dto.LeadFilterCriteria;
import priyanka.priyanka.dto.LeadNoteRequest;
import priyanka.priyanka.dto.PipelineDashboardStats;
import priyanka.priyanka.dto.StageUpdateRequest;
import priyanka.priyanka.entity.LeadActivity;
import priyanka.priyanka.entity.LeadActivity.ActivityType;
import priyanka.priyanka.repository.LeadActivityRepository;

/**
 * Manages sales pipeline search, KPI aggregation, stage transitions, and activity logging.
 */
@Service
public class SalesPipelineService {

    private final SolarLeadRepository solarLeadRepository;
    private final LeadActivityRepository leadActivityRepository;
    private final LeadCaptureService leadCaptureService;
    private final SpamProtectionService spamProtectionService;

    public SalesPipelineService(
            SolarLeadRepository solarLeadRepository,
            LeadActivityRepository leadActivityRepository,
            LeadCaptureService leadCaptureService,
            SpamProtectionService spamProtectionService) {
        this.solarLeadRepository = solarLeadRepository;
        this.leadActivityRepository = leadActivityRepository;
        this.leadCaptureService = leadCaptureService;
        this.spamProtectionService = spamProtectionService;
    }

    @Transactional(readOnly = true)
    public PipelineDashboardStats getDashboardStats() {
        List<SolarLead> activeLeads = solarLeadRepository.findAllBySpamFlaggedFalseOrderByCreatedAtDesc();
        Map<LeadStage, Long> stageCounts = new EnumMap<>(LeadStage.class);
        for (LeadStage stage : LeadStage.values()) {
            stageCounts.put(stage, 0L);
        }

        double totalKw = 0.0;
        BigDecimal totalValue = BigDecimal.ZERO;
        BigDecimal wonValue = BigDecimal.ZERO;
        long wonCount = 0;

        for (SolarLead lead : activeLeads) {
            stageCounts.merge(lead.getStage(), 1L, Long::sum);
            if (lead.getEstimatedCapacityKw() != null) {
                totalKw += lead.getEstimatedCapacityKw();
            }
            if (lead.getEstimatedInstallationCost() != null) {
                totalValue = totalValue.add(lead.getEstimatedInstallationCost());
                if (lead.getStage() == LeadStage.WON) {
                    wonValue = wonValue.add(lead.getEstimatedInstallationCost());
                }
            }
            if (lead.getStage() == LeadStage.WON) {
                wonCount++;
            }
        }

        long activeCount = activeLeads.size();
        long spamLeads = solarLeadRepository.countBySpamFlaggedTrue();
        double conversionPct = activeCount > 0
                ? Math.round((wonCount * 10000.0) / activeCount) / 100.0
                : 0.0;

        return new PipelineDashboardStats(
                activeCount,
                spamLeads,
                spamProtectionService.getBlockedSpamCount(),
                stageCounts,
                Math.round(totalKw * 100.0) / 100.0,
                totalValue,
                wonValue,
                conversionPct
        );
    }

    @Transactional(readOnly = true)
    public List<LeadResponse> searchLeads(LeadFilterCriteria criteria) {
        LeadFilterCriteria effective = criteria != null ? criteria : new LeadFilterCriteria();
        Specification<SolarLead> spec = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            if (!effective.isIncludeSpam()) {
                predicates.add(cb.isFalse(root.get("spamFlagged")));
            }
            if (effective.getStage() != null) {
                predicates.add(cb.equal(root.get("stage"), effective.getStage()));
            }
            if (effective.getPropertyType() != null) {
                predicates.add(cb.equal(root.get("propertyType"), effective.getPropertyType()));
            }
            if (effective.getEstimateLinked() != null) {
                if (effective.getEstimateLinked()) {
                    predicates.add(cb.isNotNull(root.get("roofEstimate")));
                } else {
                    predicates.add(cb.isNull(root.get("roofEstimate")));
                }
            }
            if (effective.getKeyword() != null && !effective.getKeyword().isBlank()) {
                String pattern = "%" + effective.getKeyword().trim().toLowerCase(Locale.ROOT) + "%";
                predicates.add(cb.or(
                        cb.like(cb.lower(root.get("leadCode")), pattern),
                        cb.like(cb.lower(root.get("customerName")), pattern),
                        cb.like(cb.lower(root.get("email")), pattern),
                        cb.like(cb.lower(root.get("phone")), pattern),
                        cb.like(cb.lower(root.get("city")), pattern),
                        cb.like(cb.lower(cb.coalesce(root.get("estimateCode"), "")), pattern)
                ));
            }
            return cb.and(predicates.toArray(new Predicate[0]));
        };

        return solarLeadRepository.findAll(spec, Sort.by(Sort.Direction.DESC, "createdAt"))
                .stream()
                .map(leadCaptureService::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public SolarLead findLeadEntity(Long id) {
        return solarLeadRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Lead not found: " + id));
    }

    @Transactional(readOnly = true)
    public List<LeadActivity> getActivitiesForLead(Long leadId) {
        return leadActivityRepository.findByLeadIdOrderByCreatedAtDesc(leadId);
    }

    @Transactional
    public LeadResponse updateStageAndAssignment(Long leadId, StageUpdateRequest req, String actorUsername) {
        SolarLead lead = findLeadEntity(leadId);
        LeadStage previousStage = lead.getStage();
        LeadStage nextStage = req.getNewStage();

        lead.setStage(nextStage);
        if (req.getAssignedSalesRep() != null) {
            String rep = req.getAssignedSalesRep().trim();
            lead.setAssignedSalesRep(rep.isEmpty() ? null : rep);
        }
        lead.setNextFollowUpDate(req.getNextFollowUpDate());

        String noteText = req.getNote() != null && !req.getNote().isBlank()
                ? req.getNote().trim()
                : "Updated stage from " + previousStage.getDisplayName() + " to " + nextStage.getDisplayName();
        lead.setInternalSummary(truncate(noteText, 500));
        SolarLead saved = solarLeadRepository.save(lead);

        LeadActivity activity = new LeadActivity();
        activity.setLead(saved);
        activity.setActorUsername(normalizeActor(actorUsername));
        activity.setActivityType(previousStage != nextStage ? ActivityType.STAGE_CHANGE : ActivityType.ASSIGNMENT);
        activity.setPreviousStage(previousStage);
        activity.setNewStage(nextStage);
        activity.setNoteContent(noteText);
        leadActivityRepository.save(activity);

        return leadCaptureService.toResponse(saved);
    }

    @Transactional
    public LeadActivity addActivityNote(Long leadId, LeadNoteRequest req, String actorUsername) {
        SolarLead lead = findLeadEntity(leadId);
        ActivityType type = "CALL_LOGGED".equalsIgnoreCase(req.getActivityType())
                ? ActivityType.CALL_LOGGED
                : ActivityType.NOTE;

        String cleanNote = req.getNote().trim();
        lead.setInternalSummary(truncate(cleanNote, 500));
        solarLeadRepository.save(lead);

        LeadActivity activity = new LeadActivity();
        activity.setLead(lead);
        activity.setActorUsername(normalizeActor(actorUsername));
        activity.setActivityType(type);
        activity.setPreviousStage(lead.getStage());
        activity.setNewStage(lead.getStage());
        activity.setNoteContent(cleanNote);
        return leadActivityRepository.save(activity);
    }

    @Transactional
    public LeadResponse toggleSpamFlag(Long leadId, boolean spamFlagged, String reason, String actorUsername) {
        SolarLead lead = findLeadEntity(leadId);
        lead.setSpamFlagged(spamFlagged);
        lead.setSpamReason(spamFlagged ? truncate(reason != null ? reason : "Marked spam by admin", 200) : null);
        SolarLead saved = solarLeadRepository.save(lead);

        LeadActivity activity = new LeadActivity();
        activity.setLead(saved);
        activity.setActorUsername(normalizeActor(actorUsername));
        activity.setActivityType(ActivityType.SPAM_TOGGLE);
        activity.setPreviousStage(saved.getStage());
        activity.setNewStage(saved.getStage());
        activity.setNoteContent(spamFlagged ? "Flagged as spam" : "Restored from spam");
        leadActivityRepository.save(activity);

        return leadCaptureService.toResponse(saved);
    }

    @Transactional(readOnly = true)
    public String exportLeadsCsv(LeadFilterCriteria criteria) {
        List<LeadResponse> leads = searchLeads(criteria);
        StringBuilder sb = new StringBuilder();
        sb.append("Lead Code,Customer Name,Email,Phone,City,Property Type,Stage,Estimate Code,Capacity kW,Est Cost INR,Assigned Rep,Created At\n");
        for (LeadResponse lead : leads) {
            sb.append(csvCell(lead.getLeadCode())).append(',')
              .append(csvCell(lead.getCustomerName())).append(',')
              .append(csvCell(lead.getEmail())).append(',')
              .append(csvCell(lead.getPhone())).append(',')
              .append(csvCell(lead.getCity())).append(',')
              .append(csvCell(lead.getPropertyType() != null ? lead.getPropertyType().name() : "")).append(',')
              .append(csvCell(lead.getStage() != null ? lead.getStage().name() : "")).append(',')
              .append(csvCell(lead.getEstimateCode())).append(',')
              .append(csvCell(lead.getEstimatedCapacityKw() != null ? lead.getEstimatedCapacityKw().toString() : "")).append(',')
              .append(csvCell(lead.getEstimatedInstallationCost() != null ? lead.getEstimatedInstallationCost().toPlainString() : "")).append(',')
              .append(csvCell(lead.getAssignedSalesRep())).append(',')
              .append(csvCell(lead.getCreatedAt() != null ? lead.getCreatedAt().toString() : ""))
              .append('\n');
        }
        return sb.toString();
    }

    private static String csvCell(String raw) {
        if (raw == null) {
            return "\"\"";
        }
        String safe = raw;
        if (!safe.isEmpty()) {
            char first = safe.charAt(0);
            if (first == '=' || first == '+' || first == '-' || first == '@') {
                safe = "'" + safe;
            }
        }
        return "\"" + safe.replace("\"", "\"\"") + "\"";
    }

    private static String normalizeActor(String actor) {
        return (actor == null || actor.isBlank()) ? "admin" : actor.trim();
    }

    private static String truncate(String val, int maxLen) {
        if (val == null || val.length() <= maxLen) {
            return val;
        }
        return val.substring(0, maxLen);
    }
}
