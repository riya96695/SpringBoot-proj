package priyanka.priyanka.dto;

import dev.dev.entity.LeadStage;
import java.math.BigDecimal;
import java.util.Map;

/**
 * Aggregated KPI metrics for the admin sales pipeline dashboard.
 */
public record PipelineDashboardStats(
        long totalActiveLeads,
        long spamFlaggedLeads,
        long blockedSpamAttempts,
        Map<LeadStage, Long> stageCounts,
        double totalEstimatedKw,
        BigDecimal totalPipelineValueInr,
        BigDecimal wonValueInr,
        double conversionRatePct
) {
}
