package documents.core.util.exception;

import lombok.Builder;

@Builder
public record ExceptionResponse (String message, String errorCode) {

}
