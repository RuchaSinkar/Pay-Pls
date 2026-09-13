package com.example.paypls.service;

import com.example.paypls.dto.request.CreateSpendRuleDto;
import com.example.paypls.dto.response.SpendRuleResponseDto;
import com.example.paypls.entity.SpendRule;
import com.example.paypls.repository.SpendRuleRepository;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
@AllArgsConstructor
public class SpendRuleService {

    private final SpendRuleRepository spendRuleRepository;

    public SpendRuleResponseDto createOrUpdateSpendRule(CreateSpendRuleDto dto) {
        Optional<SpendRule> existing = spendRuleRepository.findByChildId(dto.getChildId());

        SpendRule spendRule = existing.orElseGet(SpendRule::new);
        spendRule.setChildId(dto.getChildId());
        spendRule.setMaxAutoApproveAmount(dto.getMaxAutoApproveAmount());
        spendRule.setDailyLimit(dto.getDailyLimit());
        spendRule.setAllowedCategories(dto.getAllowedCategories());

        spendRuleRepository.save(spendRule);

        return toResponseDto(spendRule);
    }

    public SpendRuleResponseDto getSpendRuleForChild(Long childId) {
        SpendRule spendRule = spendRuleRepository.findByChildId(childId)
                .orElseThrow(() -> new com.example.paypls.exception.ResourceNotFoundException(
                        "No spend rule configured for this child"));
        return toResponseDto(spendRule);
    }

    private SpendRuleResponseDto toResponseDto(SpendRule spendRule) {
        SpendRuleResponseDto dto = new SpendRuleResponseDto();
        dto.setId(spendRule.getId());
        dto.setChildId(spendRule.getChildId());
        dto.setMaxAutoApproveAmount(spendRule.getMaxAutoApproveAmount());
        dto.setDailyLimit(spendRule.getDailyLimit());
        dto.setAllowedCategories(spendRule.getAllowedCategories());
        return dto;
    }
}