package com.sacco.shared.error;

import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

// GlobalExceptionHandler is a translator for exception that happen while handling a request
// One place that decides what every failed request looks like to the client.
// Controllers just throw meaningful exceptions; they never build error responses.
// Extending ResponseEntityExceptionHandler keeps Spring's own handling for
// standard web problems (wrong URL gives 404, wrong method gives 405, bad JSON gives 400),
// so our catch-all below does not turn those into 500 errors by mistake.
@RestControllerAdvice
public class GlobalExceptionHandler extends ResponseEntityExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    // One problem with one field, so the frontend can show the message next to the right input.
    public record FieldViolation(String field, String message) {}

    // The client sent data that breaks our rules (for example an empty required field).
    // This is the client's mistake, not a server fault, so we tell them exactly what to fix
    // we do not log it as an error.
    @Override
    protected ResponseEntity<Object> handleMethodArgumentNotValid(
            MethodArgumentNotValidException ex,
            HttpHeaders headers,
            HttpStatusCode status,
            WebRequest request) {

        List<FieldViolation> violations =
                ex.getBindingResult().getFieldErrors().stream()
                        .map(
                                error ->
                                        new FieldViolation(
                                                error.getField(), error.getDefaultMessage()))
                        .toList();

        ProblemDetail problem =
                ProblemDetail.forStatusAndDetail(
                        HttpStatus.BAD_REQUEST, "One or more fields are invalid.");
        problem.setTitle("Validation failed");
        problem.setProperty("code", "VALIDATION_FAILED");
        problem.setProperty("fieldErrors", violations);

        return handleExceptionInternal(ex, problem, headers, status, request);
    }

    // Last line of defense for bugs we did not predict.
    // The client gets a generic message, never a stack trace or SQL,
    // because internal details help attackers and confuse users.
    // The real cause is written to the server log so we can still debug it.
    @ExceptionHandler(Exception.class)
    public ProblemDetail handleUnexpected(Exception ex) {
        log.error("Unhandled exception", ex);

        ProblemDetail problem =
                ProblemDetail.forStatusAndDetail(
                        HttpStatus.INTERNAL_SERVER_ERROR,
                        "An unexpected error occurred. Please try again later.");
        problem.setTitle("Internal server error");
        // A stable code the frontend can switch on, unlike the human-readable text.
        problem.setProperty("code", "INTERNAL_ERROR");
        return problem;
    }

    @Override
    protected ResponseEntity<Object> handleExceptionInternal(
            Exception ex,
            Object body,
            HttpHeaders headers,
            HttpStatusCode statusCode,
            WebRequest request) {

        // For Spring's own errors, "body" is null here and the parent builds the
        // ProblemDetail itself. So we let the parent run first, then adjust its result.
        ResponseEntity<Object> response =
                super.handleExceptionInternal(ex, body, headers, statusCode, request);

        if (response != null
                && response.getBody() instanceof ProblemDetail problem
                && (problem.getProperties() == null
                        || !problem.getProperties().containsKey("code"))) {
            problem.setProperty("code", codeFor(statusCode));
        }
        return response;
    }

    private static String codeFor(HttpStatusCode statusCode) {
        return statusCode instanceof HttpStatus status
                ? status.name()
                : "HTTP_" + statusCode.value();
    }
}
