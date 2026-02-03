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
public class ApproveWorker {

    @Value("${configuration.workers.approve.batch-size}")
    private int approveBatchSize;

    @Value("${configuration.workers.approve.initiator}")
    private String workerInitiator;

    @Value("${configuration.workers.approve.commentary}")
    private String workerCommentary;

    private final DocumentService documentService;
    private final DocumentRepository documentRepository;

    public ApproveWorker(DocumentService documentService,
                         DocumentRepository documentRepository) {
        this.documentService = documentService;
        this.documentRepository = documentRepository;
    }

//    @Scheduled(fixedDelayString = "${configuration.workers.approve.task-interval}")
    public void backGroundApprove() {
        List<UUID> idsBatch;
        int offset = 0;
        do {
            idsBatch = documentRepository.fetchForApprove(PageRequest.of(offset / approveBatchSize, approveBatchSize));
            documentService.approve(idsBatch,workerInitiator,workerCommentary);
            offset += approveBatchSize;
            log.info(offset + "documents sent for approval by Approve worker");
        } while (!idsBatch.isEmpty());
    }
}
