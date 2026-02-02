package documents.core.data.dto.response;

import com.fasterxml.jackson.annotation.JsonFormat;
import documents.core.data.enums.EventActions;

import java.time.LocalDateTime;

public record DocumentEventResponse
        (@JsonFormat(pattern = "dd-MM-yyyy HH:mm:ss:SSSSS")
         LocalDateTime eventTime,
         String performedBy,
         EventActions action) {
}
