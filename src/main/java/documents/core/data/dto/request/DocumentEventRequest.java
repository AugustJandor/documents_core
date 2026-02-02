package documents.core.data.dto.request;


import documents.core.data.entity.data.Document;
import documents.core.data.enums.EventActions;

public record DocumentEventRequest(
        Document document,
        EventActions action,
        String performedBy,
        String commentary
) {
}
