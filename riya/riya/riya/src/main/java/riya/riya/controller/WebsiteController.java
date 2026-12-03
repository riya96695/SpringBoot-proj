package riya.riya.controller;

import dwig.dwig.service.PricingRuleService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import riya.riya.service.CmsContentService;

/**
 * Public marketing and educational website controller owned by Riya's module.
 */
@Controller
public class WebsiteController {

    private final CmsContentService cmsContentService;
    private final PricingRuleService pricingRuleService;

    public WebsiteController(
            CmsContentService cmsContentService,
            PricingRuleService pricingRuleService) {
        this.cmsContentService = cmsContentService;
        this.pricingRuleService = pricingRuleService;
    }

    @GetMapping({"/", "/home"})
    public String home(Model model) {
        model.addAttribute("pageTitle", "Rooftop Solar Estimator & Clean Energy Platform");
        model.addAttribute("metaDescription", "Measure your rooftop on satellite maps, estimate solar kW & bill savings, and book a certified site survey with PS07 Solar.");
        model.addAttribute("cmsBlocks", cmsContentService.getBlocksByKey());
        model.addAttribute("caseStudies", cmsContentService.listPublishedCaseStudies());
        model.addAttribute("faqs", cmsContentService.listPublishedFaqs());
        model.addAttribute("defaultRule", pricingRuleService.getActiveRuleDto("DEFAULT"));
        model.addAttribute("commercialRule", pricingRuleService.getActiveRuleDto("COMMERCIAL"));
        return "riya/home";
    }

    @GetMapping("/about")
    public String about(Model model) {
        model.addAttribute("pageTitle", "About Our Solar Engineering");
        model.addAttribute("metaDescription", "Learn how PS07 Solar delivers turnkey residential, commercial, and industrial rooftop solar systems across India.");
        model.addAttribute("cmsBlocks", cmsContentService.getBlocksByKey());
        return "riya/about";
    }

    @GetMapping("/projects")
    public String projects(Model model) {
        model.addAttribute("pageTitle", "Solar Installation Case Studies");
        model.addAttribute("metaDescription", "Explore real residential, commercial, and industrial rooftop solar deployments and annual tariff savings.");
        model.addAttribute("caseStudies", cmsContentService.listPublishedCaseStudies());
        return "riya/projects";
    }

    @GetMapping("/faq")
    public String faq(Model model) {
        model.addAttribute("pageTitle", "Solar Estimator & Subsidy FAQs");
        model.addAttribute("metaDescription", "Answers on rooftop solar sizing, PM Surya Ghar subsidies, DISCOM net metering, warranties, and tracking.");
        model.addAttribute("faqs", cmsContentService.listPublishedFaqs());
        return "riya/faq";
    }

    @GetMapping("/login")
    public String login(Model model) {
        model.addAttribute("pageTitle", "Admin & Sales Sign In");
        return "riya/login";
    }
}
