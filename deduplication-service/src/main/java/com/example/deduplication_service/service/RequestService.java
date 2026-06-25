package com.example.deduplication_service.service;

import com.example.deduplication_service.dto.RequestResponseDTO;
import com.example.deduplication_service.dto.RequestStatusDTO;
import com.example.deduplication_service.model.Request;
import com.example.deduplication_service.model.RequestStatus;
import com.example.deduplication_service.repository.RequestRepository;
import com.example.deduplication_service.repository.RequestStatusRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import java.util.Optional;

@Service
public class RequestService {


    private final RequestRepository requestRepository;
    private final RequestStatusRepository requestStatusRepository;

    public RequestService(RequestRepository requestRepository,
                          RequestStatusRepository requestStatusRepository) {
        this.requestRepository = requestRepository;
        this.requestStatusRepository = requestStatusRepository;
    }

    @Transactional
    public RequestResponseDTO submitRequest(String payload) {
        // Вычисляем хеш от содержимого запроса
        String hash = computeHash(payload);

        // Ищем активный запрос с таким же хешем (дедупликация)
        Optional<Request> existing = requestRepository.findActiveByPayloadHash(hash);

        if (existing.isPresent()) {
            // Дубликат найден — увеличиваем счётчик и возвращаем существующий id
            Request duplicate = existing.get();
            duplicate.setDuplicateCount(duplicate.getDuplicateCount() + 1);
            requestRepository.save(duplicate);

            return new RequestResponseDTO(
                    duplicate.getId(),
                    "DUPLICATE",
                    true,
                    duplicate.getDuplicateCount()
            );
        }

        // Новый запрос — создаём и сохраняем
        Request request = new Request();
        request.setPayload(payload);
        request.setPayloadHash(hash);
        requestRepository.save(request);

        // Создаём первый статус ACCEPTED
        RequestStatus status = new RequestStatus();
        status.setRequest(request);
        status.setStatus(RequestStatus.Status.ACCEPTED);
        requestStatusRepository.save(status);

        return new RequestResponseDTO(
                request.getId(),
                "ACCEPTED",
                false,
                0
        );
    }

    @Transactional(readOnly = true)
    public RequestStatusDTO getStatus(String requestId) {
        Request request = requestRepository.findById(
                        java.util.UUID.fromString(requestId))
                .orElseThrow(() -> new RuntimeException("Запрос не найден"));

        RequestStatus latestStatus = requestStatusRepository
                .findLatestByRequest(request)
                .orElseThrow(() -> new RuntimeException("Статус не найден"));

        return new RequestStatusDTO(
                requestId,
                latestStatus.getStatus().name(),
                latestStatus.getCreatedAt()
        );
    }

    // Вычисляет SHA-256 хеш от строки
    private String computeHash(String input) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] bytes = digest.digest(input.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(bytes);
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("Ошибка вычисления хеша", e);
        }
    }
}
