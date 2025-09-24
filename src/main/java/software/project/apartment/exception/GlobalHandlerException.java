package software.project.apartment.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import software.project.apartment.dto.ResponseObject;

@RestControllerAdvice
public class GlobalHandlerException {
    @ExceptionHandler(UserNotFound.class)
    public ResponseEntity<ResponseObject> handleUserNotFoundException(UserNotFound ex) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(
                ResponseObject.builder()
                        .message(ex.getMessage())
                        .data("user not found")
                        .build()
        );
    }

    @ExceptionHandler(RuntimeException.class)
    public ResponseEntity<ResponseObject> handleRuntimeException(RuntimeException ex) {
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(
                ResponseObject.builder()
                        .message(ex.getMessage())
                        .data("error in server")
                        .build()
        );
    }

    @ExceptionHandler(AuthException.class)
    public ResponseEntity<ResponseObject> handleAuthException(AuthException ex) {
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(
                ResponseObject.builder()
                        .message(ex.getMessage())
                        .data("Unauthorized")
                        .build()
        );
    }
}
