package com.example.deduplication_service.repository;

import com.example.deduplication_service.model.Request;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.Optional;
import java.util.UUID;

public interface RequestRepository extends JpaRepository<Request, UUID>{

    // Ищет запрос по хешу среди нетерминальных статусов
    @Query("""
        SELECT r FROM Request r
        WHERE r.payloadHash = :payloadHash
        AND EXISTS (
            SELECT rs FROM RequestStatus rs
            WHERE rs.request = r
            AND rs.status NOT IN (
                com.example.deduplication_service.model.RequestStatus.Status.COMPLETED,
                com.example.deduplication_service.model.RequestStatus.Status.FAILED
            )
            AND rs.createdAt = (
                SELECT MAX(rs2.createdAt) FROM RequestStatus rs2
                WHERE rs2.request = r
            )
        )
    """)
    Optional<Request> findActiveByPayloadHash(String payloadHash);
}
