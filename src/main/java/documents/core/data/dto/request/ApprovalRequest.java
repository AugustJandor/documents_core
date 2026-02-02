package documents.core.data.dto.request;

import java.util.UUID;

public record ApprovalRequest(
        UUID documentExternalId,
        String commentary
) {
}
