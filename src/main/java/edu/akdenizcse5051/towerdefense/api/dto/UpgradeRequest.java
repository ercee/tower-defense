package edu.akdenizcse5051.towerdefense.api.dto;

import edu.akdenizcse5051.towerdefense.core.tower.decorator.UpgradeType;
import jakarta.validation.constraints.NotNull;

public record UpgradeRequest(@NotNull UpgradeType upgradeType) {
}
