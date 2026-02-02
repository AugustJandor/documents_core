package documents.core.service;

import documents.core.data.dto.request.ConcurrentApprovalRequest;
import documents.core.data.dto.request.DocumentDraftRequest;
import documents.core.data.dto.request.DocumentSearchFilter;
import documents.core.data.dto.response.*;

import java.util.List;
import java.util.UUID;

public interface DocumentService {

    DocumentResponse create(DocumentDraftRequest request);

    DocumentResponse findOne(UUID id);

    List<DocumentResponse> findAll(List<UUID> ids,
                                   Integer page,
                                   Integer pageSize,
                                   String sortingProperty,
                                   String sortingOrder);

    List<DocumentSubmissionResponse> submit(List<UUID> ids, String initiator, String commentary);

    List<DocumentApprovalResponse> approve(List<UUID> ids, String initiator, String commentary);

    List<DocumentFilteredResponse> search(DocumentSearchFilter filter,
                                          Integer page,
                                          Integer pageSize,
                                          String sortingProperty,
                                          String sortingOrder);

    ConcurrentApprovalResponse approveConcurrently(ConcurrentApprovalRequest request);


}
