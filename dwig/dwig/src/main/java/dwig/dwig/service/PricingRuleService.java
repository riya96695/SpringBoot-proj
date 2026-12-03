package dwig.dwig.service;

import dwig.dwig.dto.PricingRuleDto;
import dwig.dwig.entity.PricingRule;
import dwig.dwig.repository.PricingRuleRepository;
import jakarta.annotation.PostConstruct;
import java.math.BigDecimal;
import java.util.List;
import java.util.NoSuchElementException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Manages configurable solar equipment, yield, and tariff pricing rules.
 */
@Service
public class PricingRuleService {

    private final PricingRuleRepository pricingRuleRepository;

    public PricingRuleService(PricingRuleRepository pricingRuleRepository) {
        this.pricingRuleRepository = pricingRuleRepository;
    }

    @PostConstruct
    @Transactional
    public void ensureDefaultRulesSeeded() {
        if (pricingRuleRepository.count() == 0) {
            PricingRule residential = new PricingRule();
            residential.setRuleName("Standard Residential Rooftop 2026");
            residential.setRegion("DEFAULT");
            residential.setPanelWattageWatts(550.0);
            residential.setPanelAreaSqM(2.58);
            residential.setUsableRoofRatio(0.75);
            residential.setPeakSunHoursPerDay(4.8);
            residential.setSystemEfficiency(0.82);
            residential.setCostPerKw(new BigDecimal("52000.00"));
            residential.setBaseInstallationFee(new BigDecimal("18000.00"));
            residential.setElectricityTariffPerKwh(new BigDecimal("8.50"));
            residential.setCo2KgPerKwh(0.82);
            residential.setActive(true);
            pricingRuleRepository.save(residential);

            PricingRule commercial = new PricingRule();
            commercial.setRuleName("Commercial High-Yield Array 2026");
            commercial.setRegion("COMMERCIAL");
            commercial.setPanelWattageWatts(585.0);
            commercial.setPanelAreaSqM(2.65);
            commercial.setUsableRoofRatio(0.82);
            commercial.setPeakSunHoursPerDay(5.1);
            commercial.setSystemEfficiency(0.84);
            commercial.setCostPerKw(new BigDecimal("47500.00"));
            commercial.setBaseInstallationFee(new BigDecimal("35000.00"));
            commercial.setElectricityTariffPerKwh(new BigDecimal("10.20"));
            commercial.setCo2KgPerKwh(0.82);
            commercial.setActive(true);
            pricingRuleRepository.save(commercial);
        }
    }

    @Transactional
    public PricingRule getActiveRule(String region) {
        if (region != null && !region.isBlank()) {
            var match = pricingRuleRepository.findFirstByRegionIgnoreCaseAndActiveTrueOrderByUpdatedAtDesc(region.trim());
            if (match.isPresent()) {
                return match.get();
            }
        }
        return pricingRuleRepository.findFirstByActiveTrueOrderByUpdatedAtDesc()
                .orElseGet(() -> {
                    ensureDefaultRulesSeeded();
                    return pricingRuleRepository.findFirstByActiveTrueOrderByUpdatedAtDesc()
                            .orElseThrow(() -> new IllegalStateException("No active pricing rule available."));
                });
    }

    @Transactional(readOnly = true)
    public PricingRuleDto getActiveRuleDto(String region) {
        return toDto(getActiveRule(region));
    }

    @Transactional(readOnly = true)
    public List<PricingRuleDto> listAllRules() {
        return pricingRuleRepository.findAll().stream().map(this::toDto).toList();
    }

    @Transactional
    public PricingRuleDto createRule(PricingRuleDto dto) {
        PricingRule entity = new PricingRule();
        applyDto(dto, entity);
        return toDto(pricingRuleRepository.save(entity));
    }

    @Transactional
    public PricingRuleDto updateRule(Long id, PricingRuleDto dto) {
        PricingRule entity = pricingRuleRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Pricing rule not found: " + id));
        applyDto(dto, entity);
        return toDto(pricingRuleRepository.save(entity));
    }

    private void applyDto(PricingRuleDto dto, PricingRule entity) {
        entity.setRuleName(dto.getRuleName().trim());
        entity.setRegion(dto.getRegion().trim().toUpperCase());
        entity.setPanelWattageWatts(dto.getPanelWattageWatts());
        entity.setPanelAreaSqM(dto.getPanelAreaSqM());
        entity.setUsableRoofRatio(dto.getUsableRoofRatio());
        entity.setPeakSunHoursPerDay(dto.getPeakSunHoursPerDay());
        entity.setSystemEfficiency(dto.getSystemEfficiency());
        entity.setCostPerKw(dto.getCostPerKw());
        entity.setBaseInstallationFee(dto.getBaseInstallationFee());
        entity.setElectricityTariffPerKwh(dto.getElectricityTariffPerKwh());
        entity.setCo2KgPerKwh(dto.getCo2KgPerKwh());
        entity.setActive(dto.isActive());
    }

    public PricingRuleDto toDto(PricingRule entity) {
        PricingRuleDto dto = new PricingRuleDto();
        dto.setId(entity.getId());
        dto.setRuleName(entity.getRuleName());
        dto.setRegion(entity.getRegion());
        dto.setPanelWattageWatts(entity.getPanelWattageWatts());
        dto.setPanelAreaSqM(entity.getPanelAreaSqM());
        dto.setUsableRoofRatio(entity.getUsableRoofRatio());
        dto.setPeakSunHoursPerDay(entity.getPeakSunHoursPerDay());
        dto.setSystemEfficiency(entity.getSystemEfficiency());
        dto.setCostPerKw(entity.getCostPerKw());
        dto.setBaseInstallationFee(entity.getBaseInstallationFee());
        dto.setElectricityTariffPerKwh(entity.getElectricityTariffPerKwh());
        dto.setCo2KgPerKwh(entity.getCo2KgPerKwh());
        dto.setActive(entity.isActive());
        return dto;
    }
}
