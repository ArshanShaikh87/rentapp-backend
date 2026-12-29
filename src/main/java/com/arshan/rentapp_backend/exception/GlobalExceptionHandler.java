package com.arshan.rentapp_backend.exception;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.ErrorResponse;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/**
 * Every error leaves the API as a short plain-text sentence meant for the end user.
 * Technical details are logged on the server and never sent to the client.
 *
 * NOTE: this package has its own BadCredentialsException (used for "wrong current password").
 * Spring Security's class with the same name is therefore always written with its full package.
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    private static ResponseEntity<String> error(HttpStatusCode status, String message) {
        return ResponseEntity.status(status).body(message);
    }

    // ---------- Login / authentication ----------

    // Wrong login ID or password (thrown by authenticationManager.authenticate)
    @ExceptionHandler(org.springframework.security.authentication.BadCredentialsException.class)
    public ResponseEntity<String> loginBadCredentials() {
        return error(HttpStatus.UNAUTHORIZED, "Incorrect login ID or password.");
    }

    // Deactivated tenant / owner
    @ExceptionHandler(DisabledException.class)
    public ResponseEntity<String> accountDisabled() {
        return error(HttpStatus.FORBIDDEN,
                "Your account is deactivated. Please contact your property owner.");
    }

    // Any other authentication problem
    @ExceptionHandler(AuthenticationException.class)
    public ResponseEntity<String> authenticationFailed() {
        return error(HttpStatus.UNAUTHORIZED, "Please log in to continue.");
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<String> accessDenied() {
        return error(HttpStatus.FORBIDDEN, "You don't have permission to do this.");
    }

    // Wrong current password on "change password" (our own exception class)
    @ExceptionHandler(BadCredentialsException.class)
    public ResponseEntity<String> wrongCurrentPassword(BadCredentialsException ex) {
        return error(HttpStatus.UNAUTHORIZED, ex.getMessage());
    }

    // ---------- Bad requests ----------

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<String> validationFailed(MethodArgumentNotValidException ex) {
        String message = ex.getBindingResult()
                .getFieldErrors()
                .stream()
                .map(fieldError -> fieldError.getDefaultMessage())
                .filter(text -> text != null)
                .findFirst()
                .orElse("Invalid request data");

        return error(HttpStatus.BAD_REQUEST, message);
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<String> unreadableBody() {
        return error(HttpStatus.BAD_REQUEST,
                "The request could not be read. Please check the data and try again.");
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<String> illegalArgument(IllegalArgumentException ex) {
        return error(HttpStatus.BAD_REQUEST, ex.getMessage());
    }

    // ---------- Not found / conflicts ----------

    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<String> resourceNotFound(ResourceNotFoundException ex) {
        return error(HttpStatus.NOT_FOUND, ex.getMessage());
    }

    @ExceptionHandler(TenantNotFoundException.class)
    public ResponseEntity<String> tenantNotFound(TenantNotFoundException ex) {
        return error(HttpStatus.NOT_FOUND, ex.getMessage());
    }

    @ExceptionHandler(ConflictException.class)
    public ResponseEntity<String> conflict(ConflictException ex) {
        return error(HttpStatus.CONFLICT, ex.getMessage());
    }

    @ExceptionHandler(EmailAlreadyRegisterException.class)
    public ResponseEntity<String> emailAlreadyRegistered(EmailAlreadyRegisterException ex) {
        return error(HttpStatus.CONFLICT, ex.getMessage());
    }

    // Real database constraint failure (Spring's class). The SQL text stays in the log only.
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<String> dataIntegrity(DataIntegrityViolationException ex) {
        log.warn("Data integrity violation", ex);
        return error(HttpStatus.CONFLICT,
                "This record already exists or is linked to other data.");
    }

    // ---------- Everything else ----------

    @ExceptionHandler(Exception.class)
    public ResponseEntity<String> unexpected(Exception ex) {
        // Spring MVC's own errors (404 no such URL, 405 wrong method, 415 wrong content type...)
        if (ex instanceof ErrorResponse errorResponse) {
            HttpStatusCode status = errorResponse.getStatusCode();
            if (status.is4xxClientError()) {
                return error(status, "The request could not be processed. Please check the details and try again.");
            }
        }

        log.error("Unexpected error", ex);
        return error(HttpStatus.INTERNAL_SERVER_ERROR,
                "Something went wrong on our side. Please try again in a moment.");
    }

    @ExceptionHandler(TenancyAlreadyOccupiedException.class)
    public ResponseEntity<String> tenancyAlreadyOccupiedException(TenancyAlreadyOccupiedException ex) {
        return error(HttpStatus.CONFLICT, ex.getMessage());
    }

    @ExceptionHandler(TenantAlreadyHasActiveTenancyException.class)
    public ResponseEntity<String> tenantAlreadyHasActiveTenancyException(
            TenantAlreadyHasActiveTenancyException ex){
        return error(HttpStatus.CONFLICT, ex.getMessage());
    }

    @ExceptionHandler(org.springframework.web.method.annotation.MethodArgumentTypeMismatchException.class)
    public ResponseEntity<String> typeMismatch() {
        return error(HttpStatus.BAD_REQUEST, "Invalid value in the request.");
    }
}