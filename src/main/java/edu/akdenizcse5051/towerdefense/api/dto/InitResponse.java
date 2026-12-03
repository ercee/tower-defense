package edu.akdenizcse5051.towerdefense.api.dto;

import java.util.List;

public record InitResponse(int gridWidth,
                           int gridHeight,
                           List<PointDto> waypoints,
                           int gold,
                           int baseHealth,
                           int currentWave,
                           int totalWaves,
                           String gameState) {
}
