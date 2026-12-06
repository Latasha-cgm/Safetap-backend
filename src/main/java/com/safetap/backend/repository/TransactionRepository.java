package com.safetap.backend.repository;

import com.safetap.backend.model.Transaction;
import com.safetap.backend.model.TransactionStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.Instant;
import java.util.List;

public interface TransactionRepository extends JpaRepository<Transaction, Long> {

    /** Used by the velocity rule: how many attempts in the recent window. */
    long countByUserIdAndCreatedAtAfter(Long userId, Instant after);

    List<Transaction> findByUserIdAndStatus(Long userId, TransactionStatus status);

    List<Transaction> findTop50ByOrderByIdDesc();

    List<Transaction> findTop50ByUserIdOrderByIdDesc(Long userId);
}
