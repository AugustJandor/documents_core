package documents.core.data.dto.response;

import com.fasterxml.jackson.annotation.JsonFormat;
import documents.core.data.enums.DocumentStatuses;


import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public record DocumentResponse
        (UUID id,
         DocumentStatuses status,
         @JsonFormat(pattern = "dd-MM-yyyy HH:mm:ss:SSSSS")
         LocalDateTime updateTime,
         String author,
         String name,
         List<DocumentEventResponse> history){
}
