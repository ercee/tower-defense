package edu.akdenizcse5051.towerdefense.core.engine;

public class InsufficientGoldException extends RuntimeException {

    public InsufficientGoldException(int required, int available) {
        super("Need " + required + " gold but only " + available + " available");
    }
}
