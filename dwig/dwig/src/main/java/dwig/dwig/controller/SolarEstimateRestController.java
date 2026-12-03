package dwig.dwig.controller;

import dwig.dwig.dto.EstimateRequest;
import dwig.dwig.dto.EstimateResponse;
import dwig.dwig.dto.PricingRuleDto;
import dwig.dwig.service.PricingRuleService;
import dwig.dwig.service.SolarEstimationService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * Public REST API for rooftop solar estimation and active pricing rules.
 */
@RestController
@RequestMapping("/api")
public class SolarEstimateRestController {

    private final SolarEstimationService solarEstimationService;
    private final PricingRuleService pricingRuleService;

    public SolarEstimateRestController(
            SolarEstimationService solarEstimationService,
            PricingRuleService pricingRuleService) {
        this.solarEstimationService = solarEstimationService;
        this.pricingRuleService = pricingRuleService;
    }

    @PostMapping("/estimates")
    public ResponseEntity<EstimateResponse> createEstimate(@Valid @RequestBody EstimateRequest request) {
        EstimateResponse response = solarEstimationService.calculateAndSave(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/estimates/{id}")
    public EstimateResponse getEstimateById(@PathVariable("id") Long id) {
        return solarEstimationService.getEstimateById(id);
    }

    @GetMapping("/estimates/code/{estimateCode}")
    public EstimateResponse getEstimateByCode(@PathVariable("estimateCode") String estimateCode) {
        return solarEstimationService.getEstimateByCode(estimateCode);
    }

    @GetMapping("/estimates/recent")
    public List<EstimateResponse> getRecentEstimates() {
        return solarEstimationService.getRecentEstimates();
    }

    @GetMapping("/pricing-rules/active")
    public PricingRuleDto getActivePricingRule(
            @RequestParam(name = "region", defaultValue = "DEFAULT") String region) {
        return pricingRuleService.getActiveRuleDto(region);
    }

    @GetMapping("/pricing-rules")
    public List<PricingRuleDto> listPricingRules() {
        return pricingRuleService.listAllRules();
    }
}
