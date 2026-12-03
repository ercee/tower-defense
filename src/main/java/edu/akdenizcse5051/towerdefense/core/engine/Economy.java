package edu.akdenizcse5051.towerdefense.core.engine;

/** Tracks player gold and base health. */
public class Economy {

    private int gold;
    private int baseHealth;

    public Economy(int gold, int baseHealth) {
        this.gold = gold;
        this.baseHealth = baseHealth;
    }

    public void spend(int amount) {
        if (amount > gold) {
            throw new InsufficientGoldException(amount, gold);
        }
        gold -= amount;
    }

    public void earn(int amount) {
        gold += amount;
    }

    public void damageBase(int amount) {
        baseHealth = Math.max(0, baseHealth - amount);
    }

    public boolean isBaseDestroyed() {
        return baseHealth <= 0;
    }

    public int gold() {
        return gold;
    }

    public int baseHealth() {
        return baseHealth;
    }
}
