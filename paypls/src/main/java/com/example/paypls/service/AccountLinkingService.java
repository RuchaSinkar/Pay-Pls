package com.example.paypls.service;

import com.example.paypls.entity.LinkedAccount;
import com.example.paypls.enums.LinkStatus;
import com.example.paypls.exception.CodeExpiredException;
import com.example.paypls.exception.ResourceNotFoundException;
import com.example.paypls.repository.LinkedAccountRepository;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.Optional;

@Service
@AllArgsConstructor
public class AccountLinkingService {
    private final LinkedAccountRepository linkedAccountRepository;
    public String generatePairingCode(Long parentId){
        Optional<LinkedAccount> existingPending=linkedAccountRepository.findByParentIdAndStatus(parentId, LinkStatus.PENDING);
        LinkedAccount linkedAccount;
        if(existingPending.isPresent()){
            linkedAccount=existingPending.get();
        }else{
            linkedAccount=new LinkedAccount();
            linkedAccount.setParentId(parentId);
            linkedAccount.setStatus(LinkStatus.PENDING);
            linkedAccount.setCreatedAt(LocalDateTime.now());
        }

        SecureRandom secureRandom=new SecureRandom();
        int number=secureRandom.nextInt(1_000_000);
        String code=String.format("%06d",number);

        linkedAccount.setPairingCode(code);
        linkedAccount.setPairingCodeExpiresAt(LocalDateTime.now().plusMinutes(10));

        linkedAccountRepository.save(linkedAccount);

        return code;
    }

    public LinkedAccount consumePairingCode(String code, Long childId) throws CodeExpiredException {
        Optional<LinkedAccount> existingLinkedAccount=linkedAccountRepository.findByPairingCode(code);
        LinkedAccount linkedAccount;
        if(existingLinkedAccount.isEmpty()) throw new ResourceNotFoundException("Linked Account Not Found");
        else{
            linkedAccount=existingLinkedAccount.get();
            if(linkedAccount.getStatus().equals(LinkStatus.PENDING) && linkedAccount.getPairingCodeExpiresAt().isAfter(LocalDateTime.now())){
                linkedAccount.setChildId(childId);
                linkedAccount.setStatus(LinkStatus.ACTIVE);
                linkedAccount.setPairingCode(null);
                linkedAccount.setPairingCodeExpiresAt(null);
                linkedAccountRepository.save(linkedAccount);
            }
            else{
                throw new CodeExpiredException("Code Expired");
            }
        }
        return linkedAccount;
    }
}
