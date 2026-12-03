package edu.akdenizcse5051.towerdefense.core.game.state;

/** Thrown when an action is not allowed in the current game state. */
public class IllegalGameStateException extends RuntimeException {

    public IllegalGameStateException(String message) {
        super(message);
    }
}
