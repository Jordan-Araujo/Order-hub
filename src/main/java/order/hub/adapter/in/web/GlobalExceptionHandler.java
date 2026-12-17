package order.hub.adapter.in.web;

import order.hub.domain.exception.InvalidOrderStateException;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.net.URI;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(InvalidOrderStateException.class)
    public ProblemDetail InvalidOrderStateException(String current, String target) {
        ProblemDetail pd = ProblemDetail.forStatus(409);
        pd.setTitle("Status invalid");
        pd.setDetail("Cannot " + target + ": order is already " + current);
        pd.setInstance(URI.create("create-order"));
        return pd;
    }
}
