package edu.akdenizcse5051.towerdefense.api.error;

import edu.akdenizcse5051.towerdefense.api.dto.ErrorResponse;
import edu.akdenizcse5051.towerdefense.core.engine.InsufficientGoldException;
import edu.akdenizcse5051.towerdefense.core.engine.PositionOccupiedException;
import edu.akdenizcse5051.towerdefense.core.game.state.IllegalGameStateException;
import edu.akdenizcse5051.towerdefense.core.model.InvalidPlacementException;
import edu.akdenizcse5051.towerdefense.core.tower.TowerNotFoundException;
import edu.akdenizcse5051.towerdefense.core.tower.decorator.UpgradeAlreadyAppliedException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/** Maps domain failures to HTTP: 400 bad input, 404 unknown tower, 409 rule conflict. */
@RestControllerAdvice
public class ApiExceptionHandler {

    @ExceptionHandler(TowerNotFoundException.class)
    ResponseEntity<ErrorResponse> notFound(RuntimeException e) {
        return respond(HttpStatus.NOT_FOUND, e.getMessage());
    }

    @ExceptionHandler({IllegalGameStateException.class, InsufficientGoldException.class,
            PositionOccupiedException.class, UpgradeAlreadyAppliedException.class})
    ResponseEntity<ErrorResponse> conflict(RuntimeException e) {
        return respond(HttpStatus.CONFLICT, e.getMessage());
    }

    @ExceptionHandler({InvalidPlacementException.class, IllegalArgumentException.class})
    ResponseEntity<ErrorResponse> badRequest(RuntimeException e) {
        return respond(HttpStatus.BAD_REQUEST, e.getMessage());
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    ResponseEntity<ErrorResponse> invalidBody(MethodArgumentNotValidException e) {
        String detail = e.getBindingResult().getFieldErrors().stream()
                .map(f -> f.getField() + " " + f.getDefaultMessage())
                .sorted()
                .reduce((a, b) -> a + "; " + b)
                .orElse("invalid request");
        return respond(HttpStatus.BAD_REQUEST, detail);
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    ResponseEntity<ErrorResponse> unreadable() {
        return respond(HttpStatus.BAD_REQUEST, "Malformed request body or unknown value");
    }

    private ResponseEntity<ErrorResponse> respond(HttpStatus status, String message) {
        return ResponseEntity.status(status).body(new ErrorResponse(message));
    }
}
