package com.example.deduplication_service.scheduler;

import com.example.deduplication_service.model.Request;
import com.example.deduplication_service.model.RequestStatus;
import com.example.deduplication_service.repository.RequestStatusRepository;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Component
public class RequestScheduler {

    private final RequestStatusRepository requestStatusRepository;

    public RequestScheduler(RequestStatusRepository requestStatusRepository) {
        this.requestStatusRepository = requestStatusRepository;
    }

    @Scheduled(fixedDelay = 5000)
    @Transactional
    public void processRequests() {
        List<Request> requests = requestStatusRepository
                .findRequestsByLatestStatus(RequestStatus.Status.ACCEPTED);

        for (Request request : requests) {
            processRequest(request);
        }
    }

    private void processRequest(Request request) {
        try {
            addStatus(request, RequestStatus.Status.VALIDATING);
            Thread.sleep(3000);

            addStatus(request, RequestStatus.Status.PROCESSING);
            Thread.sleep(5000);

            addStatus(request, RequestStatus.Status.FINALIZING);
            Thread.sleep(3000);

            addStatus(request, RequestStatus.Status.COMPLETED);

        } catch (InterruptedException e) {
            addStatus(request, RequestStatus.Status.FAILED);
            Thread.currentThread().interrupt();
        }
    }

    private void addStatus(Request request, RequestStatus.Status status) {
        RequestStatus requestStatus = new RequestStatus();
        requestStatus.setRequest(request);
        requestStatus.setStatus(status);
        requestStatusRepository.save(requestStatus);
    }
}
