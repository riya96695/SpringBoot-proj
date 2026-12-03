package riya.riya.config;

import dev.dev.entity.LeadStage;
import dev.dev.entity.PropertyType;
import dev.dev.entity.SolarLead;
import dev.dev.repository.SolarLeadRepository;
import dwig.dwig.dto.EstimateRequest;
import dwig.dwig.dto.EstimateResponse;
import dwig.dwig.dto.GeoPointDto;
import dwig.dwig.entity.RoofEstimate;
import dwig.dwig.repository.RoofEstimateRepository;
import dwig.dwig.service.SolarEstimationService;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import priyanka.priyanka.entity.LeadActivity;
import priyanka.priyanka.entity.LeadActivity.ActivityType;
import priyanka.priyanka.repository.LeadActivityRepository;
import riya.riya.service.CmsContentService;

/**
 * Seeds idempotent CMS blocks, showcase projects, sample estimates, and demo sales leads on startup.
 */
@Component
public class DataSeeder implements ApplicationRunner {

    private final CmsContentService cmsContentService;
    private final SolarEstimationService solarEstimationService;
    private final RoofEstimateRepository roofEstimateRepository;
    private final SolarLeadRepository solarLeadRepository;
    private final LeadActivityRepository leadActivityRepository;

    public DataSeeder(
            CmsContentService cmsContentService,
            SolarEstimationService solarEstimationService,
            RoofEstimateRepository roofEstimateRepository,
            SolarLeadRepository solarLeadRepository,
            LeadActivityRepository leadActivityRepository) {
        this.cmsContentService = cmsContentService;
        this.solarEstimationService = solarEstimationService;
        this.roofEstimateRepository = roofEstimateRepository;
        this.solarLeadRepository = solarLeadRepository;
        this.leadActivityRepository = leadActivityRepository;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        cmsContentService.ensureDefaultCmsSeeded();
        seedEstimatesAndLeadsIfEmpty();
    }

    private void seedEstimatesAndLeadsIfEmpty() {
        RoofEstimate residentialEst = null;
        RoofEstimate commercialEst = null;

        if (roofEstimateRepository.count() == 0) {
            EstimateRequest resReq = new EstimateRequest();
            resReq.setPolygonPoints(List.of(
                    new GeoPointDto(12.971500, 77.594460),
                    new GeoPointDto(12.971500, 77.594644),
                    new GeoPointDto(12.971608, 77.594644),
                    new GeoPointDto(12.971608, 77.594460)
            ));
            resReq.setRoofType("FLAT");
            resReq.setShadingFactor(0.95);
            resReq.setRegion("DEFAULT");
            EstimateResponse resResp = solarEstimationService.calculateAndSave(resReq);
            residentialEst = roofEstimateRepository.findByEstimateCode(resResp.getEstimateCode()).orElseThrow();
            residentialEst.setEstimateCode("EST-DEMO1001");
            residentialEst = roofEstimateRepository.save(residentialEst);

            EstimateRequest comReq = new EstimateRequest();
            comReq.setManualAreaSqM(420.0);
            comReq.setRoofType("METAL");
            comReq.setShadingFactor(1.0);
            comReq.setRegion("COMMERCIAL");
            EstimateResponse comResp = solarEstimationService.calculateAndSave(comReq);
            commercialEst = roofEstimateRepository.findByEstimateCode(comResp.getEstimateCode()).orElseThrow();
            commercialEst.setEstimateCode("EST-DEMO1002");
            commercialEst = roofEstimateRepository.save(commercialEst);
        }

        if (solarLeadRepository.count() == 0) {
            SolarLead lead1 = buildLead(
                    "LD-DEMO1001", "Aarav Sharma", "aarav.sharma@example.com", "+91 98450 11223",
                    "Bengaluru", "560038", "12th Main, Indiranagar",
                    PropertyType.RESIDENTIAL, new BigDecimal("7800.00"),
                    residentialEst, LeadStage.SITE_SURVEY_SCHEDULED, "Priyanka Rao",
                    LocalDate.now().plusDays(2),
                    "Interested in 3-phase net metering and pergola elevation.");

            SolarLead lead2 = buildLead(
                    "LD-DEMO1002", "Kavya Deshmukh", "kavya@apexlogistics.in", "+91 98220 44556",
                    "Pune", "411045", "Baner IT Corridor Plot 14",
                    PropertyType.COMMERCIAL, new BigDecimal("64000.00"),
                    commercialEst, LeadStage.PROPOSAL_SENT, "Priyanka Rao",
                    LocalDate.now().plusDays(4),
                    "Commercial OPEX vs CAPEX comparison shared.");

            SolarLead lead3 = buildLead(
                    "LD-DEMO1003", "Rohan Kulkarni", "rohan.k@example.com", "+91 97654 88110",
                    "Hyderabad", "500033", "Jubilee Hills Road No. 36",
                    PropertyType.RESIDENTIAL, new BigDecimal("5200.00"),
                    null, LeadStage.NEW, null, null,
                    "Looking for rooftop check before renovation.");
            lead3.setRoofAreaSqM(95.0);

            SolarLead lead4 = buildLead(
                    "LD-DEMO1004", "Meera Nair", "meera.nair@greenvalley.edu", "+91 98801 77665",
                    "Chennai", "600020", "Adyar Campus Block B",
                    PropertyType.INSTITUTIONAL, new BigDecimal("42000.00"),
                    commercialEst, LeadStage.WON, "Admin",
                    null,
                    "Installation commissioned and DISCOM meter active.");

            List<SolarLead> savedLeads = solarLeadRepository.saveAll(List.of(lead1, lead2, lead3, lead4));

            if (leadActivityRepository.count() == 0) {
                LeadActivity a1 = new LeadActivity();
                a1.setLead(savedLeads.get(0));
                a1.setActorUsername("priyanka");
                a1.setActivityType(ActivityType.STAGE_CHANGE);
                a1.setPreviousStage(LeadStage.CONTACTED);
                a1.setNewStage(LeadStage.SITE_SURVEY_SCHEDULED);
                a1.setNoteContent("Confirmed terrace inspection slot with homeowner.");

                LeadActivity a2 = new LeadActivity();
                a2.setLead(savedLeads.get(1));
                a2.setActorUsername("priyanka");
                a2.setActivityType(ActivityType.CALL_LOGGED);
                a2.setPreviousStage(LeadStage.PROPOSAL_SENT);
                a2.setNewStage(LeadStage.PROPOSAL_SENT);
                a2.setNoteContent("Reviewed 3.1-year payback proposal with finance lead.");

                leadActivityRepository.saveAll(List.of(a1, a2));
            }
        }
    }

    private static SolarLead buildLead(
            String leadCode, String name, String email, String phone,
            String city, String pincode, String address, PropertyType propertyType,
            BigDecimal bill, RoofEstimate estimate, LeadStage stage,
            String rep, LocalDate followUp, String notes) {
        SolarLead lead = new SolarLead();
        lead.setLeadCode(leadCode);
        lead.setCustomerName(name);
        lead.setEmail(email);
        lead.setPhone(phone);
        lead.setCity(city);
        lead.setPincode(pincode);
        lead.setAddress(address);
        lead.setPropertyType(propertyType);
        lead.setMonthlyElectricityBill(bill);
        lead.setCustomerNotes(notes);
        lead.setStage(stage);
        lead.setAssignedSalesRep(rep);
        lead.setNextFollowUpDate(followUp);
        if (estimate != null) {
            lead.setRoofEstimate(estimate);
            lead.setEstimateCode(estimate.getEstimateCode());
            lead.setRoofAreaSqM(estimate.getRoofAreaSqM());
            lead.setEstimatedCapacityKw(estimate.getSystemCapacityKw());
            lead.setEstimatedInstallationCost(estimate.getEstimatedInstallationCost());
            lead.setEstimatedAnnualSavings(estimate.getEstimatedAnnualSavings());
        }
        return lead;
    }
}
