package priyanka.priyanka.controller;

import dev.dev.dto.LeadResponse;
import dev.dev.entity.LeadStage;
import dev.dev.entity.PropertyType;
import dwig.dwig.dto.PricingRuleDto;
import dwig.dwig.service.PricingRuleService;
import jakarta.validation.Valid;
import java.security.Principal;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import priyanka.priyanka.dto.LeadFilterCriteria;
import priyanka.priyanka.dto.LeadNoteRequest;
import priyanka.priyanka.dto.PipelineDashboardStats;
import priyanka.priyanka.dto.StageUpdateRequest;
import priyanka.priyanka.entity.LeadActivity;
import priyanka.priyanka.service.SalesPipelineService;

/**
 * Authenticated JSON endpoints for sales pipeline analytics, lead progression, and pricing rules.
 */
@RestController
@RequestMapping("/api/admin")
public class AdminPipelineRestController {

    private final SalesPipelineService salesPipelineService;
    private final PricingRuleService pricingRuleService;

    public AdminPipelineRestController(
            SalesPipelineService salesPipelineService,
            PricingRuleService pricingRuleService) {
        this.salesPipelineService = salesPipelineService;
        this.pricingRuleService = pricingRuleService;
    }

    @GetMapping("/stats")
    public PipelineDashboardStats stats() {
        return salesPipelineService.getDashboardStats();
    }

    @GetMapping("/leads")
    public List<LeadResponse> listLeads(
            @RequestParam(name = "keyword", required = false) String keyword,
            @RequestParam(name = "stage", required = false) LeadStage stage,
            @RequestParam(name = "propertyType", required = false) PropertyType propertyType,
            @RequestParam(name = "estimateLinked", required = false) Boolean estimateLinked,
            @RequestParam(name = "includeSpam", defaultValue = "false") boolean includeSpam) {
        LeadFilterCriteria filter = new LeadFilterCriteria();
        filter.setKeyword(keyword);
        filter.setStage(stage);
        filter.setPropertyType(propertyType);
        filter.setEstimateLinked(estimateLinked);
        filter.setIncludeSpam(includeSpam);
        return salesPipelineService.searchLeads(filter);
    }

    @PatchMapping("/leads/{id}/stage")
    public LeadResponse patchStage(
            @PathVariable("id") Long id,
            @Valid @RequestBody StageUpdateRequest request,
            Principal principal) {
        String actor = principal != null ? principal.getName() : "admin";
        return salesPipelineService.updateStageAndAssignment(id, request, actor);
    }

    @PostMapping("/leads/{id}/notes")
    public Map<String, Object> createNote(
            @PathVariable("id") Long id,
            @Valid @RequestBody LeadNoteRequest request,
            Principal principal) {
        String actor = principal != null ? principal.getName() : "admin";
        LeadActivity saved = salesPipelineService.addActivityNote(id, request, actor);
        return Map.of(
                "id", saved.getId(),
                "activityType", saved.getActivityType().name(),
                "actorUsername", saved.getActorUsername(),
                "noteContent", saved.getNoteContent(),
                "createdAt", saved.getCreatedAt()
        );
    }

    @GetMapping("/pricing-rules")
    public List<PricingRuleDto> allPricingRules() {
        return pricingRuleService.listAllRules();
    }

    @PostMapping("/pricing-rules")
    @ResponseStatus(HttpStatus.CREATED)
    public PricingRuleDto createRule(@Valid @RequestBody PricingRuleDto dto) {
        return pricingRuleService.createRule(dto);
    }

    @PutMapping("/pricing-rules/{id}")
    public PricingRuleDto updateRule(
            @PathVariable("id") Long id,
            @Valid @RequestBody PricingRuleDto dto) {
        return pricingRuleService.updateRule(id, dto);
    }

    @ExceptionHandler(NoSuchElementException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public Map<String, String> notFound(NoSuchElementException ex) {
        return Map.of("error", "Not Found", "message", ex.getMessage());
    }
}
