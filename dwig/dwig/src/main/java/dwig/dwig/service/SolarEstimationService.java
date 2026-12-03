package dwig.dwig.service;

import dwig.dwig.dto.EstimateRequest;
import dwig.dwig.dto.EstimateResponse;
import dwig.dwig.entity.PricingRule;
import dwig.dwig.entity.RoofEstimate;
import dwig.dwig.repository.RoofEstimateRepository;
import dwig.dwig.service.RoofGeometryService.GeometrySummary;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.Locale;
import java.util.NoSuchElementException;
import java.util.Optional;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Calculates rooftop solar capacity, panel layout, energy yield, cost, and savings.
 */
@Service
public class SolarEstimationService {

    private final RoofGeometryService roofGeometryService;
    private final PricingRuleService pricingRuleService;
    private final RoofEstimateRepository roofEstimateRepository;

    public SolarEstimationService(
            RoofGeometryService roofGeometryService,
            PricingRuleService pricingRuleService,
            RoofEstimateRepository roofEstimateRepository) {
        this.roofGeometryService = roofGeometryService;
        this.pricingRuleService = pricingRuleService;
        this.roofEstimateRepository = roofEstimateRepository;
    }

    @Transactional
    public EstimateResponse calculateAndSave(EstimateRequest request) {
        GeometrySummary geometry = roofGeometryService.analyze(
                request.getPolygonPoints(),
                request.getPolygonGeoJson(),
                request.getManualAreaSqM()
        );
        PricingRule rule = pricingRuleService.getActiveRule(request.getRegion());

        String normalizedRoofType = normalizeRoofType(request.getRoofType());
        double shading = request.getShadingFactor() != null ? request.getShadingFactor() : 1.0;
        double roofTypeFactor = roofTypeMultiplier(normalizedRoofType);

        double usableAreaSqM = round2(
                geometry.roofAreaSqM() * rule.getUsableRoofRatio() * roofTypeFactor * shading
        );
        int panelCount = Math.max(1, (int) Math.floor(usableAreaSqM / rule.getPanelAreaSqM()));
        double capacityKw = round2((panelCount * rule.getPanelWattageWatts()) / 1000.0);

        double dailyKwh = capacityKw * rule.getPeakSunHoursPerDay() * rule.getSystemEfficiency();
        double monthlyKwh = round2(dailyKwh * 30.0);
        double annualKwh = round2(dailyKwh * 365.0);

        BigDecimal capacityBd = BigDecimal.valueOf(capacityKw);
        BigDecimal installationCost = rule.getBaseInstallationFee()
                .add(rule.getCostPerKw().multiply(capacityBd))
                .setScale(2, RoundingMode.HALF_UP);

        BigDecimal monthlySavings = rule.getElectricityTariffPerKwh()
                .multiply(BigDecimal.valueOf(monthlyKwh))
                .setScale(2, RoundingMode.HALF_UP);

        BigDecimal annualSavings = rule.getElectricityTariffPerKwh()
                .multiply(BigDecimal.valueOf(annualKwh))
                .setScale(2, RoundingMode.HALF_UP);

        double paybackYears = annualSavings.compareTo(BigDecimal.ZERO) > 0
                ? installationCost.divide(annualSavings, 2, RoundingMode.HALF_UP).doubleValue()
                : 0.0;
        double co2OffsetKg = round2(annualKwh * rule.getCo2KgPerKwh());

        RoofEstimate estimate = new RoofEstimate();
        estimate.setEstimateCode("EST-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase(Locale.ROOT));
        estimate.setPolygonGeoJson(geometry.polygonGeoJson());
        estimate.setCenterLat(geometry.centerLat());
        estimate.setCenterLng(geometry.centerLng());
        estimate.setRoofAreaSqM(geometry.roofAreaSqM());
        estimate.setUsableAreaSqM(usableAreaSqM);
        estimate.setPanelCount(panelCount);
        estimate.setSystemCapacityKw(capacityKw);
        estimate.setEstimatedMonthlyKwh(monthlyKwh);
        estimate.setEstimatedAnnualKwh(annualKwh);
        estimate.setEstimatedInstallationCost(installationCost);
        estimate.setEstimatedMonthlySavings(monthlySavings);
        estimate.setEstimatedAnnualSavings(annualSavings);
        estimate.setPaybackYears(paybackYears);
        estimate.setCo2OffsetKgPerYear(co2OffsetKg);
        estimate.setRoofType(normalizedRoofType);
        estimate.setShadingFactor(shading);
        estimate.setPricingRule(rule);

        RoofEstimate saved = roofEstimateRepository.save(estimate);
        return toResponse(saved);
    }

    @Transactional(readOnly = true)
    public RoofEstimate findEntityById(Long id) {
        return roofEstimateRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Roof estimate not found: " + id));
    }

    @Transactional(readOnly = true)
    public EstimateResponse getEstimateById(Long id) {
        return toResponse(findEntityById(id));
    }

    @Transactional(readOnly = true)
    public EstimateResponse getEstimateByCode(String code) {
        RoofEstimate estimate = findOptionalByCode(code)
                .orElseThrow(() -> new NoSuchElementException("Roof estimate code not found: " + code));
        return toResponse(estimate);
    }

    @Transactional(readOnly = true)
    public Optional<RoofEstimate> findOptionalByCode(String code) {
        if (code == null || code.isBlank()) {
            return Optional.empty();
        }
        return roofEstimateRepository.findByEstimateCode(code.trim().toUpperCase(Locale.ROOT));
    }

    @Transactional(readOnly = true)
    public List<EstimateResponse> getRecentEstimates() {
        return roofEstimateRepository.findTop10ByOrderByCreatedAtDesc()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    public EstimateResponse toResponse(RoofEstimate e) {
        EstimateResponse dto = new EstimateResponse();
        dto.setId(e.getId());
        dto.setEstimateCode(e.getEstimateCode());
        dto.setPolygonGeoJson(e.getPolygonGeoJson());
        dto.setCenterLat(e.getCenterLat());
        dto.setCenterLng(e.getCenterLng());
        dto.setRoofAreaSqM(e.getRoofAreaSqM());
        dto.setUsableAreaSqM(e.getUsableAreaSqM());
        dto.setPanelCount(e.getPanelCount());
        dto.setSystemCapacityKw(e.getSystemCapacityKw());
        dto.setEstimatedMonthlyKwh(e.getEstimatedMonthlyKwh());
        dto.setEstimatedAnnualKwh(e.getEstimatedAnnualKwh());
        dto.setEstimatedInstallationCost(e.getEstimatedInstallationCost());
        dto.setEstimatedMonthlySavings(e.getEstimatedMonthlySavings());
        dto.setEstimatedAnnualSavings(e.getEstimatedAnnualSavings());
        dto.setPaybackYears(e.getPaybackYears());
        dto.setCo2OffsetKgPerYear(e.getCo2OffsetKgPerYear());
        dto.setRoofType(e.getRoofType());
        dto.setShadingFactor(e.getShadingFactor());
        dto.setPricingRuleName(e.getPricingRule().getRuleName());
        dto.setCreatedAt(e.getCreatedAt());
        return dto;
    }

    private String normalizeRoofType(String raw) {
        if (raw == null || raw.isBlank()) {
            return "FLAT";
        }
        return switch (raw.trim().toUpperCase(Locale.ROOT)) {
            case "SLOPED", "METAL", "TERRACE", "FLAT" -> raw.trim().toUpperCase(Locale.ROOT);
            default -> "FLAT";
        };
    }

    private double roofTypeMultiplier(String roofType) {
        return switch (roofType) {
            case "SLOPED" -> 0.94;
            case "METAL" -> 1.02;
            case "TERRACE" -> 0.98;
            default -> 1.0;
        };
    }

    private static double round2(double val) {
        return Math.round(val * 100.0) / 100.0;
    }
}
