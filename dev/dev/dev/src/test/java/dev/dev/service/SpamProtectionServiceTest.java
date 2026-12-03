package dev.dev.service;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

import dev.dev.dto.LeadSubmissionRequest;
import dev.dev.entity.PropertyType;
import dev.dev.repository.SolarLeadRepository;
import java.time.LocalDateTime;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class SpamProtectionServiceTest {

    @Mock
    private SolarLeadRepository solarLeadRepository;

    private SpamProtectionService spamProtectionService;

    @BeforeEach
    void setUp() {
        spamProtectionService = new SpamProtectionService(solarLeadRepository);
    }

    private LeadSubmissionRequest validRequest() {
        LeadSubmissionRequest req = new LeadSubmissionRequest();
        req.setCustomerName("Aarav Mehta");
        req.setEmail("aarav@example.com");
        req.setPhone("+91 9876543210");
        req.setCity("Bengaluru");
        req.setPropertyType(PropertyType.RESIDENTIAL);
        req.setCustomerNotes("Interested in 5 kW rooftop solar.");
        req.setFormLoadedAtMs(System.currentTimeMillis() - 5_000L);
        return req;
    }

    @Test
    void allowsLegitimateHumanSubmission() {
        when(solarLeadRepository.existsByEmailIgnoreCaseAndCreatedAtAfter(eq("aarav@example.com"), any(LocalDateTime.class)))
                .thenReturn(false);
        when(solarLeadRepository.existsByPhoneAndCreatedAtAfter(eq("+91 9876543210"), any(LocalDateTime.class)))
                .thenReturn(false);

        assertDoesNotThrow(() -> spamProtectionService.validateSubmission(validRequest(), "127.0.0.1"));
        assertEquals(0L, spamProtectionService.getBlockedSpamCount());
    }

    @Test
    void blocksHoneypotFilledSubmission() {
        LeadSubmissionRequest req = validRequest();
        req.setWebsiteUrl("https://spam-bot.example");

        assertThrows(SpamSubmissionException.class,
                () -> spamProtectionService.validateSubmission(req, "127.0.0.1"));
        assertEquals(1L, spamProtectionService.getBlockedSpamCount());
    }

    @Test
    void blocksInstantBotSubmissionAndUrlsInNotes() {
        LeadSubmissionRequest instant = validRequest();
        instant.setFormLoadedAtMs(System.currentTimeMillis() - 100L);
        assertThrows(SpamSubmissionException.class,
                () -> spamProtectionService.validateSubmission(instant, "127.0.0.2"));

        LeadSubmissionRequest linkSpam = validRequest();
        linkSpam.setCustomerNotes("Check out https://cheap-deals.example right now");
        assertThrows(SpamSubmissionException.class,
                () -> spamProtectionService.validateSubmission(linkSpam, "127.0.0.3"));
    }

    @Test
    void blocksDuplicateEmailWithinCooldownWindow() {
        when(solarLeadRepository.existsByEmailIgnoreCaseAndCreatedAtAfter(eq("aarav@example.com"), any(LocalDateTime.class)))
                .thenReturn(true);

        SpamSubmissionException ex = assertThrows(SpamSubmissionException.class,
                () -> spamProtectionService.validateSubmission(validRequest(), "127.0.0.4"));
        assertEquals(true, ex.isRateLimited());
    }
}
