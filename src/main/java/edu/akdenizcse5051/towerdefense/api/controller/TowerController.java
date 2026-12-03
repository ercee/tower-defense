package edu.akdenizcse5051.towerdefense.api.controller;

import edu.akdenizcse5051.towerdefense.api.GameService;
import edu.akdenizcse5051.towerdefense.api.dto.BuildTowerRequest;
import edu.akdenizcse5051.towerdefense.api.dto.SnapshotResponse;
import edu.akdenizcse5051.towerdefense.api.dto.StrategyRequest;
import edu.akdenizcse5051.towerdefense.api.dto.UpgradeRequest;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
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
@Tag(name = "Towers", description = "Build, upgrade and configure towers")
public class TowerController {

    private final GameService service;

    public TowerController(GameService service) {
        this.service = service;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Build a tower",
            description = "Charges the tower's cost. ARCHER 50, CANNON 100, ICE 75 gold.")
    @ApiResponse(responseCode = "400",
            description = "Unknown type, missing field, off the grid or on the path")
    @ApiResponse(responseCode = "409",
            description = "Cell occupied, not enough gold, or the game is over")
    public SnapshotResponse build(@Valid @RequestBody BuildTowerRequest request) {
        return SnapshotResponse.from(
                service.buildTower(request.type(), request.x(), request.y()));
    }

    @PostMapping("/{towerId}/upgrade")
    @Operation(summary = "Upgrade a tower",
            description = "Wraps the tower in a decorator. POISON_ARROW 60, DOUBLE_SHOT 80, "
                    + "RANGE_BOOST 40 gold; each once per tower.")
    @ApiResponse(responseCode = "400", description = "Unknown upgrade type")
    @ApiResponse(responseCode = "404", description = "Unknown tower id")
    @ApiResponse(responseCode = "409",
            description = "Already applied, not enough gold, or the game is over")
    public SnapshotResponse upgrade(@PathVariable String towerId,
                                    @Valid @RequestBody UpgradeRequest request) {
        return SnapshotResponse.from(service.upgradeTower(towerId, request.upgradeType()));
    }

    @PutMapping("/{towerId}/strategy")
    @Operation(summary = "Change a tower's targeting strategy",
            description = "NEAREST, LOWEST_HP or FASTEST. Free of charge.")
    @ApiResponse(responseCode = "400", description = "Unknown strategy")
    @ApiResponse(responseCode = "404", description = "Unknown tower id")
    @ApiResponse(responseCode = "409", description = "The game is over")
    public SnapshotResponse changeStrategy(@PathVariable String towerId,
                                           @Valid @RequestBody StrategyRequest request) {
        return SnapshotResponse.from(service.changeStrategy(towerId, request.strategy()));
    }
}
