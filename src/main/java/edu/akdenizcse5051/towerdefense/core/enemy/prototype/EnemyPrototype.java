package edu.akdenizcse5051.towerdefense.core.enemy.prototype;

import edu.akdenizcse5051.towerdefense.core.enemy.Enemy;

/** Prototype: an enemy template that can produce scaled copies of itself. */
public interface EnemyPrototype {

    /** Fresh enemy at the path start, sharing this prototype's flyweight type. */
    Enemy cloneWith(String id, double hpMultiplier);
}
