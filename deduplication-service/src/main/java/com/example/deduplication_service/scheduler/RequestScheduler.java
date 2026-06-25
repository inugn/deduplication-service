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

    @Scheduled(fixedDelay = 3000)
    @Transactional
    public void processAccepted() {
        List<Request> requests = requestStatusRepository
                .findRequestsByLatestStatus(RequestStatus.Status.ACCEPTED);
        for (Request request : requests) {
            addStatus(request, RequestStatus.Status.VALIDATING);
        }
    }

    @Scheduled(fixedDelay = 3000)
    @Transactional
    public void processValidating() throws InterruptedException {
        List<Request> requests = requestStatusRepository
                .findRequestsByLatestStatus(RequestStatus.Status.VALIDATING);
        for (Request request : requests) {
            Thread.sleep(4000);
            addStatus(request, RequestStatus.Status.PROCESSING);
        }
    }

    @Scheduled(fixedDelay = 3000)
    @Transactional
    public void processProcessing() throws InterruptedException {
        List<Request> requests = requestStatusRepository
                .findRequestsByLatestStatus(RequestStatus.Status.PROCESSING);
        for (Request request : requests) {
            Thread.sleep(5000);
            addStatus(request, RequestStatus.Status.FINALIZING);
        }
    }

    @Scheduled(fixedDelay = 3000)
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
