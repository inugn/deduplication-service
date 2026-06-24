package com.example.deduplication_service.dto;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
public class RequestStatusDTO {

    private String requestId;
    private String status;
    private LocalDateTime createdAt;

    public RequestStatusDTO(String requestId, String status, LocalDateTime createdAt) {
        this.requestId = requestId;
        this.status = status;
        this.createdAt = createdAt;
    }
}
