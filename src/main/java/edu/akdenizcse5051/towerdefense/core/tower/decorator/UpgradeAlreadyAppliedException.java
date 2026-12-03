package edu.akdenizcse5051.towerdefense.core.tower.decorator;

public class UpgradeAlreadyAppliedException extends RuntimeException {

    public UpgradeAlreadyAppliedException(String towerId, UpgradeType upgrade) {
        super("Tower " + towerId + " already has " + upgrade);
    }
}
