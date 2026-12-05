package com.example.Project2.exception;

import com.example.Project2.config.APIResponse;
import com.example.Project2.enums.APIResponseCode;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.List;
import java.util.Objects;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(MyException.class)
    public ResponseEntity<APIResponse<Void>> myExceptionHandler(MyException ex) {
        return ResponseEntity.badRequest().body(APIResponse.error(ex));
    }

    @ExceptionHandler(DisabledException.class)
    public ResponseEntity<APIResponse<Void>> disabledHandler(DisabledException ex) {
        return ResponseEntity.status(HttpStatus.FORBIDDEN)
                .body(new APIResponse<>(null, APIResponseCode.ACCOUNT_BLOCKED));
    }

    @ExceptionHandler(BadCredentialsException.class)
    public ResponseEntity<APIResponse<Void>> badCredentialsHandler(BadCredentialsException ex) {
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(new APIResponse<>(null, APIResponseCode.INVALID_PASSWORD.getCode(), "Sai so tai khoan hoac mat khau!"));
    }

    @ExceptionHandler(AuthenticationException.class)
    public ResponseEntity<APIResponse<Void>> authExceptionHandler(AuthenticationException ex) {
        if (ex.getCause() instanceof MyException myEx) {
            return ResponseEntity.badRequest().body(APIResponse.error(myEx));
        }
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(new APIResponse<>(null, APIResponseCode.UNAUTHORIZED.getCode(), ex.getMessage()));
    }

    @ExceptionHandler(RuntimeException.class)
    public ResponseEntity<APIResponse<Void>> undefindExceptionHandler(RuntimeException ex) {
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(new APIResponse<>
                (null, APIResponseCode.INTERNAL_ERROR.getCode(), ex.getMessage()));
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<APIResponse<List>> validExceptionHandler(MethodArgumentNotValidException ex) {
        List<FieldError> errors = ex.getFieldErrors();
        List<String> ans = errors.stream()
                .map(FieldError::getDefaultMessage)
                .filter(Objects::nonNull)
                .toList();
        return ResponseEntity.badRequest().body(new APIResponse<>
                (ans, APIResponseCode.INVALID_REQUEST));
    }
}
