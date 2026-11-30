package com.manideep.claims.shared.web;

import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingRequestHeaderException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.nio.file.AccessDeniedException;
import java.util.LinkedHashMap;
import java.util.Map;


@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    // 400: invalid fields in the request body
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ProblemDetail validation(MethodArgumentNotValidException ex) {
        Map<String, String> errors = new LinkedHashMap<>();
        ex.getBindingResult().getFieldErrors().forEach(e -> errors.put(e.getField(), e.getDefaultMessage()));
        ProblemDetail pd = problem(HttpStatus.BAD_REQUEST, "Validation failed", "Some fields are invalid");
        pd.setProperty("errors", errors);
        return pd;
    }
    private ProblemDetail problem(HttpStatus status, String title, String detail) {
        ProblemDetail pd = ProblemDetail.forStatusAndDetail(status, detail);
        pd.setTitle(title);
        return pd;
    }

    // 400: a required header is missing (e.g. Idempotency-Key)
    @ExceptionHandler(MissingRequestHeaderException.class)
    public ProblemDetail missingHeader(MissingRequestHeaderException ex) {
        return problem(HttpStatus.BAD_REQUEST, "Missing header", ex.getHeaderName() + " header is required");
    }

    // 400: bad input caught in our own code
    @ExceptionHandler(IllegalArgumentException.class)
    public ProblemDetail badArgument(IllegalArgumentException ex) {
        return problem(HttpStatus.BAD_REQUEST, "Bad request", ex.getMessage());
    }

    // 401: wrong email or password
    @ExceptionHandler(BadCredentialsException.class)
    public ProblemDetail badCredentials(BadCredentialsException ex) {
        return problem(HttpStatus.UNAUTHORIZED, "Login failed", "Email or password is incorrect");
    }

    // 403: logged in, but not allowed
    @ExceptionHandler(AccessDeniedException.class)
    public ProblemDetail accessDenied(AccessDeniedException ex) {
        return problem(HttpStatus.FORBIDDEN, "Not allowed", ex.getMessage());
    }

    // 404
    @ExceptionHandler(ClaimNotFoundException.class)
    public ProblemDetail notFound(ClaimNotFoundException ex) {
        return problem(HttpStatus.NOT_FOUND, "Not found", ex.getMessage());
    }

    // 409: conflicts with the claim's current state
    @ExceptionHandler(InvalidClaimStateException.class)
    public ProblemDetail invalidState(InvalidClaimStateException ex) {
        return problem(HttpStatus.CONFLICT, "Claim state conflict", ex.getMessage());
    }

    // 409: @Version detected two updates at the same moment
    @ExceptionHandler(ObjectOptimisticLockingFailureException.class)
    public ProblemDetail optimisticLock(ObjectOptimisticLockingFailureException ex) {
        return problem(HttpStatus.CONFLICT, "Concurrent update",
                "This claim was just updated by someone else. Please refresh and try again.");
    }

    // 409: a UNIQUE constraint fired (e.g. two identical submits at once)
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ProblemDetail duplicate(DataIntegrityViolationException ex) {
        log.warn("Data integrity violation: {}", ex.getMostSpecificCause().getMessage());
        return problem(HttpStatus.CONFLICT, "Duplicate request",
                "This request was already processed. Refresh to see the result.");
    }

    // 422: valid format, but breaks a business rule
    @ExceptionHandler(InvalidPolicyException.class)
    public ProblemDetail invalidPolicy(InvalidPolicyException ex) {
        return problem(HttpStatus.UNPROCESSABLE_ENTITY, "Invalid policy", ex.getMessage());
    }
}
