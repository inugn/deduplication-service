package com.example.deduplication_service.repository;

import com.example.deduplication_service.model.Request;
import com.example.deduplication_service.model.RequestStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface RequestStatusRepository extends JpaRepository<RequestStatus, Long>{

    // Получить последний статус запроса
    @Query("""
        SELECT rs FROM RequestStatus rs
        WHERE rs.request = :request
        ORDER BY rs.createdAt DESC
        LIMIT 1
    """)
    Optional<RequestStatus> findLatestByRequest(Request request);

    // Получить все запросы с определённым последним статусом
    @Query("""
        SELECT rs.request FROM RequestStatus rs
        WHERE rs.status = :status
        AND rs.createdAt = (
            SELECT MAX(rs2.createdAt) FROM RequestStatus rs2
            WHERE rs2.request = rs.request
        )
    """)
    List<Request> findRequestsByLatestStatus(RequestStatus.Status status);
}
