package riya.riya;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrlPattern;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

@SpringBootTest
@AutoConfigureMockMvc
class SolarLeadEngineIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    private static String basicAuth(String user, String password) {
        String token = Base64.getEncoder()
                .encodeToString((user + ":" + password).getBytes(StandardCharsets.UTF_8));
        return "Basic " + token;
    }

    @Test
    void publicWebsiteAndSeoEndpointsRenderSuccessfully() throws Exception {
        mockMvc.perform(get("/"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("PS07")))
                .andExpect(content().string(containsString("Launch Rooftop Estimator")));

        mockMvc.perform(get("/about"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Engineering-First Solar Adoption")));

        mockMvc.perform(get("/projects"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Commissioned Rooftop Solar Installations")));

        mockMvc.perform(get("/faq"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Frequently Asked Questions")));

        mockMvc.perform(get("/login"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Sign In")));

        mockMvc.perform(get("/sitemap.xml"))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_XML))
                .andExpect(content().string(containsString("<loc>")))
                .andExpect(content().string(containsString("/estimator</loc>")));

        mockMvc.perform(get("/robots.txt"))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.TEXT_PLAIN))
                .andExpect(content().string(containsString("Disallow: /admin/")))
                .andExpect(content().string(containsString("Sitemap:")));

        mockMvc.perform(get("/api/cms/summary"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.caseStudies").isArray())
                .andExpect(jsonPath("$.faqs").isArray());
    }

    @Test
    void endToEndEstimatorLeadCaptureTrackingAndPipelineFlow() throws Exception {
        // 1. Dwig estimator page (blank and preloaded demo) & estimate API
        mockMvc.perform(get("/estimator"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Draw Your Roof")));

        mockMvc.perform(get("/estimator").param("code", "EST-DEMO1001"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("EST-DEMO1001")));

        String estimateBody = """
                {
                  "polygonPoints": [
                    {"lat": 12.971600, "lng": 77.594600},
                    {"lat": 12.971600, "lng": 77.594784},
                    {"lat": 12.971735, "lng": 77.594784},
                    {"lat": 12.971735, "lng": 77.594600}
                  ],
                  "roofType": "FLAT",
                  "shadingFactor": 0.95,
                  "region": "DEFAULT"
                }
                """;

        MvcResult estResult = mockMvc.perform(post("/api/estimates")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(estimateBody))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.estimateCode").exists())
                .andExpect(jsonPath("$.systemCapacityKw").isNumber())
                .andReturn();

        JsonNode estJson = objectMapper.readTree(estResult.getResponse().getContentAsString());
        String estimateCode = estJson.get("estimateCode").asText();

        // 2. Dev enquiry page pre-populated with estimateCode
        mockMvc.perform(get("/enquiry").param("estimateCode", estimateCode))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString(estimateCode)));

        // 3. Spam honeypot rejected by Dev SpamProtectionService
        long loadedAt = System.currentTimeMillis() - 4_000L;
        String spamPayload = """
                {
                  "customerName": "Bot User",
                  "email": "bot@example.com",
                  "phone": "9999900000",
                  "city": "Bengaluru",
                  "propertyType": "RESIDENTIAL",
                  "websiteUrl": "https://spam-link.example",
                  "formLoadedAtMs": %d
                }
                """.formatted(loadedAt);

        mockMvc.perform(post("/api/leads")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(spamPayload))
                .andExpect(status().isBadRequest());

        // 4. Legitimate estimate-linked lead submission
        String leadPayload = """
                {
                  "customerName": "Ananya Verma",
                  "email": "ananya.verma@example.com",
                  "phone": "+91 98111 22334",
                  "city": "Bengaluru",
                  "propertyType": "RESIDENTIAL",
                  "monthlyElectricityBill": 8200,
                  "estimateCode": "%s",
                  "customerNotes": "Prefer morning survey call.",
                  "formLoadedAtMs": %d
                }
                """.formatted(estimateCode, loadedAt);

        MvcResult leadResult = mockMvc.perform(post("/api/leads")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(leadPayload))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.leadCode").exists())
                .andExpect(jsonPath("$.estimateCode").value(estimateCode))
                .andReturn();

        JsonNode leadJson = objectMapper.readTree(leadResult.getResponse().getContentAsString());
        long leadId = leadJson.get("id").asLong();
        String leadCode = leadJson.get("leadCode").asText();

        // 5. Public tracking page & REST endpoint
        mockMvc.perform(get("/track").param("leadCode", leadCode))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Ananya Verma")));

        mockMvc.perform(get("/api/leads/track/" + leadCode))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.stage").value("NEW"));

        // 6. Security enforcement on admin endpoints
        mockMvc.perform(get("/admin/leads"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrlPattern("**/login"));

        mockMvc.perform(get("/api/admin/stats"))
                .andExpect(status().isUnauthorized());

        // 7. Priyanka admin console pages & REST stage progression with Basic auth
        String adminAuth = basicAuth("admin", "solaradmin123");

        mockMvc.perform(get("/admin/leads").header(HttpHeaders.AUTHORIZATION, adminAuth))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString(leadCode)));

        mockMvc.perform(get("/admin/leads/" + leadId).header(HttpHeaders.AUTHORIZATION, adminAuth))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Ananya Verma")))
                .andExpect(content().string(containsString(estimateCode)));

        mockMvc.perform(get("/admin/pricing-rules").header(HttpHeaders.AUTHORIZATION, adminAuth))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Standard Residential Rooftop 2026")));

        mockMvc.perform(get("/admin/cms").header(HttpHeaders.AUTHORIZATION, adminAuth))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Editable Website Content Blocks")));

        mockMvc.perform(get("/admin/leads/export.csv").header(HttpHeaders.AUTHORIZATION, adminAuth))
                .andExpect(status().isOk())
                .andExpect(header().string(HttpHeaders.CONTENT_DISPOSITION, containsString("ps07-solar-leads.csv")))
                .andExpect(content().string(containsString(leadCode)));

        String stagePatch = """
                {
                  "newStage": "SITE_SURVEY_SCHEDULED",
                  "assignedSalesRep": "Priyanka Rao",
                  "note": "Survey confirmed via integration test."
                }
                """;

        mockMvc.perform(patch("/api/admin/leads/" + leadId + "/stage")
                        .header(HttpHeaders.AUTHORIZATION, adminAuth)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(stagePatch))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.stage").value("SITE_SURVEY_SCHEDULED"))
                .andExpect(jsonPath("$.assignedSalesRep").value("Priyanka Rao"));
    }
}
