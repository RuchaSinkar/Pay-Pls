package com.example.paypls.repository;

import com.example.paypls.entity.SpendRule;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
@Repository
public interface SpendRuleRepository extends JpaRepository<SpendRule,Long> {
    Optional<SpendRule> findByChildId(Long childId);
}
