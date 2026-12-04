package in.eurogrip.connect.controller;

import in.eurogrip.connect.dto.ApiError;
import in.eurogrip.connect.service.DuplicateTyreSkuException;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.server.ResponseStatusException;

/**
 * Gives API failures a JSON body the frontend can show. Access and authentication failures are
 * deliberately not handled here, so Spring Security keeps answering them with 401 and 403.
 */
@RestControllerAdvice
public class ApiExceptionHandler {

    private static final Logger LOGGER = LoggerFactory.getLogger(ApiExceptionHandler.class);

    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<ApiError> status(ResponseStatusException exception) {
        if (exception.getStatusCode().is5xxServerError()) {
            LOGGER.warn("API request failed.", exception);
        }
        return ResponseEntity.status(exception.getStatusCode()).body(ApiError.of(exception.getReason()));
    }

    @ExceptionHandler(DuplicateTyreSkuException.class)
    public ResponseEntity<ApiError> duplicateSku(DuplicateTyreSkuException exception) {
        return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(new ApiError(exception.getMessage(), List.of("duplicate.sku")));
    }

    /** Error codes match the keys in the frontend message files, for example {@code NotBlank.sku}. */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiError> invalid(MethodArgumentNotValidException exception) {
        List<String> codes = exception.getBindingResult().getFieldErrors().stream()
                .map(error -> error.getCode() + "."
                        + error.getField().substring(error.getField().lastIndexOf('.') + 1))
                .distinct()
                .sorted()
                .toList();
        return ResponseEntity.badRequest().body(new ApiError("Check the details and try again.", codes));
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ApiError> unreadable() {
        return ResponseEntity.badRequest().body(ApiError.of("The request could not be read."));
    }

    @ExceptionHandler(MaxUploadSizeExceededException.class)
    public ResponseEntity<ApiError> tooLarge() {
        return ResponseEntity.status(HttpStatus.PAYLOAD_TOO_LARGE).body(ApiError.of("vault.uploadTooLarge"));
    }
}
