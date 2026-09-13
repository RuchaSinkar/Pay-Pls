package com.example.paypls.service;

import com.example.paypls.dto.request.CreatePaymentRequestDto;
import com.example.paypls.entity.LinkedAccount;
import com.example.paypls.entity.PaymentRequest;
import com.example.paypls.entity.User;
import com.example.paypls.enums.LinkStatus;
import com.example.paypls.enums.RequestStatus;
import com.example.paypls.exception.InvalidStateTransitionException;
import com.example.paypls.exception.ResourceNotFoundException;
import com.example.paypls.exception.UnauthorizedAccessException;
import com.example.paypls.repository.LinkedAccountRepository;
import com.example.paypls.repository.PaymentRequestRepository;
import com.example.paypls.repository.UserRepository;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
@AllArgsConstructor
public class PaymentRequestService {
    private final LinkedAccountRepository linkedAccountRepository;
    private final PaymentRequestRepository paymentRequestRepository;
    private final NotificationService notificationService;
    private final SpendRuleEvaluator spendRuleEvaluator;
    private final UserRepository userRepository;
    public PaymentRequest createPaymentRequest(Long childId,CreatePaymentRequestDto createPaymentRequestDto){
        LinkedAccount linkedAccount=linkedAccountRepository.findByChildIdAndStatus(childId, LinkStatus.ACTIVE)
                .orElseThrow(()->new ResourceNotFoundException("No active parent linked to this child"));
        boolean autoApprove=spendRuleEvaluator.shouldAutoApprove(childId, createPaymentRequestDto.getAmount(), createPaymentRequestDto.getCategory());
        PaymentRequest paymentRequest=new PaymentRequest();
        paymentRequest.setChildId(childId);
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
            // fetch the parent's User to get their fcmToken
            Optional<User> optionalUser=userRepository.findById(linkedAccount.getParentId());
            User parentUser;
            if(optionalUser.isPresent()) {
                parentUser = optionalUser.get();
                notificationService.sendPaymentRequestNotification(
                        parentUser.getFcmToken(),
                        createPaymentRequestDto.getPayeeName(),
                        createPaymentRequestDto.getAmount().toString()
                );
            }
        }
        paymentRequestRepository.save(paymentRequest);
        return paymentRequest;
    }

    public PaymentRequest denyRequest(Long requestId,Long currentUserId) throws InvalidStateTransitionException, UnauthorizedAccessException {
        Optional<PaymentRequest> optionalPaymentRequest=paymentRequestRepository.findById(requestId);
        if(optionalPaymentRequest.isEmpty()) throw new ResourceNotFoundException("Payment Request not found");
        PaymentRequest paymentRequest=optionalPaymentRequest.get();
        if(!paymentRequest.getParentId().equals(currentUserId)) throw new UnauthorizedAccessException("You are not authorized to act on this request");
        if(!paymentRequest.getStatus().equals(RequestStatus.PENDING)){
            throw new InvalidStateTransitionException("Status is not pending");
        }
            paymentRequest.setStatus(RequestStatus.DENIED);
            paymentRequest.setRespondedAt(LocalDateTime.now());
            paymentRequestRepository.save(paymentRequest);
            return paymentRequest;
    }

    public PaymentRequest approveRequest(Long requestId,Long currentUserId) throws InvalidStateTransitionException, UnauthorizedAccessException {
        Optional<PaymentRequest> optionalPaymentRequest=paymentRequestRepository.findById(requestId);
        if(optionalPaymentRequest.isEmpty()) throw new ResourceNotFoundException("Payment Request not found");
        PaymentRequest paymentRequest=optionalPaymentRequest.get();
        if(!paymentRequest.getParentId().equals(currentUserId)) throw new UnauthorizedAccessException("You are not authorized to act on this request");
        if(!paymentRequest.getStatus().equals(RequestStatus.PENDING)){
            throw new InvalidStateTransitionException("Status is not pending");
        }
        paymentRequest.setStatus(RequestStatus.APPROVED);
        paymentRequest.setRespondedAt(LocalDateTime.now());
        paymentRequestRepository.save(paymentRequest);
        return paymentRequest;
    }

    public PaymentRequest confirmRequest(Long requestId,Long currentUserId) throws InvalidStateTransitionException, UnauthorizedAccessException {
        Optional<PaymentRequest> optionalPaymentRequest=paymentRequestRepository.findById(requestId);
        if(optionalPaymentRequest.isEmpty()) throw new ResourceNotFoundException("Payment Request not found");
        PaymentRequest paymentRequest=optionalPaymentRequest.get();
        if(!paymentRequest.getParentId().equals(currentUserId)) throw new UnauthorizedAccessException("You are not authorized to act on this request");
        if(!paymentRequest.getStatus().equals(RequestStatus.APPROVED)){
            throw new InvalidStateTransitionException("Status is not valid");
        }
        paymentRequest.setStatus(RequestStatus.CONFIRMED);
        paymentRequestRepository.save(paymentRequest);
        return paymentRequest;
    }
    public PaymentRequest getRequestById(Long id) {
        return paymentRequestRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Payment request not found"));
    }

    public List<PaymentRequest> getRequestsForChild(Long childId) {
        return paymentRequestRepository.findByChildId(childId);
    }

    public List<PaymentRequest> getRequestsForParent(Long parentId) {
        return paymentRequestRepository.findByParentId(parentId);
    }
}
