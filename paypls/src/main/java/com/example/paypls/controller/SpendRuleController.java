package com.example.paypls.controller;

import com.example.paypls.dto.request.CreateSpendRuleDto;
import com.example.paypls.dto.response.SpendRuleResponseDto;
import com.example.paypls.service.SpendRuleService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/spend-rules")
public class SpendRuleController {

    private final SpendRuleService spendRuleService;

    public SpendRuleController(SpendRuleService spendRuleService) {
        this.spendRuleService = spendRuleService;
    }

    @PostMapping
    public SpendRuleResponseDto createOrUpdate(@Valid @RequestBody CreateSpendRuleDto dto) {
        return spendRuleService.createOrUpdateSpendRule(dto);
    }

    @GetMapping("/{childId}")
    public SpendRuleResponseDto getForChild(@PathVariable Long childId) {
        return spendRuleService.getSpendRuleForChild(childId);
    }
}