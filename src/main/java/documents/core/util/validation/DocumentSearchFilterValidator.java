package documents.core.util.validation;

import documents.core.data.dto.request.DocumentSearchFilter;
import documents.core.data.enums.DocumentStatuses;
import documents.core.util.exception.ValidationException;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;

@Component
public class DocumentSearchFilterValidator extends AbstractValidator<DocumentSearchFilter> {

    @Override
    protected List<String> collectViolations(DocumentSearchFilter filter) {
        if (Objects.isNull(filter)) {
            throw new ValidationException("No filters provided");
        }
        List<String> violations = new ArrayList<>();
        if (!CollectionUtils.isEmpty(filter.statuses()) && Arrays.stream(DocumentStatuses.values()).noneMatch(filter.statuses()::contains)) {
            violations.add("status can be DRAFT, SUBMITTED or APPROVED");
        }
        if (filter.timePeriod() != null) {
            String[] dates = filter.timePeriod().split("-");
            try {
                DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");
                LocalDateTime date1 = LocalDate.parse(dates[0], formatter).atStartOfDay();
                LocalDateTime date2 = LocalDate.parse(dates[1], formatter).atTime(23, 59, 59);
            } catch (DateTimeParseException e) {
                violations.add("date period must be of format: dd/MM/yyyy-dd/MM/yyyy");
            }
        }
        return violations;
    }

    @Override
    protected List<String> collectViolationsForList(List<DocumentSearchFilter> objects) {
        return List.of();
    }
}
