package com.example.planazum.exception;

import jakarta.servlet.http.HttpServletRequest;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.context.MessageSourceResolvable;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ProblemDetail;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.HandlerMethodValidationException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import java.net.URI;
import java.time.Instant;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);
    private static final String PROBLEM_BASE_URI = "/problems/";


    private ProblemDetail buildProblem(
            HttpStatusCode status,
            String title,
            String detail,
            String type,
            HttpServletRequest request) {

        ProblemDetail problem = ProblemDetail.forStatusAndDetail(status, detail);

        problem.setTitle(title);
        problem.setType(URI.create(PROBLEM_BASE_URI + type));
        problem.setInstance(URI.create(request.getRequestURI()));
        problem.setProperty("timestamp", Instant.now());

        return problem;
    }

    // =====================================================
    // 1. ERRORES DE VALIDACIÓN (@Valid)
    // =====================================================

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ProblemDetail handleValidationExceptions(
            MethodArgumentNotValidException ex,
            HttpServletRequest request) {

        Map<String, List<String>> errors =
                ex.getBindingResult()
                        .getFieldErrors()
                        .stream()
                        .collect(Collectors.groupingBy(
                                error -> error.getField(),
                                Collectors.mapping(
                                        error -> error.getDefaultMessage() != null
                                                ? error.getDefaultMessage()
                                                : "Valor inválido",
                                        Collectors.toList()
                                )
                        ));

        ProblemDetail problem = buildProblem(
                HttpStatus.BAD_REQUEST,
                "Error de validación",
                "La petición contiene campos inválidos",
                "validation-error",
                request
        );

        problem.setProperty("errors", errors);

        return problem;
    }

    // =====================================================
    // 2. VALIDACIÓN DE PARÁMETROS DE MÉTODOS
    // =====================================================

    @ExceptionHandler(HandlerMethodValidationException.class)
    public ProblemDetail handleHandlerMethodValidation(
            HandlerMethodValidationException ex,
            HttpServletRequest request) {

        if (ex.isForReturnValue()) {
            log.error("Error de validación en el valor de retorno", ex);

            return buildProblem(
                    HttpStatus.INTERNAL_SERVER_ERROR,
                    "Error interno",
                    "Ha ocurrido un error inesperado",
                    "internal-server-error",
                    request
            );
        }

        Map<String, List<String>> errors = new LinkedHashMap<>();

        ex.getParameterValidationResults().forEach(result -> {
            String parameterName = result.getMethodParameter().getParameterName();
            if (parameterName == null) {
                parameterName = "parameter-"
                        + result.getMethodParameter().getParameterIndex();
            }
            List<String> messages = result.getResolvableErrors()
                    .stream()
                    .map(MessageSourceResolvable::getDefaultMessage)
                    .map(message -> message != null ? message : "Valor inválido")
                    .toList();

            errors.computeIfAbsent(parameterName, key -> new ArrayList<>())
                    .addAll(messages);
        });

        List<String> crossParameterErrors =
                ex.getCrossParameterValidationResults()
                        .stream()
                        .map(MessageSourceResolvable::getDefaultMessage)
                        .map(message -> message != null ? message : "Parámetros inválidos")
                        .toList();

        if (!crossParameterErrors.isEmpty()) {
            errors.put("parameters", crossParameterErrors);
        }

        ProblemDetail problem = buildProblem(
                HttpStatus.BAD_REQUEST,
                "Error de validación",
                "Uno o varios parámetros de la petición no son válidos",
                "validation-error",
                request
        );

        problem.setProperty("errors", errors);

        return problem;
    }

    // =====================================================
    // 3. RECURSO NO ENCONTRADO
    // =====================================================

    @ExceptionHandler(ResourceNotFoundException.class)
    public ProblemDetail notFound(
            ResourceNotFoundException ex,
            HttpServletRequest request) {

        return buildProblem(
                HttpStatus.NOT_FOUND,
                "Recurso no encontrado",
                ex.getMessage(),
                "resource-not-found",
                request
        );
    }

    // =====================================================
    // 4. ARGUMENTO INVÁLIDO
    // =====================================================

    @ExceptionHandler(IllegalArgumentException.class)
    public ProblemDetail badRequest(
            IllegalArgumentException ex,
            HttpServletRequest request) {

        return buildProblem(
                HttpStatus.BAD_REQUEST,
                "Argumento inválido",
                ex.getMessage() != null
                        ? ex.getMessage()
                        : "Uno de los argumentos proporcionados no es válido",
                "invalid-argument",
                request
        );
    }

    // =====================================================
    // 5. RESPONSE STATUS EXCEPTION
    // =====================================================

    @ExceptionHandler(ResponseStatusException.class)
    public ProblemDetail handleResponseStatusException(
            ResponseStatusException ex,
            HttpServletRequest request) {

        HttpStatusCode status = ex.getStatusCode();

        HttpStatus resolvedStatus = HttpStatus.resolve(status.value());

        String title = resolvedStatus != null
                ? resolvedStatus.getReasonPhrase()
                : "Error HTTP";

        String detail = status.is5xxServerError()
                ? "Ha ocurrido un error interno"
                : ex.getReason() != null
                ? ex.getReason()
                : title;

        return buildProblem(
                status,
                title,
                detail,
                "http-error",
                request
        );
    }


    // =====================================================
    // 6. VIOLACIÓN DE INTEGRIDAD DE DATOS
    // =====================================================

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ProblemDetail handleDataIntegrityViolationException(
            DataIntegrityViolationException ex,
            HttpServletRequest request) {

        log.warn("Violación de integridad de datos", ex);

        return buildProblem(
                HttpStatus.CONFLICT,
                "Conflicto de datos",
                "La operación no puede completarse debido a un conflicto con la integridad de los datos",
                "data-integrity-conflict",
                request
        );
    }

    // =====================================================
    // 7. AUTENTICACIÓN INCORRECTA
    // =====================================================

    @ExceptionHandler(AuthenticationException.class)
    public ProblemDetail handleAuthenticationException(
            AuthenticationException ex,
            HttpServletRequest request) {

        return buildProblem(
                HttpStatus.UNAUTHORIZED,
                "No autenticado",
                "No se han proporcionado credenciales válidas",
                "authentication-error",
                request
        );
    }

    // =====================================================
    // 8. ACCESO NO AUTORIZADO
    // =====================================================

    @ExceptionHandler(AccessDeniedException.class)
    public ProblemDetail handleAccessDeniedException(
            AccessDeniedException ex,
            HttpServletRequest request) {

        return buildProblem(
                HttpStatus.FORBIDDEN,
                "Acceso denegado",
                "No tienes permisos para acceder a este recurso",
                "access-denied",
                request
        );
    }

    // =====================================================
    // 9. RUTA O RECURSO HTTP INEXISTENTE
    // =====================================================

    @ExceptionHandler(NoResourceFoundException.class)
    public ProblemDetail handleNoResourceFoundException(
            NoResourceFoundException ex,
            HttpServletRequest request) {

        return buildProblem(
                HttpStatus.NOT_FOUND,
                "Recurso no encontrado",
                "La ruta a la que intentas acceder no existe",
                "endpoint-not-found",
                request
        );
    }

    // =====================================================
    // 10. TIPO DE PARÁMETRO INCORRECTO
    // =====================================================

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ProblemDetail handleMethodArgumentTypeMismatchException(
            MethodArgumentTypeMismatchException ex,
            HttpServletRequest request) {

        return buildProblem(
                HttpStatus.BAD_REQUEST,
                "Parámetro inválido",
                "El valor '%s' no es válido para el parámetro '%s'"
                        .formatted(ex.getValue(), ex.getName()),
                "argument-type-mismatch",
                request
        );
    }

    // =====================================================
    // 11. JSON INVÁLIDO O CUERPO DE PETICIÓN ILEGIBLE
    // =====================================================

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ProblemDetail handleHttpMessageNotReadable(
            HttpMessageNotReadableException ex,
            HttpServletRequest request) {

        return buildProblem(
                HttpStatus.BAD_REQUEST,
                "Petición inválida",
                "El cuerpo de la petición no es un JSON válido o contiene valores con formato incorrecto",
                "invalid-request-body",
                request
        );
    }

    // =====================================================
    // 12. FALTA UN REQUEST PARAM OBLIGATORIO
    // =====================================================

    @ExceptionHandler(MissingServletRequestParameterException.class)
    public ProblemDetail handleMissingParam(
            MissingServletRequestParameterException ex,
            HttpServletRequest request) {

        return buildProblem(
                HttpStatus.BAD_REQUEST,
                "Parámetro obligatorio",
                "Falta el parámetro obligatorio '%s'"
                        .formatted(ex.getParameterName()),
                "missing-request-parameter",
                request
        );
    }

    // =====================================================
    // 13. ERROR INTERNO NO CONTROLADO
    // =====================================================

    @ExceptionHandler(Exception.class)
    public ProblemDetail handleGenericException(
            Exception ex,
            HttpServletRequest request) {

        log.error(
                "Error interno no controlado en {} {}",
                request.getMethod(),
                request.getRequestURI(),
                ex
        );

        return buildProblem(
                HttpStatus.INTERNAL_SERVER_ERROR,
                "Error interno",
                "Ha ocurrido un error inesperado",
                "internal-server-error",
                request
        );
    }
}