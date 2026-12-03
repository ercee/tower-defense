package edu.akdenizcse5051.towerdefense.api.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record TickRequest(@NotNull @Positive Double deltaTime) {
}
