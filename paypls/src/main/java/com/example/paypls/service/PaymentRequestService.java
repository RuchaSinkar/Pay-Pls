package com.example.paypls.service;

import com.example.paypls.dto.request.CreatePaymentRequestDto;
import com.example.paypls.entity.LinkedAccount;
import com.example.paypls.entity.PaymentRequest;
import com.example.paypls.enums.LinkStatus;
import com.example.paypls.enums.RequestStatus;
import com.example.paypls.exception.InvalidStateTransitionException;
import com.example.paypls.exception.ResourceNotFoundException;
import com.example.paypls.repository.LinkedAccountRepository;
import com.example.paypls.repository.PaymentRequestRepository;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Optional;

@Service
@AllArgsConstructor
public class PaymentRequestService {
    private final LinkedAccountRepository linkedAccountRepository;
    private final PaymentRequestRepository paymentRequestRepository;
    private final SpendRuleEvaluator spendRuleEvaluator;
    public PaymentRequest createPaymentRequest(CreatePaymentRequestDto createPaymentRequestDto){
        LinkedAccount linkedAccount=linkedAccountRepository.findByChildIdAndStatus(createPaymentRequestDto.getChildId(), LinkStatus.ACTIVE)
                .orElseThrow(()->new ResourceNotFoundException("No active parent linked to this child"));
        boolean autoApprove=spendRuleEvaluator.shouldAutoApprove(createPaymentRequestDto.getChildId(), createPaymentRequestDto.getAmount(), createPaymentRequestDto.getCategory());
        PaymentRequest paymentRequest=new PaymentRequest();
        paymentRequest.setChildId(createPaymentRequestDto.getChildId());
        paymentRequest.setParentId(linkedAccount.getParentId());
        paymentRequest.setPayeeUpiId(createPaymentRequestDto.getPayeeUpiId());
        paymentRequest.setPayeeName(createPaymentRequestDto.getPayeeName());
        paymentRequest.setAmount(createPaymentRequestDto.getAmount());
        paymentRequest.setCreatedAt(LocalDateTime.now());
        paymentRequest.setCategory(createPaymentRequestDto.getCategory());
        paymentRequest.setExpiresAt(LocalDateTime.now().plusMinutes(2));

        if(autoApprove){
            paymentRequest.setStatus(RequestStatus.APPROVED);
            paymentRequest.setRespondedAt(LocalDateTime.now());
        }
        else{
            paymentRequest.setStatus(RequestStatus.PENDING);
        }
        paymentRequestRepository.save(paymentRequest);
        return paymentRequest;
    }

    public PaymentRequest denyRequest(Long requestId) throws InvalidStateTransitionException {
        Optional<PaymentRequest> optionalPaymentRequest=paymentRequestRepository.findById(requestId);
        if(optionalPaymentRequest.isEmpty()) throw new ResourceNotFoundException("Payment Request not found");
        PaymentRequest paymentRequest=optionalPaymentRequest.get();
        if(!paymentRequest.getStatus().equals(RequestStatus.PENDING)){
            throw new InvalidStateTransitionException("Status is not pending");
        }
            paymentRequest.setStatus(RequestStatus.DENIED);
            paymentRequest.setRespondedAt(LocalDateTime.now());
            paymentRequestRepository.save(paymentRequest);
            return paymentRequest;
    }

    public PaymentRequest approveRequest(Long requestId) throws InvalidStateTransitionException {
        Optional<PaymentRequest> optionalPaymentRequest=paymentRequestRepository.findById(requestId);
        if(optionalPaymentRequest.isEmpty()) throw new ResourceNotFoundException("Payment Request not found");
        PaymentRequest paymentRequest=optionalPaymentRequest.get();
        if(!paymentRequest.getStatus().equals(RequestStatus.PENDING)){
            throw new InvalidStateTransitionException("Status is not pending");
        }
        paymentRequest.setStatus(RequestStatus.APPROVED);
        paymentRequest.setRespondedAt(LocalDateTime.now());
        paymentRequestRepository.save(paymentRequest);
        return paymentRequest;
    }

    public PaymentRequest confirmRequest(Long requestId) throws InvalidStateTransitionException {
        Optional<PaymentRequest> optionalPaymentRequest=paymentRequestRepository.findById(requestId);
        if(optionalPaymentRequest.isEmpty()) throw new ResourceNotFoundException("Payment Request not found");
        PaymentRequest paymentRequest=optionalPaymentRequest.get();
        if(!paymentRequest.getStatus().equals(RequestStatus.APPROVED)){
            throw new InvalidStateTransitionException("Status is not valid");
        }
        paymentRequest.setStatus(RequestStatus.CONFIRMED);
        paymentRequestRepository.save(paymentRequest);
        return paymentRequest;
    }
}
