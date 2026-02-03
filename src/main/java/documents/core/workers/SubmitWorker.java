package documents.core.workers;

import documents.core.service.DocumentService;
import documents.core.data.repository.DocumentRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.PageRequest;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.UUID;

@Component
@Slf4j
public class SubmitWorker {

    @Value("${configuration.workers.submit.batch-size}")
    private int submitBatchSize;

    @Value("${configuration.workers.submit.initiator}")
    private String workerInitiator;

    @Value("${configuration.workers.submit.commentary}")
    private String workerCommentary;

    private final DocumentService documentService;
    private final DocumentRepository documentRepository;

    public SubmitWorker(DocumentService documentService,
                        DocumentRepository documentRepository) {
        this.documentService = documentService;
        this.documentRepository = documentRepository;
    }

//    @Scheduled(fixedDelayString = "${configuration.workers.submit.task-interval}")
    public void backgroundSubmit() {
        List<UUID> idsBatch;
        int offset = 0;
        do {
            idsBatch = documentRepository.fetchForSubmit(PageRequest.of(offset / submitBatchSize, submitBatchSize));
            documentService.submit(idsBatch, workerInitiator, workerCommentary);
            offset += submitBatchSize;
            log.info(offset + "documents submitted by Submit worker");
        } while (!idsBatch.isEmpty());
    }
}
