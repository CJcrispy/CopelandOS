package com.copelandos.common.exception;



import com.copelandos.auth.exception.AccountLockedException;

import com.copelandos.auth.exception.InvalidCredentialsException;

import com.copelandos.auth.exception.InvalidTokenException;

import com.copelandos.auth.exception.LoginRateLimitExceededException;

import com.copelandos.auth.exception.PasswordChangeRequiredException;

import com.copelandos.common.dto.ErrorResponse;

import jakarta.servlet.http.HttpServletRequest;

import jakarta.validation.ConstraintViolationException;

import org.slf4j.Logger;

import org.slf4j.LoggerFactory;

import org.springframework.http.HttpStatus;

import org.springframework.http.ResponseEntity;

import org.springframework.security.access.AccessDeniedException;

import org.springframework.security.core.AuthenticationException;

import org.springframework.validation.FieldError;

import org.springframework.web.bind.MethodArgumentNotValidException;

import org.springframework.web.bind.annotation.ExceptionHandler;

import org.springframework.web.bind.annotation.RestControllerAdvice;

import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;



import java.time.Instant;

import java.util.LinkedHashMap;

import java.util.Map;



@RestControllerAdvice

public class GlobalExceptionHandler {



    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    private static final String FORBIDDEN_MESSAGE = "Insufficient permissions";

    private static final String AUTHENTICATION_FAILED_MESSAGE = "Authentication failed";

    private static final String ACCOUNT_LOCKED_MESSAGE = "Account is temporarily locked";

    private static final String UNEXPECTED_ERROR_MESSAGE = "An unexpected error occurred";



    @ExceptionHandler(AccessDeniedException.class)

    public ResponseEntity<ErrorResponse> handleAccessDenied(

            AccessDeniedException ex,

            HttpServletRequest request

    ) {

        log.warn("event=access_denied path={} detail={}", request.getRequestURI(), ex.getMessage());

        return buildResponse(HttpStatus.FORBIDDEN, "Forbidden", FORBIDDEN_MESSAGE, request, null);

    }



    @ExceptionHandler(AuthenticationException.class)

    public ResponseEntity<ErrorResponse> handleAuthentication(

            AuthenticationException ex,

            HttpServletRequest request

    ) {

        log.warn("event=authentication_error path={} detail={}", request.getRequestURI(), ex.getMessage());

        return buildResponse(HttpStatus.UNAUTHORIZED, "Unauthorized", AUTHENTICATION_FAILED_MESSAGE, request, null);

    }



    @ExceptionHandler(InvalidCredentialsException.class)

    public ResponseEntity<ErrorResponse> handleInvalidCredentials(

            InvalidCredentialsException ex,

            HttpServletRequest request

    ) {

        log.warn("event=invalid_credentials path={}", request.getRequestURI());

        return buildResponse(HttpStatus.UNAUTHORIZED, "Unauthorized", ex.getMessage(), request, null);

    }



    @ExceptionHandler(InvalidTokenException.class)

    public ResponseEntity<ErrorResponse> handleInvalidToken(

            InvalidTokenException ex,

            HttpServletRequest request

    ) {

        log.warn("event=invalid_token path={} detail={}", request.getRequestURI(), ex.getMessage());

        return buildResponse(HttpStatus.UNAUTHORIZED, "Unauthorized", ex.getMessage(), request, null);

    }



    @ExceptionHandler(AccountLockedException.class)

    public ResponseEntity<ErrorResponse> handleAccountLocked(

            AccountLockedException ex,

            HttpServletRequest request

    ) {

        log.warn("event=account_locked path={} detail={}", request.getRequestURI(), ex.getMessage());

        return buildResponse(HttpStatus.LOCKED, "Locked", ACCOUNT_LOCKED_MESSAGE, request, null);

    }



    @ExceptionHandler(LoginRateLimitExceededException.class)

    public ResponseEntity<ErrorResponse> handleLoginRateLimit(

            LoginRateLimitExceededException ex,

            HttpServletRequest request

    ) {

        log.warn("event=login_rate_limit_exceeded path={} ip={}", request.getRequestURI(), request.getRemoteAddr());

        return buildResponse(HttpStatus.TOO_MANY_REQUESTS, "Too Many Requests", ex.getMessage(), request, null);

    }



    @ExceptionHandler(PasswordChangeRequiredException.class)

    public ResponseEntity<ErrorResponse> handlePasswordChangeRequired(

            PasswordChangeRequiredException ex,

            HttpServletRequest request

    ) {

        log.warn("event=password_change_required path={}", request.getRequestURI());

        return buildResponse(HttpStatus.FORBIDDEN, "Forbidden", ex.getMessage(), request, null);

    }



    @ExceptionHandler(IllegalArgumentException.class)

    public ResponseEntity<ErrorResponse> handleIllegalArgument(

            IllegalArgumentException ex,

            HttpServletRequest request

    ) {

        log.warn("event=bad_request path={} detail={}", request.getRequestURI(), ex.getMessage());

        return buildResponse(HttpStatus.BAD_REQUEST, "Bad Request", ex.getMessage(), request, null);

    }



    @ExceptionHandler(ResourceNotFoundException.class)

    public ResponseEntity<ErrorResponse> handleResourceNotFound(

            ResourceNotFoundException ex,

            HttpServletRequest request

    ) {

        log.warn("event=not_found path={} detail={}", request.getRequestURI(), ex.getMessage());

        return buildResponse(HttpStatus.NOT_FOUND, "Not Found", ex.getMessage(), request, null);

    }



    @ExceptionHandler(ConstraintViolationException.class)

    public ResponseEntity<ErrorResponse> handleConstraintViolation(

            ConstraintViolationException ex,

            HttpServletRequest request

    ) {

        Map<String, String> fieldErrors = new LinkedHashMap<>();

        ex.getConstraintViolations().forEach(violation ->

                fieldErrors.put(violation.getPropertyPath().toString(), violation.getMessage()));



        log.warn("event=validation_error path={} fields={}", request.getRequestURI(), fieldErrors);

        return buildResponse(

                HttpStatus.BAD_REQUEST,

                "Bad Request",

                "Validation failed",

                request,

                fieldErrors

        );

    }



    @ExceptionHandler(MethodArgumentNotValidException.class)

    public ResponseEntity<ErrorResponse> handleValidation(

            MethodArgumentNotValidException ex,

            HttpServletRequest request

    ) {

        Map<String, String> fieldErrors = new LinkedHashMap<>();

        for (FieldError fieldError : ex.getBindingResult().getFieldErrors()) {

            fieldErrors.put(fieldError.getField(), fieldError.getDefaultMessage());

        }



        log.warn("event=validation_error path={} fields={}", request.getRequestURI(), fieldErrors);

        return buildResponse(

                HttpStatus.BAD_REQUEST,

                "Bad Request",

                "Validation failed",

                request,

                fieldErrors

        );

    }



    @ExceptionHandler(MethodArgumentTypeMismatchException.class)

    public ResponseEntity<ErrorResponse> handleTypeMismatch(

            MethodArgumentTypeMismatchException ex,

            HttpServletRequest request

    ) {

        String message = resolveTypeMismatchMessage(ex);

        log.warn(

                "event=type_mismatch path={} parameter={} value={} detail={}",

                request.getRequestURI(),

                ex.getName(),

                ex.getValue(),

                message

        );

        return buildResponse(HttpStatus.BAD_REQUEST, "Bad Request", message, request, null);

    }



    @ExceptionHandler(Exception.class)

    public ResponseEntity<ErrorResponse> handleGeneric(Exception ex, HttpServletRequest request) {

        log.error(

                "event=unhandled_exception path={} exceptionType={} message={}",

                request.getRequestURI(),

                ex.getClass().getName(),

                ex.getMessage(),

                ex

        );

        return buildResponse(

                HttpStatus.INTERNAL_SERVER_ERROR,

                "Internal Server Error",

                UNEXPECTED_ERROR_MESSAGE,

                request,

                null

        );

    }



    private ResponseEntity<ErrorResponse> buildResponse(

            HttpStatus status,

            String error,

            String message,

            HttpServletRequest request,

            Map<String, String> fieldErrors

    ) {

        ErrorResponse body = new ErrorResponse(

                Instant.now(),

                status.value(),

                error,

                message,

                request.getRequestURI(),

                fieldErrors

        );

        return ResponseEntity.status(status).body(body);

    }

    private static String resolveTypeMismatchMessage(MethodArgumentTypeMismatchException ex) {

        if (ex.getRequiredType() == java.util.UUID.class) {

            return "Invalid UUID format";

        }

        return "Invalid value for parameter '" + ex.getName() + "'";

    }

}


