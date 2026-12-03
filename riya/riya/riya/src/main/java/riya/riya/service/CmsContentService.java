package riya.riya.service;

import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import riya.riya.dto.CaseStudyCreateRequest;
import riya.riya.dto.ContentBlockUpdateRequest;
import riya.riya.dto.FaqCreateRequest;
import riya.riya.entity.FaqItem;
import riya.riya.entity.SiteContentBlock;
import riya.riya.entity.SolarCaseStudy;
import riya.riya.repository.FaqItemRepository;
import riya.riya.repository.SiteContentBlockRepository;
import riya.riya.repository.SolarCaseStudyRepository;

/**
 * Manages editable website CMS blocks, installation case studies, and FAQ entries.
 */
@Service
public class CmsContentService {

    private final SiteContentBlockRepository blockRepository;
    private final SolarCaseStudyRepository caseStudyRepository;
    private final FaqItemRepository faqRepository;

    public CmsContentService(
            SiteContentBlockRepository blockRepository,
            SolarCaseStudyRepository caseStudyRepository,
            FaqItemRepository faqRepository) {
        this.blockRepository = blockRepository;
        this.caseStudyRepository = caseStudyRepository;
        this.faqRepository = faqRepository;
    }

    @Transactional
    public void ensureDefaultCmsSeeded() {
        if (blockRepository.count() == 0) {
            seedDefaultBlocks();
        }
        if (caseStudyRepository.count() == 0) {
            seedDefaultCaseStudies();
        }
        if (faqRepository.count() == 0) {
            seedDefaultFaqs();
        }
    }

    @Transactional(readOnly = true)
    public Map<String, SiteContentBlock> getBlocksByKey() {
        Map<String, SiteContentBlock> map = new LinkedHashMap<>();
        for (SiteContentBlock block : blockRepository.findAllByOrderByPageGroupAscDisplayOrderAsc()) {
            map.put(block.getSectionKey(), block);
        }
        return map;
    }

    @Transactional(readOnly = true)
    public List<SiteContentBlock> listAllBlocks() {
        return blockRepository.findAllByOrderByPageGroupAscDisplayOrderAsc();
    }

    @Transactional
    public SiteContentBlock updateBlock(Long id, ContentBlockUpdateRequest req) {
        SiteContentBlock block = blockRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("CMS content block not found: " + id));
        block.setTitle(req.getTitle().trim());
        block.setContentBody(req.getContentBody().trim());
        block.setCtaLabel(trimToNull(req.getCtaLabel()));
        block.setCtaUrl(trimToNull(req.getCtaUrl()));
        return blockRepository.save(block);
    }

    @Transactional(readOnly = true)
    public List<SolarCaseStudy> listPublishedCaseStudies() {
        return caseStudyRepository.findByPublishedTrueOrderByDisplayOrderAsc();
    }

    @Transactional(readOnly = true)
    public List<SolarCaseStudy> listAllCaseStudies() {
        return caseStudyRepository.findAllByOrderByDisplayOrderAsc();
    }

    @Transactional
    public SolarCaseStudy createCaseStudy(CaseStudyCreateRequest req) {
        SolarCaseStudy study = new SolarCaseStudy();
        study.setSlug(buildUniqueSlug(req.getTitle()));
        study.setTitle(req.getTitle().trim());
        study.setCity(req.getCity().trim());
        study.setPropertyCategory(req.getPropertyCategory().trim());
        study.setSystemCapacityKw(req.getSystemCapacityKw());
        study.setAnnualSavingsInr(req.getAnnualSavingsInr());
        study.setPaybackYears(req.getPaybackYears());
        study.setHighlightMetric(req.getHighlightMetric().trim());
        study.setSummary(req.getSummary().trim());
        study.setPublished(true);
        study.setDisplayOrder((int) caseStudyRepository.count() + 1);
        return caseStudyRepository.save(study);
    }

    @Transactional
    public SolarCaseStudy toggleCaseStudyPublished(Long id) {
        SolarCaseStudy study = caseStudyRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Case study not found: " + id));
        study.setPublished(!study.isPublished());
        return caseStudyRepository.save(study);
    }

    @Transactional(readOnly = true)
    public List<FaqItem> listPublishedFaqs() {
        return faqRepository.findByPublishedTrueOrderByDisplayOrderAsc();
    }

    @Transactional(readOnly = true)
    public List<FaqItem> listAllFaqs() {
        return faqRepository.findAllByOrderByDisplayOrderAsc();
    }

    @Transactional
    public FaqItem createFaq(FaqCreateRequest req) {
        FaqItem faq = new FaqItem();
        faq.setCategory(req.getCategory().trim());
        faq.setQuestion(req.getQuestion().trim());
        faq.setAnswer(req.getAnswer().trim());
        faq.setPublished(true);
        faq.setDisplayOrder((int) faqRepository.count() + 1);
        return faqRepository.save(faq);
    }

    @Transactional
    public FaqItem toggleFaqPublished(Long id) {
        FaqItem faq = faqRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("FAQ item not found: " + id));
        faq.setPublished(!faq.isPublished());
        return faqRepository.save(faq);
    }

    private void seedDefaultBlocks() {
        List<SiteContentBlock> blocks = List.of(
                createBlock("HERO_MAIN", "HOME", 1,
                        "Design Your Rooftop Solar System & Cut Power Bills up to 80%",
                        "Draw your rooftop directly on satellite imagery, inspect live kW capacity and payback using regional tariff rules, and request a certified engineering site survey in under 2 minutes.",
                        "Launch Rooftop Estimator", "/estimator"),
                createBlock("HOME_WORKFLOW", "HOME", 2,
                        "From Satellite Blueprint to Grid-Synchronized Clean Power",
                        "PS07 Solar connects instant rooftop geometry modeling with spam-verified enquiry intake and real-time sales pipeline tracking.",
                        "Book Free Site Survey", "/enquiry"),
                createBlock("ABOUT_MISSION", "ABOUT", 1,
                        "Engineering-First Solar Adoption Across India",
                        "PS07 Solar brings together precision geospatial estimation, transparent financial modeling, MNRE PM Surya Ghar subsidy guidance, and end-to-end DISCOM net-metering execution for homes, offices, and industrial roofs.",
                        "Explore Completed Projects", "/projects"),
                createBlock("ABOUT_QUALITY", "ABOUT", 2,
                        "Tier-1 Hardware & 25-Year Performance Assurance",
                        "Every system uses IEC-certified monocrystalline PERC / TOPCon modules, string or micro-inverter monitoring, wind-rated anodized mounting structures, and scheduled preventive cleaning.",
                        "Calculate Your Roof Yield", "/estimator"),
                createBlock("CONTACT_INFO", "GLOBAL", 1,
                        "PS07 Solar Engineering Desk",
                        "Indiranagar 100 Feet Road, Bengaluru 560038 · +91 80 4123 7700 · hello@ps07solar.in",
                        "Track Existing Enquiry", "/track")
        );
        blockRepository.saveAll(blocks);
    }

    private void seedDefaultCaseStudies() {
        List<SolarCaseStudy> studies = List.of(
                createStudy("indiranagar-villa-8kw", "8.25 kW Villa Hybrid Rooftop Array", "Bengaluru",
                        "Residential", 8.25, new BigDecimal("98500.00"), 3.9,
                        "92% Daytime & EV Load Offset",
                        "15 x 550W mono-PERC panels installed on a flat RCC terrace with elevated pergola structure and bi-directional BESCOM net meter.",
                        1),
                createStudy("baner-tech-park-45kw", "45.6 kW Corporate Office Solar Canopy", "Pune",
                        "Commercial", 45.60, new BigDecimal("612000.00"), 3.1,
                        "₹51,000+ Monthly Tariff Savings",
                        "High-yield commercial array engineered for daytime HVAC peak shaving with real-time string telemetry and accelerated depreciation.",
                        2),
                createStudy("peenya-warehouse-120kw", "120.5 kW Industrial Metal-Shed Plant", "Bengaluru",
                        "Industrial", 120.50, new BigDecimal("1580000.00"), 2.8,
                        "148 Tonnes CO₂ Offset Annually",
                        "Non-penetrating standing-seam clamp installation across 950 m² sheet roof with zero structural drilling or downtime.",
                        3),
                createStudy("jubilee-school-28kw", "28.0 kW Campus & Hostel Clean Microgrid", "Hyderabad",
                        "Institutional", 28.00, new BigDecimal("355000.00"), 3.5,
                        "Zero Daytime Diesel Generator Usage",
                        "Institutional rooftop solar system powering classrooms and lab blocks with automated power-factor synchronization.",
                        4)
        );
        caseStudyRepository.saveAll(studies);
    }

    private void seedDefaultFaqs() {
        List<FaqItem> faqs = List.of(
                createFaq("Estimation",
                        "How accurate is the satellite rooftop area estimator?",
                        "Our estimator uses WGS-84 geodesic polygon geometry directly from your traced roof corners and combines it with configurable usable-area ratios, roof structure multipliers, shading factors, and regional irradiance.",
                        1),
                createFaq("Subsidy & Net Metering",
                        "Does PS07 Solar handle PM Surya Ghar subsidy and DISCOM net metering?",
                        "Yes. Our engineering and regulatory desk manages the complete national portal registration, DISCOM technical feasibility, bi-directional meter testing, and subsidy disbursement tracking.",
                        2),
                createFaq("Installation",
                        "How long does a residential rooftop installation take after site survey?",
                        "Once the structural design is approved, physical mounting, DC/AC cabling, earthing, and inverter commissioning are typically completed within 3 to 5 working days.",
                        3),
                createFaq("Warranty & Financing",
                        "What warranties and financing options are included?",
                        "Modules carry a 25-year linear performance warranty, inverters include 5–10 year OEM coverage, and we offer 5-year workmanship support alongside zero-collateral green solar EMI partners.",
                        4),
                createFaq("Tracking",
                        "How do I check the status of my solar site survey?",
                        "Every enquiry generates a unique Lead Code (such as LD-DEMO1001). Enter that code on our Track Status page anytime to see your pipeline stage, assigned advisor, and next follow-up date.",
                        5)
        );
        faqRepository.saveAll(faqs);
    }

    private static SiteContentBlock createBlock(
            String key, String group, int order, String title, String body, String ctaLabel, String ctaUrl) {
        SiteContentBlock block = new SiteContentBlock();
        block.setSectionKey(key);
        block.setPageGroup(group);
        block.setDisplayOrder(order);
        block.setTitle(title);
        block.setContentBody(body);
        block.setCtaLabel(ctaLabel);
        block.setCtaUrl(ctaUrl);
        return block;
    }

    private static SolarCaseStudy createStudy(
            String slug, String title, String city, String category,
            double kw, BigDecimal savings, double payback, String metric, String summary, int order) {
        SolarCaseStudy study = new SolarCaseStudy();
        study.setSlug(slug);
        study.setTitle(title);
        study.setCity(city);
        study.setPropertyCategory(category);
        study.setSystemCapacityKw(kw);
        study.setAnnualSavingsInr(savings);
        study.setPaybackYears(payback);
        study.setHighlightMetric(metric);
        study.setSummary(summary);
        study.setPublished(true);
        study.setDisplayOrder(order);
        return study;
    }

    private static FaqItem createFaq(String category, String question, String answer, int order) {
        FaqItem item = new FaqItem();
        item.setCategory(category);
        item.setQuestion(question);
        item.setAnswer(answer);
        item.setDisplayOrder(order);
        item.setPublished(true);
        return item;
    }

    private static String buildUniqueSlug(String title) {
        String base = title.toLowerCase(Locale.ROOT)
                .replaceAll("[^a-z0-9]+", "-")
                .replaceAll("^-+|-+$", "");
        if (base.isEmpty()) {
            base = "solar-project";
        }
        String suffix = UUID.randomUUID().toString().substring(0, 6);
        String trimmed = base.length() > 80 ? base.substring(0, 80) : base;
        return trimmed + "-" + suffix;
    }

    private static String trimToNull(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }
}
