package documents.core.data.dto.response;


import documents.core.data.enums.DocumentStatuses;

public record ConcurrentApprovalResponse
        (Integer successfulAtempts,
         Integer failedAttempts,
         DocumentStatuses finalStatus) {
}
