package dev.dev.service;

import dev.dev.dto.LeadSubmissionRequest;
import dev.dev.repository.SolarLeadRepository;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;
import java.util.regex.Pattern;
import org.springframework.stereotype.Service;

/**
 * Validates customer enquiry submissions against honeypot, timing, keyword, and duplicate-cooldown spam checks.
 */
@Service
public class SpamProtectionService {

    private static final long MIN_HUMAN_SUBMIT_MS = 1_200L;
    private static final long DUPLICATE_COOLDOWN_MINUTES = 3L;
    private static final int MAX_IP_SUBMISSIONS_PER_WINDOW = 8;
    private static final long IP_WINDOW_MS = 10 * 60 * 1000L;
    private static final Pattern URL_PATTERN = Pattern.compile("(https?://|www\\.)", Pattern.CASE_INSENSITIVE);
    private static final List<String> SPAM_KEYWORDS = List.of(
            "casino", "crypto giveaway", "buy followers", "viagra", "loan approval", "seo backlink"
    );

    private final SolarLeadRepository solarLeadRepository;
    private final AtomicLong blockedCount = new AtomicLong(0);
    private final ConcurrentHashMap<String, IpWindow> ipTracker = new ConcurrentHashMap<>();

    public SpamProtectionService(SolarLeadRepository solarLeadRepository) {
        this.solarLeadRepository = solarLeadRepository;
    }

    public void validateSubmission(LeadSubmissionRequest request, String clientIp) {
        if (request.getWebsiteUrl() != null && !request.getWebsiteUrl().isBlank()) {
            blockedCount.incrementAndGet();
            throw new SpamSubmissionException("Automated spam submission blocked.", false);
        }

        if (request.getFormLoadedAtMs() != null) {
            long elapsedMs = System.currentTimeMillis() - request.getFormLoadedAtMs();
            if (elapsedMs < MIN_HUMAN_SUBMIT_MS && elapsedMs >= -5_000L) {
                blockedCount.incrementAndGet();
                throw new SpamSubmissionException(
                        "Enquiry was submitted too rapidly. Please review your details and submit again.", false);
            }
        }

        String combinedText = ((request.getCustomerName() != null ? request.getCustomerName() : "") + " "
                + (request.getCustomerNotes() != null ? request.getCustomerNotes() : "")).toLowerCase(Locale.ROOT);
        if (URL_PATTERN.matcher(combinedText).find()) {
            blockedCount.incrementAndGet();
            throw new SpamSubmissionException("Links or URLs are not permitted in enquiry fields.", false);
        }
        for (String keyword : SPAM_KEYWORDS) {
            if (combinedText.contains(keyword)) {
                blockedCount.incrementAndGet();
                throw new SpamSubmissionException("Enquiry content flagged by spam filter.", false);
            }
        }

        if (clientIp != null && !clientIp.isBlank() && isIpRateExceeded(clientIp)) {
            blockedCount.incrementAndGet();
            throw new SpamSubmissionException(
                    "Too many enquiries from your network. Please wait a few minutes and try again.", true);
        }

        LocalDateTime cooldownCutoff = LocalDateTime.now().minusMinutes(DUPLICATE_COOLDOWN_MINUTES);
        String normalizedEmail = request.getEmail() != null ? request.getEmail().trim() : "";
        String normalizedPhone = request.getPhone() != null ? request.getPhone().trim() : "";

        if (!normalizedEmail.isEmpty()
                && solarLeadRepository.existsByEmailIgnoreCaseAndCreatedAtAfter(normalizedEmail, cooldownCutoff)) {
            blockedCount.incrementAndGet();
            throw new SpamSubmissionException(
                    "An enquiry with this email was already submitted recently. Please wait a few minutes.", true);
        }

        if (!normalizedPhone.isEmpty()
                && solarLeadRepository.existsByPhoneAndCreatedAtAfter(normalizedPhone, cooldownCutoff)) {
            blockedCount.incrementAndGet();
            throw new SpamSubmissionException(
                    "An enquiry with this phone number was already submitted recently. Please wait a few minutes.", true);
        }
    }

    public long getBlockedSpamCount() {
        return blockedCount.get();
    }

    private boolean isIpRateExceeded(String ip) {
        long now = System.currentTimeMillis();
        IpWindow updated = ipTracker.compute(ip, (key, existing) -> {
            if (existing == null || now - existing.windowStartMs > IP_WINDOW_MS) {
                return new IpWindow(now, 1);
            }
            return new IpWindow(existing.windowStartMs, existing.count + 1);
        });
        return updated.count > MAX_IP_SUBMISSIONS_PER_WINDOW;
    }

    private record IpWindow(long windowStartMs, int count) {
    }
}
