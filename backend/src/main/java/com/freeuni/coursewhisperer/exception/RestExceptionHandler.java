package com.freeuni.coursewhisperer.exception;

import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Primary;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.servlet.resource.NoResourceFoundException;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import java.util.Arrays;

@Slf4j
@Primary
@ControllerAdvice
public class RestExceptionHandler {

    @ExceptionHandler(CourseWhispererException.class)
    protected ResponseEntity<Object> handleError(CourseWhispererException ex) {
        log.debug("CourseWhispererException: ", ex);
        return new ResponseEntity<>(new CourseWhispererExceptionSchema(ex), ex.getStatus());
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    protected ResponseEntity<Object> handleException(MethodArgumentNotValidException ex) {
        var exceptionMessage = String.join(",", ex.getAllErrors().stream()
                .map(objectError -> ((FieldError) objectError).getField() + " " + objectError.getDefaultMessage()).toList());

        return new ResponseEntity<>(new CourseWhispererExceptionSchema(HttpStatus.BAD_REQUEST,
                String.join(".", Arrays.asList(exceptionMessage.split(" |,"))),
                exceptionMessage, null), HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler({NumberFormatException.class, MethodArgumentTypeMismatchException.class, HttpMessageNotReadableException.class})
    protected ResponseEntity<Object> handleException(Object ex) {
        return new ResponseEntity<>(new CourseWhispererExceptionSchema(HttpStatus.BAD_REQUEST, "invalid.parameters",
                "Invalid parameters", null), HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(MissingServletRequestParameterException.class)
    protected ResponseEntity<Object> handleError(MissingServletRequestParameterException ex) {
        log.debug("Missing parameter exception: ", ex);
        return new ResponseEntity<>(new CourseWhispererExceptionSchema(HttpStatus.BAD_REQUEST,
                "missing.request-parameter", ex.getMessage(), null), HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(NoResourceFoundException.class)
    protected ResponseEntity<Object> handleError(NoResourceFoundException ex) {
        return new ResponseEntity<>(new CourseWhispererExceptionSchema(HttpStatus.NOT_FOUND,
                "resource.not.found", "Page not found", null), HttpStatus.NOT_FOUND);
    }

    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    protected ResponseEntity<Object> handleError(HttpRequestMethodNotSupportedException ex) {
        return new ResponseEntity<>(new CourseWhispererExceptionSchema(HttpStatus.METHOD_NOT_ALLOWED,
                "method.not.allowed", ex.getMessage(), null), HttpStatus.METHOD_NOT_ALLOWED);
    }

    // Two requests at the same moment can both pass a check in Java. Then the database constraint stops the second.
    @ExceptionHandler(DataIntegrityViolationException.class)
    protected ResponseEntity<Object> handleError(DataIntegrityViolationException ex) {
        log.warn("Constraint violation: {}", ex.getMessage());
        return new ResponseEntity<>(new CourseWhispererExceptionSchema(HttpStatus.CONFLICT,
                "conflict", "This already exists or conflicts with other data", null), HttpStatus.CONFLICT);
    }

    @ExceptionHandler(Exception.class)
    protected ResponseEntity<Object> handleError(Exception ex) {
        log.error("Exception:  ", ex);
        if (ex.getCause() != null && ex.getCause() instanceof CourseWhispererException wce) {
            return new ResponseEntity<>(new CourseWhispererExceptionSchema(wce), wce.getStatus());
        }
        return new ResponseEntity<>(new CourseWhispererExceptionSchema(ex), HttpStatus.INTERNAL_SERVER_ERROR);
    }
}
