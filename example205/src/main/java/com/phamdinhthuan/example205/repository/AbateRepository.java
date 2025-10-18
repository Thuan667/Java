package com.phamdinhthuan.example205.repository;

import com.phamdinhthuan.example205.Entity.Abate;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface AbateRepository extends JpaRepository<Abate, Long> {
    List<Abate> findByUserIdAndAbateStatus(Long userId, int abateStatus);

    Optional<Abate> findByTxnRef(String txnRef);
}
