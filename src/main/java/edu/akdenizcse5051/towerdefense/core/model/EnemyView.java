package edu.akdenizcse5051.towerdefense.core.model;

/** Read-only enemy data exposed to clients. */
public record EnemyView(String id, String type, String state, String color,
                        double x, double y, double hp, double maxHp) {
}
