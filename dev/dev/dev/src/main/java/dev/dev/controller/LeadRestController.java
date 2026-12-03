package dev.dev.controller;

import dev.dev.dto.LeadResponse;
import dev.dev.dto.LeadSubmissionRequest;
import dev.dev.service.LeadCaptureService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import java.util.LinkedHashMap;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Public REST API for submitting solar enquiries and tracking enquiry status by lead code.
 */
@RestController
@RequestMapping("/api/leads")
public class LeadRestController {

    private final LeadCaptureService leadCaptureService;

    public LeadRestController(LeadCaptureService leadCaptureService) {
        this.leadCaptureService = leadCaptureService;
    }

    @PostMapping
    public ResponseEntity<LeadResponse> submitLead(
            @Valid @RequestBody LeadSubmissionRequest request,
            HttpServletRequest httpRequest) {
        String clientIp = resolveClientIp(httpRequest);
        LeadResponse saved = leadCaptureService.submitLead(request, clientIp);
        return ResponseEntity.status(HttpStatus.CREATED).body(saved);
    }

    @GetMapping("/track/{leadCode}")
    public Map<String, Object> trackLead(@PathVariable("leadCode") String leadCode) {
        LeadResponse lead = leadCaptureService.getByLeadCode(leadCode);
        Map<String, Object> summary = new LinkedHashMap<>();
        summary.put("leadCode", lead.getLeadCode());
        summary.put("customerName", lead.getCustomerName());
        summary.put("city", lead.getCity());
        summary.put("stage", lead.getStage().name());
        summary.put("stageDisplayName", lead.getStageDisplayName());
        summary.put("estimateCode", lead.getEstimateCode());
        summary.put("estimatedCapacityKw", lead.getEstimatedCapacityKw());
        summary.put("nextFollowUpDate", lead.getNextFollowUpDate());
        summary.put("createdAt", lead.getCreatedAt());
        summary.put("updatedAt", lead.getUpdatedAt());
        return summary;
    }

    static String resolveClientIp(HttpServletRequest request) {
        String forwarded = request.getHeader("X-Forwarded-For");
        if (forwarded != null && !forwarded.isBlank()) {
            return forwarded.split(",")[0].trim();
        }
        return request.getRemoteAddr();
    }
}
