package documents.core.service.implementation;

import documents.core.data.dto.request.DocumentEventRequest;
import documents.core.data.dto.response.DocumentEventResponse;
import documents.core.data.repository.DocumentEventRepository;
import documents.core.service.DocumentEventService;
import documents.core.util.mapping.DocumentEventMapper;
import org.springframework.stereotype.Service;

@Service
public class DocumentEventServiceImpl implements DocumentEventService {

    private final DocumentEventRepository documentEventRepository;
    private final DocumentEventMapper documentEventMapper;

    public DocumentEventServiceImpl(DocumentEventRepository documentEventRepository,
                                    DocumentEventMapper documentEventMapper) {
        this.documentEventRepository = documentEventRepository;
        this.documentEventMapper = documentEventMapper;
    }

    @Override
    public DocumentEventResponse recordEvent(DocumentEventRequest request) {
        return documentEventMapper.toResponse(documentEventRepository.save(documentEventMapper.requestToEvent(request)));

    }
}
