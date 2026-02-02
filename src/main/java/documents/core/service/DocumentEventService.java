package documents.core.service;

import documents.core.data.dto.request.DocumentEventRequest;
import documents.core.data.dto.response.DocumentEventResponse;

public interface DocumentEventService {

    DocumentEventResponse recordEvent(DocumentEventRequest request);

}
