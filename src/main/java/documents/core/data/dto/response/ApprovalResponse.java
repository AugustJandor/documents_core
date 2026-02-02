package documents.core.data.dto.response;



import documents.core.data.enums.ApprovalStatuses;

import java.util.UUID;

public record ApprovalResponse(
        UUID documentExternalId,
        ApprovalStatuses status
) {


}
