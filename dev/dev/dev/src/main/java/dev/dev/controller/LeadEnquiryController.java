package dev.dev.controller;

import dev.dev.dto.LeadResponse;
import dev.dev.dto.LeadSubmissionRequest;
import dev.dev.entity.PropertyType;
import dev.dev.service.LeadCaptureService;
import dev.dev.service.SpamSubmissionException;
import dwig.dwig.dto.EstimateResponse;
import dwig.dwig.service.SolarEstimationService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import java.util.NoSuchElementException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * Serves customer solar enquiry forms, estimate attachment, confirmation, and lead status tracking.
 */
@Controller
public class LeadEnquiryController {

    private final LeadCaptureService leadCaptureService;
    private final SolarEstimationService solarEstimationService;

    public LeadEnquiryController(
            LeadCaptureService leadCaptureService,
            SolarEstimationService solarEstimationService) {
        this.leadCaptureService = leadCaptureService;
        this.solarEstimationService = solarEstimationService;
    }

    @GetMapping({"/enquiry", "/quote"})
    public String showEnquiryForm(
            @RequestParam(name = "estimateCode", required = false) String estimateCode,
            Model model) {
        LeadSubmissionRequest form = new LeadSubmissionRequest();
        form.setFormLoadedAtMs(System.currentTimeMillis());

        if (estimateCode != null && !estimateCode.isBlank()) {
            form.setEstimateCode(estimateCode.trim().toUpperCase());
        }

        populateFormModel(model, form);
        return "dev/enquiry";
    }

    @PostMapping("/enquiry")
    public String submitEnquiryForm(
            @Valid @ModelAttribute("leadForm") LeadSubmissionRequest form,
            BindingResult bindingResult,
            HttpServletRequest httpRequest,
            Model model) {
        if (bindingResult.hasErrors()) {
            populateFormModel(model, form);
            return "dev/enquiry";
        }

        try {
            LeadResponse created = leadCaptureService.submitLead(
                    form, LeadRestController.resolveClientIp(httpRequest));
            return "redirect:/enquiry/success/" + created.getLeadCode();
        } catch (SpamSubmissionException | IllegalArgumentException ex) {
            model.addAttribute("formError", ex.getMessage());
            populateFormModel(model, form);
            return "dev/enquiry";
        }
    }

    @GetMapping("/enquiry/success/{leadCode}")
    public String showSuccess(@PathVariable("leadCode") String leadCode, Model model) {
        try {
            LeadResponse lead = leadCaptureService.getByLeadCode(leadCode);
            model.addAttribute("lead", lead);
            model.addAttribute("pageTitle", "Enquiry Confirmed");
            return "dev/enquiry-success";
        } catch (NoSuchElementException ex) {
            return "redirect:/enquiry";
        }
    }

    @GetMapping({"/track", "/enquiry/track"})
    public String trackLeadPage(
            @RequestParam(name = "leadCode", required = false) String leadCode,
            Model model) {
        model.addAttribute("pageTitle", "Track Solar Enquiry");
        model.addAttribute("searchedCode", leadCode);
        if (leadCode != null && !leadCode.isBlank()) {
            try {
                LeadResponse lead = leadCaptureService.getByLeadCode(leadCode);
                model.addAttribute("trackedLead", lead);
            } catch (NoSuchElementException ex) {
                model.addAttribute("trackError", "No enquiry found for Lead Code: " + leadCode.trim());
            }
        }
        return "dev/track";
    }

    private void populateFormModel(Model model, LeadSubmissionRequest form) {
        model.addAttribute("pageTitle", "Book Free Site Survey");
        model.addAttribute("leadForm", form);
        model.addAttribute("propertyTypes", PropertyType.values());

        if (form.getEstimateCode() != null && !form.getEstimateCode().isBlank()) {
            solarEstimationService.findOptionalByCode(form.getEstimateCode())
                    .ifPresent(est -> {
                        EstimateResponse summary = solarEstimationService.toResponse(est);
                        model.addAttribute("attachedEstimate", summary);
                        if (form.getRoofAreaSqM() == null) {
                            form.setRoofAreaSqM(summary.getRoofAreaSqM());
                        }
                    });
        }
    }
}
