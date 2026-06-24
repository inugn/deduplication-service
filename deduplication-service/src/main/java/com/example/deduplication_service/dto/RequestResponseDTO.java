package com.example.deduplication_service.dto;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
public class RequestResponseDTO {

    private UUID id;
    private String status;
    private boolean duplicate;
    private int duplicateCount;

    public RequestResponseDTO(UUID id, String status, boolean duplicate, int duplicateCount) {
        this.id = id;
        this.status = status;
        this.duplicate = duplicate;
        this.duplicateCount = duplicateCount;
    }
}
