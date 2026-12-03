package priyanka.priyanka.controller;

import dev.dev.dto.LeadResponse;
import dev.dev.entity.LeadStage;
import dev.dev.entity.PropertyType;
import dev.dev.entity.SolarLead;
import dwig.dwig.dto.PricingRuleDto;
import dwig.dwig.service.PricingRuleService;
import dwig.dwig.service.SolarEstimationService;
import jakarta.validation.Valid;
import java.nio.charset.StandardCharsets;
import java.security.Principal;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import priyanka.priyanka.dto.LeadFilterCriteria;
import priyanka.priyanka.dto.LeadNoteRequest;
import priyanka.priyanka.dto.StageUpdateRequest;
import priyanka.priyanka.service.SalesPipelineService;

/**
 * Admin MVC workflow for sales pipeline tracking, lead filtering, notes, CSV export, and pricing rules.
 */
@Controller
@RequestMapping("/admin")
public class AdminDashboardController {

    private final SalesPipelineService salesPipelineService;
    private final PricingRuleService pricingRuleService;
    private final SolarEstimationService solarEstimationService;

    public AdminDashboardController(
            SalesPipelineService salesPipelineService,
            PricingRuleService pricingRuleService,
            SolarEstimationService solarEstimationService) {
        this.salesPipelineService = salesPipelineService;
        this.pricingRuleService = pricingRuleService;
        this.solarEstimationService = solarEstimationService;
    }

    @GetMapping({"", "/", "/leads"})
    public String dashboard(
            @ModelAttribute("filter") LeadFilterCriteria filter,
            Model model) {
        model.addAttribute("pageTitle", "Sales Pipeline Dashboard");
        model.addAttribute("stats", salesPipelineService.getDashboardStats());
        model.addAttribute("leads", salesPipelineService.searchLeads(filter));
        model.addAttribute("stages", LeadStage.values());
        model.addAttribute("propertyTypes", PropertyType.values());
        return "priyanka/dashboard";
    }

    @GetMapping("/leads/{id}")
    public String leadDetail(@PathVariable("id") Long id, Model model) {
        SolarLead leadEntity = salesPipelineService.findLeadEntity(id);
        LeadResponse lead = salesPipelineService.searchLeads(null).stream()
                .filter(l -> l.getId().equals(id))
                .findFirst()
                .orElse(null);
        if (lead == null) {
            LeadFilterCriteria withSpam = new LeadFilterCriteria();
            withSpam.setIncludeSpam(true);
            lead = salesPipelineService.searchLeads(withSpam).stream()
                    .filter(l -> l.getId().equals(id))
                    .findFirst()
                    .orElseThrow();
        }

        StageUpdateRequest stageForm = new StageUpdateRequest();
        stageForm.setNewStage(leadEntity.getStage());
        stageForm.setAssignedSalesRep(leadEntity.getAssignedSalesRep());
        stageForm.setNextFollowUpDate(leadEntity.getNextFollowUpDate());

        model.addAttribute("pageTitle", "Lead " + leadEntity.getLeadCode());
        model.addAttribute("lead", lead);
        model.addAttribute("activities", salesPipelineService.getActivitiesForLead(id));
        model.addAttribute("stages", LeadStage.values());
        model.addAttribute("stageForm", stageForm);
        model.addAttribute("noteForm", new LeadNoteRequest());

        if (leadEntity.getRoofEstimate() != null) {
            model.addAttribute("linkedEstimate", solarEstimationService.toResponse(leadEntity.getRoofEstimate()));
        }
        return "priyanka/lead-detail";
    }

    @PostMapping("/leads/{id}/stage")
    public String updateStage(
            @PathVariable("id") Long id,
            @Valid @ModelAttribute("stageForm") StageUpdateRequest stageForm,
            BindingResult bindingResult,
            Principal principal,
            RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            redirectAttributes.addFlashAttribute("flashError", "Invalid stage update fields.");
            return "redirect:/admin/leads/" + id;
        }
        String actor = principal != null ? principal.getName() : "admin";
        salesPipelineService.updateStageAndAssignment(id, stageForm, actor);
        redirectAttributes.addFlashAttribute("flashSuccess", "Pipeline stage and assignment updated.");
        return "redirect:/admin/leads/" + id;
    }

    @PostMapping("/leads/{id}/notes")
    public String addNote(
            @PathVariable("id") Long id,
            @Valid @ModelAttribute("noteForm") LeadNoteRequest noteForm,
            BindingResult bindingResult,
            Principal principal,
            RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            redirectAttributes.addFlashAttribute("flashError", "Note text cannot be empty.");
            return "redirect:/admin/leads/" + id;
        }
        String actor = principal != null ? principal.getName() : "admin";
        salesPipelineService.addActivityNote(id, noteForm, actor);
        redirectAttributes.addFlashAttribute("flashSuccess", "Activity note logged.");
        return "redirect:/admin/leads/" + id;
    }

    @PostMapping("/leads/{id}/spam")
    public String toggleSpam(
            @PathVariable("id") Long id,
            @RequestParam(name = "spamFlagged") boolean spamFlagged,
            Principal principal,
            RedirectAttributes redirectAttributes) {
        String actor = principal != null ? principal.getName() : "admin";
        salesPipelineService.toggleSpamFlag(id, spamFlagged, "Toggled in admin console", actor);
        redirectAttributes.addFlashAttribute("flashSuccess", spamFlagged ? "Lead marked as spam." : "Lead restored.");
        return "redirect:/admin/leads/" + id;
    }

    @GetMapping("/leads/export.csv")
    public ResponseEntity<byte[]> exportCsv(@ModelAttribute LeadFilterCriteria filter) {
        String csv = salesPipelineService.exportLeadsCsv(filter);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"ps07-solar-leads.csv\"")
                .contentType(new MediaType("text", "csv", StandardCharsets.UTF_8))
                .body(csv.getBytes(StandardCharsets.UTF_8));
    }

    @GetMapping("/pricing-rules")
    public String pricingRulesPage(Model model) {
        model.addAttribute("pageTitle", "Solar Pricing Rules");
        model.addAttribute("rules", pricingRuleService.listAllRules());
        model.addAttribute("newRule", pricingRuleService.getActiveRuleDto("DEFAULT"));
        return "priyanka/pricing-rules";
    }

    @PostMapping("/pricing-rules/{id}")
    public String updatePricingRule(
            @PathVariable("id") Long id,
            @Valid @ModelAttribute PricingRuleDto dto,
            BindingResult bindingResult,
            RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            redirectAttributes.addFlashAttribute("flashError", "Invalid pricing rule parameters.");
            return "redirect:/admin/pricing-rules";
        }
        pricingRuleService.updateRule(id, dto);
        redirectAttributes.addFlashAttribute("flashSuccess", "Pricing rule updated.");
        return "redirect:/admin/pricing-rules";
    }

    @PostMapping("/pricing-rules")
    public String createPricingRule(
            @Valid @ModelAttribute("newRule") PricingRuleDto dto,
            BindingResult bindingResult,
            RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            redirectAttributes.addFlashAttribute("flashError", "Invalid pricing rule fields.");
            return "redirect:/admin/pricing-rules";
        }
        dto.setId(null);
        pricingRuleService.createRule(dto);
        redirectAttributes.addFlashAttribute("flashSuccess", "New pricing rule created.");
        return "redirect:/admin/pricing-rules";
    }
}
