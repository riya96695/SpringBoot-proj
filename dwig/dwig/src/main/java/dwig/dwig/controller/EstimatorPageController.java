package dwig.dwig.controller;

import dwig.dwig.dto.EstimateResponse;
import dwig.dwig.service.PricingRuleService;
import dwig.dwig.service.SolarEstimationService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * Serves the interactive Leaflet rooftop solar estimator page.
 */
@Controller
public class EstimatorPageController {

    private final PricingRuleService pricingRuleService;
    private final SolarEstimationService solarEstimationService;

    public EstimatorPageController(
            PricingRuleService pricingRuleService,
            SolarEstimationService solarEstimationService) {
        this.pricingRuleService = pricingRuleService;
        this.solarEstimationService = solarEstimationService;
    }

    @GetMapping({"/estimator", "/calculator"})
    public String showEstimator(
            @RequestParam(name = "code", required = false) String estimateCode,
            Model model) {
        model.addAttribute("pageTitle", "Rooftop Solar Estimator");
        model.addAttribute("defaultRule", pricingRuleService.getActiveRuleDto("DEFAULT"));
        model.addAttribute("commercialRule", pricingRuleService.getActiveRuleDto("COMMERCIAL"));
        model.addAttribute("allRules", pricingRuleService.listAllRules());
        model.addAttribute("recentEstimates", solarEstimationService.getRecentEstimates());

        if (estimateCode != null && !estimateCode.isBlank()) {
            solarEstimationService.findOptionalByCode(estimateCode)
                    .ifPresent(found -> model.addAttribute("preloadedEstimate", solarEstimationService.toResponse(found)));
        }
        return "dwig/estimator";
    }
}
