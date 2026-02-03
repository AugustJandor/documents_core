package documents.core.service.implementation;

import documents.core.data.dto.request.*;
import documents.core.data.dto.response.*;
import documents.core.data.entity.data.Document;
import documents.core.data.enums.ApprovalStatuses;
import documents.core.data.enums.DocumentStatuses;
import documents.core.data.enums.EventActions;
import documents.core.data.repository.DocumentRepository;
import documents.core.service.DocumentEventService;
import documents.core.service.DocumentService;
import documents.core.util.exception.NotFoundException;
import documents.core.util.exception.ValidationException;
import documents.core.util.mapping.DocumentMapper;
import documents.core.util.validation.DocumentDraftRequestValidator;
import documents.core.util.validation.DocumentSearchFilterValidator;
import jakarta.persistence.EntityManager;
import jakarta.persistence.Query;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionTemplate;
import org.springframework.util.CollectionUtils;
import org.springframework.web.client.RestClient;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;

@Service
@Slf4j
public class DocumentServiceImpl implements DocumentService {

    private final TransactionTemplate transactionTemplate;
    private final DocumentRepository documentRepository;
    private final DocumentEventService documentEventService;
    private final DocumentMapper documentMapper;
    private final DocumentDraftRequestValidator documentDraftRequestValidator;
    private final RestClient approvalRegistryApiClient;
    private final EntityManager entityManager;
    private final DocumentSearchFilterValidator documentSearchFilterValidator;


    public DocumentServiceImpl(TransactionTemplate transactionTemplate,
                               DocumentRepository documentRepository,
                               DocumentEventService documentEventService,
                               DocumentMapper documentMapper,
                               DocumentDraftRequestValidator documentDraftRequestValidator,
                               RestClient approvalRegistryApiClient,
                               EntityManager entityManager,
                               DocumentSearchFilterValidator documentSearchFilterValidator) {
        this.transactionTemplate = transactionTemplate;
        this.documentRepository = documentRepository;
        this.documentEventService = documentEventService;
        this.documentMapper = documentMapper;
        this.documentDraftRequestValidator = documentDraftRequestValidator;
        this.approvalRegistryApiClient = approvalRegistryApiClient;
        this.entityManager = entityManager;
        this.documentSearchFilterValidator = documentSearchFilterValidator;
    }

    @Override
    public DocumentResponse create(DocumentDraftRequest request) {
        documentDraftRequestValidator.validate(request);
        Document document = documentMapper.draftRequestToDocument(request);
        documentRepository.save(document);
        log.info("Document created " + document.getId());
        return documentMapper.toResponse(document);
    }

    @Override
    public DocumentResponse findOne(UUID id) {
        return documentMapper.toResponse(documentRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("No document found with ID:" + id)));
    }

    @Override
    public List<DocumentResponse> findAll(List<UUID> ids,
                                          Integer page,
                                          Integer pageSize,
                                          String sortingProperty,
                                          String sortingOrder
    ) {
        if (CollectionUtils.isEmpty(ids)) {
            throw new ValidationException("List of document ids is empty");
        }

        Sort sort = Sort.by(sortingProperty).ascending();
        if (sortingOrder.equalsIgnoreCase("DESC")) {
            sort = Sort.by(sortingProperty).descending();
        }

        List<Document> documents = documentRepository.findByIds(ids, PageRequest.of(page, pageSize, sort)).getContent();
        return documents.stream().map(documentMapper::toResponse).toList();
    }

    @Override
    public List<DocumentSubmissionResponse> submit(List<UUID> ids, String initiator, String commentary) {

        long startTime = System.nanoTime();

        ExecutorService executorService = Executors.newFixedThreadPool(Math.min(Runtime.getRuntime().availableProcessors(), 8));

        List<CompletableFuture<DocumentSubmissionResponse>> futures = ids.stream()
                .map(id ->
                        CompletableFuture.supplyAsync(() -> transactionTemplate.execute(status -> {
                                    Document document = documentRepository.fetchDocumentForUpdate(id).orElse(null);
                                    DocumentSubmissionResponse validationError = validateDocumentForSubmission(document, id);
                                    if (validationError != null) {
                                        return validationError;
                                    }

                                    document.setStatus(DocumentStatuses.SUBMITTED);
                                    DocumentEventRequest eventRequest = new DocumentEventRequest(
                                            document,
                                            EventActions.SUBMIT,
                                            initiator,
                                            commentary);
                                    documentEventService.recordEvent(eventRequest);
                                    documentRepository.save(document);
                                    log.info("Document successfully submitted " + id);
                                    return new DocumentSubmissionResponse(
                                            id,
                                            "Document successfully submitted " + id
                                    );
                                }
                        ), executorService)).toList();

        CompletableFuture<Void> allDone = CompletableFuture.allOf(
                futures.toArray(new CompletableFuture[0])
        );
        allDone.join();

        closeExecutorService(executorService);

        long duration = System.nanoTime() - startTime;
        log.info(ids.size() + "Documents processed for submission in {} milliseconds", duration / 1_000_000.0);

        return futures.stream().map(CompletableFuture::join).toList();
    }

    @Override
    public List<DocumentApprovalResponse> approve(List<UUID> ids, String initiator, String commentary) {

        long startTime = System.nanoTime();

        ExecutorService executorService = Executors.newFixedThreadPool(Math.min(Runtime.getRuntime().availableProcessors(), 8));

        List<CompletableFuture<DocumentApprovalResponse>> futures = ids.stream()
                .map(id ->
                        CompletableFuture.supplyAsync(() -> transactionTemplate.execute(status -> {
                                    log.info("МЫ В ТРЕДЕ " + Thread.currentThread().getName());
                                    Document document = documentRepository.fetchDocumentForUpdate(id).orElse(null);
                                    DocumentApprovalResponse validationError = validateDocumentForApproval(document, id);
                                    if (validationError != null) {
                                        return validationError;
                                    }

                                    ApprovalRequest approvalRequest = new ApprovalRequest(
                                            id,
                                            commentary
                                    );

                                    ApprovalResponse approvalResponse = approvalRegistryApiClient.post()
                                            .uri("/approval/approve")
                                            .contentType(MediaType.APPLICATION_JSON)
                                            .body(approvalRequest)
                                            .retrieve()
                                            .body(ApprovalResponse.class);

                                    if (approvalResponse != null && approvalResponse.status().equals(ApprovalStatuses.APPROVED)) {
                                        document.setStatus(DocumentStatuses.APPROVED);
                                        DocumentEventRequest eventRequest = new DocumentEventRequest(
                                                document,
                                                EventActions.APPROVE,
                                                initiator, commentary
                                        );
                                        documentEventService.recordEvent(eventRequest);
                                        documentRepository.save(document);
                                        return new DocumentApprovalResponse(
                                                id,
                                                "Document successfully approved " + id
                                        );
                                    } else {
                                        return new DocumentApprovalResponse(
                                                id,
                                                "Approval rejected for Document " + id
                                        );
                                    }
                                }
                        ), executorService)).toList();

        CompletableFuture<Void> allDone = CompletableFuture.allOf(
                futures.toArray(new CompletableFuture[0])
        );
        allDone.join();

        closeExecutorService(executorService);

        long duration = System.nanoTime() - startTime;
        log.info(ids.size() + "Documents processed for approval in {} milliseconds", duration / 1_000_000.0);

        return futures.stream().map(CompletableFuture::join).toList();

    }

    @Override
    public List<DocumentFilteredResponse> search(DocumentSearchFilter filter,
                                                 Integer page,
                                                 Integer pageSize,
                                                 String sortingProperty,
                                                 String sortingOrder) {

        documentSearchFilterValidator.validate(filter);

        String query = "SELECT NEW documents.core.data.dto.response.DocumentFilteredResponse(d.id, d.updated, d.status, d.author, d.name) FROM Document d";
        List<String> filterList = new ArrayList<>();
        Map<String, Object> params = new HashMap<>();

        if (!CollectionUtils.isEmpty(filter.statuses())) {
            filterList.add("d.status IN :statuses");
            params.put("statuses", filter.statuses().stream().map(Enum::name).toList());
        }
        if (filter.author() != null && !filter.author().isBlank()) {
            filterList.add("(LOWER(d.author) LIKE LOWER('" + filter.author() + "%')) ");
        }
        if (filter.timePeriod() != null && !filter.timePeriod().isBlank()) {
            String[] dates = filter.timePeriod().split("-");
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");
            LocalDateTime date1 = LocalDate.parse(dates[0], formatter).atStartOfDay();
            LocalDateTime date2 = LocalDate.parse(dates[1], formatter).atTime(23, 59, 59);
            String period = "d.updated BETWEEN :date1 AND :date2";
            params.put("date1", date1);
            params.put("date2", date2);
            filterList.add(period);
        }
        String filters = String.join(" AND ", filterList);
        if (!filters.isBlank()) {
            query = query + " WHERE " + filters;
        }
        Query q = entityManager.createQuery(query, DocumentFilteredResponse.class);
        for (Map.Entry<String, Object> entry : params.entrySet()) {
            q.setParameter(entry.getKey(), entry.getValue());
        }
        if (page != 0) {
            q.setFirstResult((page - 1) * pageSize);
        }
        q.setMaxResults(pageSize);
        return q.getResultList();
    }

    @Override
    public ConcurrentApprovalResponse approveConcurrently(ConcurrentApprovalRequest request) {

        UUID id = request.id();

        ExecutorService executorService = Executors.newFixedThreadPool(request.threads());
        AtomicInteger successCount = new AtomicInteger(0);
        AtomicInteger failureCount = new AtomicInteger(0);
        List<CompletableFuture<Void>> futures = new ArrayList<>();

        for (int i = 0; i < request.threads(); i++) {
            futures.add(
                    CompletableFuture.runAsync(() -> {
                        for (int attempt = 0; attempt < request.attempts(); attempt++) {
                            transactionTemplate.executeWithoutResult(status -> {

                                Document document = documentRepository
                                        .fetchDocumentForUpdate(id)
                                        .orElse(null);

                                if (document == null) {
                                    failureCount.incrementAndGet();
                                    return;
                                }

                                if (!document.getStatus().equals(DocumentStatuses.SUBMITTED)) {
                                    failureCount.incrementAndGet();
                                    return;
                                }

                                ApprovalRequest approvalRequest = new ApprovalRequest(id, "TEST");

                                ApprovalResponse approvalResponse = approvalRegistryApiClient.post()
                                        .uri("/approval/approve")
                                        .contentType(MediaType.APPLICATION_JSON)
                                        .body(approvalRequest)
                                        .retrieve()
                                        .body(ApprovalResponse.class);

                                if (approvalResponse != null
                                        && approvalResponse.status().equals(ApprovalStatuses.APPROVED)) {

                                    document.setStatus(DocumentStatuses.APPROVED);

                                    documentEventService.recordEvent(
                                            new DocumentEventRequest(
                                                    document,
                                                    EventActions.APPROVE,
                                                    "TEST",
                                                    "TEST"
                                            )
                                    );

                                    documentRepository.save(document);
                                    successCount.incrementAndGet();
                                } else {
                                    failureCount.incrementAndGet();
                                }
                            });
                        }
                    }, executorService)
            );
        }

        CompletableFuture<Void> allDone = CompletableFuture.allOf(
                futures.toArray(new CompletableFuture[0])
        );
        allDone.join();

        closeExecutorService(executorService);

        return new ConcurrentApprovalResponse(
                successCount.get(),
                failureCount.get(),
                documentRepository.findById(id).orElseThrow(() -> new NotFoundException("Document not found")).getStatus());

    }


    private void closeExecutorService(ExecutorService executorService) {

        executorService.shutdown();

        try {
            if (!executorService.awaitTermination(10, TimeUnit.MINUTES)) {
                executorService.shutdownNow();
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new RuntimeException(e);
        }
    }

    private DocumentSubmissionResponse validateDocumentForSubmission(Document document, UUID id) {
        if (Objects.isNull(document)) {
            return new DocumentSubmissionResponse(id, "No document found with ID:" + id);
        }
        if (!document.getStatus().equals(DocumentStatuses.DRAFT)) {
            return new DocumentSubmissionResponse(id, "Unsupported operation for Document: " + id);
        }
        return null;
    }

    private DocumentApprovalResponse validateDocumentForApproval(Document document, UUID id) {
        if (Objects.isNull(document)) {
            return new DocumentApprovalResponse(id, "No document found with ID:" + id);
        }
        if (!document.getStatus().equals(DocumentStatuses.SUBMITTED)) {
            return new DocumentApprovalResponse(id, "Unsupported operation for Document: " + id);
        }
        return null;
    }
}
