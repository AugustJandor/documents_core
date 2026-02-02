package documents.core.data.dto.request;



import documents.core.data.enums.DocumentStatuses;

import java.util.Set;

public record DocumentSearchFilter
        (Set<DocumentStatuses> statuses,
        String author,
        String timePeriod) {
}
