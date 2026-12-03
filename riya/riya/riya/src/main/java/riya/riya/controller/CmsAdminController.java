package riya.riya.controller;

import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import riya.riya.dto.CaseStudyCreateRequest;
import riya.riya.dto.ContentBlockUpdateRequest;
import riya.riya.dto.FaqCreateRequest;
import riya.riya.service.CmsContentService;

/**
 * Admin CMS management routes for updating website copy, project showcases, and FAQs.
 */
@Controller
@RequestMapping("/admin/cms")
public class CmsAdminController {

    private final CmsContentService cmsContentService;

    public CmsAdminController(CmsContentService cmsContentService) {
        this.cmsContentService = cmsContentService;
    }

    @GetMapping
    public String cmsConsole(Model model) {
        model.addAttribute("pageTitle", "Website CMS Manager");
        model.addAttribute("blocks", cmsContentService.listAllBlocks());
        model.addAttribute("caseStudies", cmsContentService.listAllCaseStudies());
        model.addAttribute("faqs", cmsContentService.listAllFaqs());
        if (!model.containsAttribute("newCaseStudy")) {
            model.addAttribute("newCaseStudy", new CaseStudyCreateRequest());
        }
        if (!model.containsAttribute("newFaq")) {
            model.addAttribute("newFaq", new FaqCreateRequest());
        }
        return "riya/cms-admin";
    }

    @PostMapping("/blocks/{id}")
    public String updateBlock(
            @PathVariable("id") Long id,
            @Valid @ModelAttribute ContentBlockUpdateRequest request,
            BindingResult bindingResult,
            RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            redirectAttributes.addFlashAttribute("flashError", "CMS block title and content cannot be blank.");
            return "redirect:/admin/cms";
        }
        cmsContentService.updateBlock(id, request);
        redirectAttributes.addFlashAttribute("flashSuccess", "Website content block updated.");
        return "redirect:/admin/cms";
    }

    @PostMapping("/projects")
    public String createCaseStudy(
            @Valid @ModelAttribute("newCaseStudy") CaseStudyCreateRequest request,
            BindingResult bindingResult,
            RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            redirectAttributes.addFlashAttribute("flashError", "Please complete all required case study fields.");
            return "redirect:/admin/cms";
        }
        cmsContentService.createCaseStudy(request);
        redirectAttributes.addFlashAttribute("flashSuccess", "New solar case study published.");
        return "redirect:/admin/cms";
    }

    @PostMapping("/projects/{id}/toggle")
    public String toggleCaseStudy(
            @PathVariable("id") Long id,
            RedirectAttributes redirectAttributes) {
        var updated = cmsContentService.toggleCaseStudyPublished(id);
        redirectAttributes.addFlashAttribute(
                "flashSuccess",
                updated.isPublished() ? "Case study published." : "Case study unpublished.");
        return "redirect:/admin/cms";
    }

    @PostMapping("/faqs")
    public String createFaq(
            @Valid @ModelAttribute("newFaq") FaqCreateRequest request,
            BindingResult bindingResult,
            RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            redirectAttributes.addFlashAttribute("flashError", "FAQ question and answer are required.");
            return "redirect:/admin/cms";
        }
        cmsContentService.createFaq(request);
        redirectAttributes.addFlashAttribute("flashSuccess", "FAQ item added.");
        return "redirect:/admin/cms";
    }

    @PostMapping("/faqs/{id}/toggle")
    public String toggleFaq(
            @PathVariable("id") Long id,
            RedirectAttributes redirectAttributes) {
        var updated = cmsContentService.toggleFaqPublished(id);
        redirectAttributes.addFlashAttribute(
                "flashSuccess",
                updated.isPublished() ? "FAQ published." : "FAQ hidden.");
        return "redirect:/admin/cms";
    }
}
