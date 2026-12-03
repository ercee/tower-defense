package edu.akdenizcse5051.towerdefense.core.model;

import java.util.List;

/** Read-only tower data exposed to clients. */
public record TowerView(String id, String type, double x, double y, double range,
                        String strategy, List<String> upgrades) {

    public TowerView {
        upgrades = List.copyOf(upgrades);
    }
}
