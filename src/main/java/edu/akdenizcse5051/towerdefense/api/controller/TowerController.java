package edu.akdenizcse5051.towerdefense.api.controller;

import edu.akdenizcse5051.towerdefense.api.GameService;
import edu.akdenizcse5051.towerdefense.api.dto.BuildTowerRequest;
import edu.akdenizcse5051.towerdefense.api.dto.SnapshotResponse;
import edu.akdenizcse5051.towerdefense.api.dto.StrategyRequest;
import edu.akdenizcse5051.towerdefense.api.dto.UpgradeRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/towers")
public class TowerController {

    private final GameService service;

    public TowerController(GameService service) {
        this.service = service;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public SnapshotResponse build(@Valid @RequestBody BuildTowerRequest request) {
        return SnapshotResponse.from(
                service.buildTower(request.type(), request.x(), request.y()));
    }

    @PostMapping("/{towerId}/upgrade")
    public SnapshotResponse upgrade(@PathVariable String towerId,
                                    @Valid @RequestBody UpgradeRequest request) {
        return SnapshotResponse.from(service.upgradeTower(towerId, request.upgradeType()));
    }

    @PutMapping("/{towerId}/strategy")
    public SnapshotResponse changeStrategy(@PathVariable String towerId,
                                           @Valid @RequestBody StrategyRequest request) {
        return SnapshotResponse.from(service.changeStrategy(towerId, request.strategy()));
    }
}
