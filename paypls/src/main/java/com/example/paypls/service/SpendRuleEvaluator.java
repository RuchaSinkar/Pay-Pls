package com.example.paypls.service;

import com.example.paypls.entity.SpendRule;
import com.example.paypls.repository.SpendRuleRepository;
import lombok.AllArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.Optional;

@Service
@AllArgsConstructor
public class SpendRuleEvaluator {
    private final SpendRuleRepository spendRuleRepository;
    public boolean shouldAutoApprove(Long childId, BigDecimal amount, String category) {
        Optional<SpendRule> ruleOptional=spendRuleRepository.findByChildId(childId);
        if(ruleOptional.isEmpty()) return false;
        SpendRule rule=ruleOptional.get();
        boolean withinAmountLimit=amount.compareTo(rule.getMaxAutoApproveAmount())<=0;
        boolean categoryAllowed= Arrays.asList(rule.getAllowedCategories().split(","))
                .contains(category);
        return withinAmountLimit && categoryAllowed;
    }
}
