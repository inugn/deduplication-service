package com.example.deduplication_service.controller;


import com.example.deduplication_service.dto.RequestResponseDTO;
import com.example.deduplication_service.dto.RequestStatusDTO;
import com.example.deduplication_service.service.RequestService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/requests")
public class RequestController {

    private final RequestService requestService;

    public RequestController(RequestService requestService) {
        this.requestService = requestService;
    }

    // Подать запрос — принимает произвольный JSON как строку
    @PostMapping
    public ResponseEntity<RequestResponseDTO> submit(@RequestBody String payload) {
        return ResponseEntity.ok(requestService.submitRequest(payload));
    }

    // Получить текущий статус запроса
    @GetMapping("/{id}/status")
    public ResponseEntity<RequestStatusDTO> getStatus(@PathVariable String id) {
        return ResponseEntity.ok(requestService.getStatus(id));
    }
}
