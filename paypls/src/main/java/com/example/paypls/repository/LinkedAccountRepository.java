package com.example.paypls.repository;

import com.example.paypls.entity.LinkedAccount;
import com.example.paypls.enums.LinkStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
@Repository
public interface LinkedAccountRepository extends JpaRepository<LinkedAccount,Long> {
    Optional<LinkedAccount> findByChildIdAndStatus(Long childId, LinkStatus status);

    Optional<LinkedAccount> findByParentIdAndStatus(Long parentId, LinkStatus pending);

    Optional<LinkedAccount> findByPairingCode(String pairingCode);
}
