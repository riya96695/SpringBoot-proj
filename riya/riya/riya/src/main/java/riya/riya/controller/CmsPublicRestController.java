package riya.riya.controller;

import java.util.LinkedHashMap;
import java.util.Map;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import riya.riya.service.CmsContentService;

/**
 * Public read-only JSON endpoint exposing CMS blocks, published projects, and FAQs.
 */
@RestController
@RequestMapping("/api/cms")
public class CmsPublicRestController {

    private final CmsContentService cmsContentService;

    public CmsPublicRestController(CmsContentService cmsContentService) {
        this.cmsContentService = cmsContentService;
    }

    @GetMapping("/summary")
    public Map<String, Object> summary() {
        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("blocks", cmsContentService.getBlocksByKey());
        payload.put("caseStudies", cmsContentService.listPublishedCaseStudies());
        payload.put("faqs", cmsContentService.listPublishedFaqs());
        return payload;
    }
}
