package documents.core.util.mapping;


import documents.core.data.dto.request.DocumentEventRequest;
import documents.core.data.dto.response.DocumentEventResponse;
import documents.core.data.entity.data.DocumentEvent;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class DocumentEventMapper {

    public DocumentEventResponse toResponse(DocumentEvent event){
        return new DocumentEventResponse(
                event.getCreated(),
                event.getPerformedBy(),
                event.getAction()
        );
    }

    public List<DocumentEventResponse> toResponseList(List<DocumentEvent> events){
        return events.stream().map(this::toResponse).toList();
    }

    public DocumentEvent requestToEvent(DocumentEventRequest request){
        DocumentEvent documentEvent = new DocumentEvent();
        documentEvent.setDocument(request.document());
        documentEvent.setAction(request.action());
        documentEvent.setPerformedBy(request.performedBy());
        documentEvent.setCommentary(request.commentary());
        return documentEvent;

    }


}
