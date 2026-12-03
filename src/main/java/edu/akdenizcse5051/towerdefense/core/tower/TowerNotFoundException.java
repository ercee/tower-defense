package edu.akdenizcse5051.towerdefense.core.tower;

public class TowerNotFoundException extends RuntimeException {

    public TowerNotFoundException(String towerId) {
        super("Tower not found: " + towerId);
    }
}
