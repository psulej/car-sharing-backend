package psulej.dev.carsharing.common.error;

import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
@Slf4j
public class ApplicationExceptionHandler {

    @ExceptionHandler(ApplicationException.class)
    ResponseEntity<ErrorDetails> handleApplicationException(ApplicationException applicationException) {
        log.warn("ApplicationException occurred: {}", applicationException.getMessage());
        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(new ErrorDetails(HttpStatus.BAD_REQUEST.value(), applicationException.getCode().name(), applicationException.getMessage(), applicationException.getParams()));
    }

}