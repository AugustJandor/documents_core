package documents.core.util.validation;

import documents.core.util.exception.ValidationException;
import org.springframework.util.CollectionUtils;

import java.util.List;

public abstract class AbstractValidator<T> {

    public void validate(T object) {
        throwErrors(collectViolations(object));
    }

    public void validateList(List<T> objects) {
        throwErrors(collectViolationsForList(objects));
    }

    private void throwErrors(List<String> violations) {
        if (!CollectionUtils.isEmpty(violations)) {
            String errors = String.join("\n", violations);
            throw new ValidationException(errors);
        }
    }

    protected abstract List<String> collectViolations(T object);

    protected abstract List<String> collectViolationsForList(List<T> objects);

}
