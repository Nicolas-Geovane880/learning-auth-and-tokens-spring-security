package com.nicolas.spring.security.handler;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import org.springframework.web.context.request.WebRequest;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Builder @AllArgsConstructor @JsonInclude (JsonInclude.Include.NON_EMPTY) @Setter @Getter
public class ExceptionResponse {

    private int status;

    private String message;

    private String path;

    private LocalDateTime timestamp;

    private Map<String, List<String>> errors;

    public static ExceptionResponse createExceptionDetails (int status,
                                                            String message,
                                                            WebRequest request) {
        String path = request.getDescription(false).replace("uri=", "");

        return ExceptionResponse.builder()
                .status(status)
                .message(message)
                .path(path)
                .timestamp(LocalDateTime.now())
                .build();
    }

    public static ExceptionResponse createExceptionDetails (int status,
                                                            String message,
                                                            WebRequest request,
                                                            Map<String, List<String>> errors) {

        ExceptionResponse exceptionDetails = createExceptionDetails(status, message, request);

        exceptionDetails.setErrors(errors);

        return exceptionDetails;
    }
}
