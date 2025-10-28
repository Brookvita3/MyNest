package software.project.apartment.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authorization.AuthorizationDeniedException;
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

    @ExceptionHandler({AuthException.class, AuthorizationDeniedException.class})
    public ResponseEntity<ResponseObject> handleAuthException(AuthException ex) {
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(
                ResponseObject.builder()
                        .message(ex.getMessage())
                        .data("Unauthorized")
                        .build()
        );
    }

    @ExceptionHandler(DataNotFound.class)
    public ResponseEntity<ResponseObject> handleRoomNotFoundException(DataNotFound ex) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(
                ResponseObject.builder()
                        .message(ex.getMessage())
                        .data("data not found")
                        .build()
        );
    }

    @ExceptionHandler(InvalidRequest.class)
    public ResponseEntity<ResponseObject> handleInvalidRequest(InvalidRequest ex) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(
                ResponseObject.builder()
                        .message(ex.getMessage())
                        .data("invalid request")
                        .build()
        );
    }
}
