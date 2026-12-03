package edu.akdenizcse5051.towerdefense.api.dto;

import edu.akdenizcse5051.towerdefense.core.tower.TowerType;
import jakarta.validation.constraints.NotNull;

public record BuildTowerRequest(@NotNull TowerType type,
                                @NotNull Integer x,
                                @NotNull Integer y) {
}
