package edu.akdenizcse5051.towerdefense.cli;

/** A failed API call; status 0 means the server could not be reached. */
public class ApiException extends RuntimeException {

    private final int status;

    public ApiException(int status, String message) {
        super(message);
        this.status = status;
    }

    public int status() {
        return status;
    }
}
