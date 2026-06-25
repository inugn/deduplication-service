package com.example.deduplication_service.scheduler;

import com.example.deduplication_service.model.Request;
import com.example.deduplication_service.model.RequestStatus;
import com.example.deduplication_service.repository.RequestStatusRepository;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.Map;

import java.util.List;

@Component
public class RequestScheduler {

    private final RequestStatusRepository requestStatusRepository;
    private final ObjectMapper objectMapper = new ObjectMapper();

    public RequestScheduler(RequestStatusRepository requestStatusRepository) {
        this.requestStatusRepository = requestStatusRepository;
    }

    @Scheduled(fixedDelay = 5000, initialDelay = 0)
    @Transactional
    public void processAccepted() {
        List<Request> requests = requestStatusRepository
                .findRequestsByLatestStatus(RequestStatus.Status.ACCEPTED);
        for (Request request : requests) {
            addStatus(request, RequestStatus.Status.VALIDATING);
        }
    }

    @Scheduled(fixedDelay = 5000, initialDelay = 1000)
    @Transactional
    public void processValidating() throws InterruptedException {
        List<Request> requests = requestStatusRepository
                .findRequestsByLatestStatus(RequestStatus.Status.VALIDATING);
        for (Request request : requests) {
            Thread.sleep(4000);
            try {
                objectMapper.readValue(request.getPayload(), Map.class);
                addStatus(request, RequestStatus.Status.PROCESSING);
            } catch (Exception e) {
                addStatus(request, RequestStatus.Status.FAILED);
            }
        }
    }

    @Scheduled(fixedDelay = 5000, initialDelay = 2000)
    @Transactional
    public void processProcessing() throws InterruptedException {
        List<Request> requests = requestStatusRepository
                .findRequestsByLatestStatus(RequestStatus.Status.PROCESSING);
        for (Request request : requests) {
            Thread.sleep(5000);
            addStatus(request, RequestStatus.Status.FINALIZING);
        }
    }

    @Scheduled(fixedDelay = 5000, initialDelay = 3000)
    @Transactional
    public void processFinalizing() throws InterruptedException {
        List<Request> requests = requestStatusRepository
                .findRequestsByLatestStatus(RequestStatus.Status.FINALIZING);
        for (Request request : requests) {
            Thread.sleep(4000);
            addStatus(request, RequestStatus.Status.COMPLETED);
        }
    }

    private void addStatus(Request request, RequestStatus.Status status) {
        RequestStatus requestStatus = new RequestStatus();
        requestStatus.setRequest(request);
        requestStatus.setStatus(status);
        requestStatusRepository.save(requestStatus);
    }
}
