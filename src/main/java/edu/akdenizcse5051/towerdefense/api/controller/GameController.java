package edu.akdenizcse5051.towerdefense.api.controller;

import edu.akdenizcse5051.towerdefense.api.GameService;
import edu.akdenizcse5051.towerdefense.api.dto.InitResponse;
import edu.akdenizcse5051.towerdefense.api.dto.SnapshotResponse;
import edu.akdenizcse5051.towerdefense.api.dto.TickRequest;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/game")
@Tag(name = "Game", description = "Start, observe and advance the game")
public class GameController {

    private final GameService service;

    public GameController(GameService service) {
        this.service = service;
    }

    @PostMapping("/init")
    @Operation(summary = "Start or reset the game",
            description = "Resets everything and returns the map, starting gold and wave count.")
    public InitResponse init() {
        return service.init();
    }

    @GetMapping("/info")
    @Operation(summary = "Map and headline numbers (read-only)",
            description = "Same format as init, but never resets the game.")
    public InitResponse info() {
        return service.info();
    }

    @GetMapping("/state")
    @Operation(summary = "Current snapshot (read-only)",
            description = "Does not advance time; useful for monitors.")
    public SnapshotResponse state() {
        return SnapshotResponse.from(service.state());
    }

    @PostMapping("/tick")
    @Operation(summary = "Advance the simulation",
            description = "Moves enemies, applies status effects, fires towers and spawns "
                    + "the active wave. Frozen once the game is won or lost.")
    @ApiResponse(responseCode = "400", description = "deltaTime missing or not positive")
    public SnapshotResponse tick(@Valid @RequestBody TickRequest request) {
        return SnapshotResponse.from(service.tick(request.deltaTime()));
    }
}
