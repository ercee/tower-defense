package edu.akdenizcse5051.towerdefense.api.dto;

import edu.akdenizcse5051.towerdefense.core.model.EnemyView;
import edu.akdenizcse5051.towerdefense.core.model.GameSnapshot;
import edu.akdenizcse5051.towerdefense.core.model.TowerView;
import java.util.List;

/** Wire format of the game state; shots are instant, so projectiles stay empty. */
public record SnapshotResponse(List<TowerView> towers,
                               List<EnemyView> enemies,
                               List<Object> projectiles,
                               int gold,
                               int baseHealth,
                               int waveNumber,
                               String gameState) {

    public static SnapshotResponse from(GameSnapshot snapshot) {
        return new SnapshotResponse(snapshot.towers(), snapshot.enemies(), List.of(),
                snapshot.gold(), snapshot.baseHealth(), snapshot.waveNumber(),
                snapshot.gameState());
    }
}
