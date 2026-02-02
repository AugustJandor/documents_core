package documents.core.util.validation;


import documents.core.data.dto.request.DocumentDraftRequest;
import documents.core.util.exception.ValidationException;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Component
public class DocumentDraftRequestValidator extends AbstractValidator<DocumentDraftRequest> {

    @Override
    protected List<String> collectViolations(DocumentDraftRequest request) {
        if (Objects.isNull(request)) {
            throw new ValidationException("Request is null");
        }
        List<String> violations = new ArrayList<>();
        if (request.author() == null || request.author().isBlank()){
            violations.add("Author name is not provided");
        } else if (request.author().length()>128) {
            violations.add("Author name is longer than 128 characters");
        }
        if (request.name() == null || request.name().isBlank()){
            violations.add("Document name is not provided");
        } else if (request.name().length()>128) {
            violations.add("Document name is longer than 128 characters");
        }
        return violations;
    }

    @Override
    protected List<String> collectViolationsForList(List<DocumentDraftRequest> objects) {
        return List.of();
    }
}
