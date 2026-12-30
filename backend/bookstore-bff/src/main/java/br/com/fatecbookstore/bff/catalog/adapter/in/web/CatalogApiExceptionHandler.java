package br.com.fatecbookstore.bff.catalog.adapter.in.web;

import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestClientResponseException;

@RestControllerAdvice
public class CatalogApiExceptionHandler {

    @ExceptionHandler(RestClientException.class)
    ResponseEntity<ProblemDetail> handleCatalogApiFailure(RestClientException exception) {
        HttpStatusCode upstreamStatus = exception instanceof RestClientResponseException response
                ? response.getStatusCode()
                : null;
        HttpStatusCode status = upstreamStatus != null && upstreamStatus.is4xxClientError()
                ? upstreamStatus
                : HttpStatus.BAD_GATEWAY;
        boolean rejectedRequest = status.is4xxClientError();
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(
                status,
                rejectedRequest
                        ? "The catalog API rejected the request."
                        : "The catalog API is unavailable or returned an invalid response."
        );
        problem.setTitle(rejectedRequest ? "Catalog request rejected" : "Catalog service unavailable");
        return ResponseEntity.status(status).body(problem);
    }
}
