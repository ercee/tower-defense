package edu.akdenizcse5051.towerdefense.api.dto;

import edu.akdenizcse5051.towerdefense.core.tower.strategy.StrategyType;
import jakarta.validation.constraints.NotNull;

public record StrategyRequest(@NotNull StrategyType strategy) {
}
