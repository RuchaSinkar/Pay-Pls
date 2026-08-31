package com.example.paypls.repository;

import com.example.paypls.entity.PaymentRequest;
import com.example.paypls.enums.RequestStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
@Repository
public interface PaymentRequestRepository extends JpaRepository<PaymentRequest,Long> {
    List<PaymentRequest> findByChildId(Long childId);
    List<PaymentRequest> findByParentId(Long parentId);
    List<PaymentRequest> findByStatus(RequestStatus status);
    List<PaymentRequest> findByStatusAndExpiresAtBefore(RequestStatus status, LocalDateTime time);

}
