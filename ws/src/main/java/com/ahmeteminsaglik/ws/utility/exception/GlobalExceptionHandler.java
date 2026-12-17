package com.ahmeteminsaglik.ws.utility.exception;

import com.ahmeteminsaglik.ws.utility.exception.response.TooManyLoginAttemptsException;
import com.ahmeteminsaglik.ws.utility.result.ErrorDataResult;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cache.support.NullValue;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

/**
 * Hata cevaplari burada uretilir. Ic hata mesajlari (SQL, stack trace, sinif adlari)
 * istemciye gonderilmez; sadece loglanir.
 */
@ControllerAdvice
public class GlobalExceptionHandler {
    static final String INVALID_CREDENTIALS_MSG = "Invalid username or password.";
    static final String ACCESS_DENIED_MSG = "You do not have permission to access this resource.";
    static final String BAD_REQUEST_MSG = "Invalid request.";
    static final String UNEXPECTED_MSG = "An unexpected error occurred.";

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(ApiRequestException.class)
    public ResponseEntity<ErrorDataResult<NullValue>> handleApiRequestException(ApiRequestException ex) {
        log.warn("ApiRequestException ({}): {}", ex.getHttpStatus(), ex.getMessage());
        return error(ex.getHttpStatus(), ex.getMessage());
    }

    /**
     * Yanlis kullanici adi/sifre. Mobil uygulama bu durumda 400 bekledigi icin 400 donulur;
     * mesaj, kullanicinin var olup olmadigini belli etmeyecek sekilde geneldir.
     */
    @ExceptionHandler(AuthenticationException.class)
    public ResponseEntity<ErrorDataResult<NullValue>> handleAuthenticationException(AuthenticationException ex) {
        log.warn("Authentication failed: {}", ex.getClass().getSimpleName());
        return error(HttpStatus.BAD_REQUEST, INVALID_CREDENTIALS_MSG);
    }

    @ExceptionHandler(TooManyLoginAttemptsException.class)
    public ResponseEntity<ErrorDataResult<NullValue>> handleTooManyLoginAttempts(TooManyLoginAttemptsException ex) {
        log.warn("Login blocked: too many failed attempts.");
        return error(HttpStatus.TOO_MANY_REQUESTS, ex.getMessage());
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ErrorDataResult<NullValue>> handleAccessDenied(AccessDeniedException ex) {
        return error(HttpStatus.FORBIDDEN, ACCESS_DENIED_MSG);
    }

    @ExceptionHandler({HttpMessageNotReadableException.class, MethodArgumentTypeMismatchException.class})
    public ResponseEntity<ErrorDataResult<NullValue>> handleBadRequest(Exception ex) {
        log.warn("Bad request: {}", ex.getMessage());
        return error(HttpStatus.BAD_REQUEST, BAD_REQUEST_MSG);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorDataResult<NullValue>> handleException(Exception ex) {
        log.error("Unexpected error", ex);
        return error(HttpStatus.INTERNAL_SERVER_ERROR, UNEXPECTED_MSG);
    }

    private ResponseEntity<ErrorDataResult<NullValue>> error(HttpStatus status, String message) {
        return ResponseEntity.status(status).body(new ErrorDataResult<>(message));
    }
}
