package com.example.paypls.controller;

import com.example.paypls.dto.request.ConsumePairingCodeDto;
import com.example.paypls.dto.response.PairingCodeResponseDto;
import com.example.paypls.entity.LinkedAccount;
import com.example.paypls.exception.CodeExpiredException;
import com.example.paypls.service.AccountLinkingService;
import jakarta.persistence.Entity;
import jakarta.validation.Valid;
import lombok.*;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/linking")
public class AccountLinkingController {
    private final AccountLinkingService accountLinkingService;

    public AccountLinkingController(AccountLinkingService accountLinkingService) {
        this.accountLinkingService = accountLinkingService;
    }

    @PostMapping("/generate/{parentId}")
    public PairingCodeResponseDto generatePairingCode( @PathVariable Long parentId){
        return accountLinkingService.generatePairingCode(parentId);
    }

    @PostMapping("/consume")
    public LinkedAccount consumePairingCode(@Valid @RequestBody ConsumePairingCodeDto consumePairingCodeDto) throws CodeExpiredException {
        return accountLinkingService.consumePairingCode(consumePairingCodeDto);
    }
}
