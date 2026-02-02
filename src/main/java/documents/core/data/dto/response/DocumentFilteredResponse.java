package documents.core.data.dto.response;

import com.fasterxml.jackson.annotation.JsonFormat;
import documents.core.data.enums.DocumentStatuses;


import java.time.LocalDateTime;
import java.util.UUID;

public record DocumentFilteredResponse
        (UUID id,
         @JsonFormat(pattern = "dd-MM-yyyy HH:mm:ss:SSSSS")
         LocalDateTime updatedTime,
         DocumentStatuses status,
         String author,
         String name) {
}
