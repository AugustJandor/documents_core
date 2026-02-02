package documents.core.data.dto.request;

import java.util.UUID;

public record ConcurrentApprovalRequest
        (UUID id,
         int threads,
         int attempts){
}
