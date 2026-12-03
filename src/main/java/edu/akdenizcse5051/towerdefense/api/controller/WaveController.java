package edu.akdenizcse5051.towerdefense.api.controller;

import edu.akdenizcse5051.towerdefense.api.GameService;
import edu.akdenizcse5051.towerdefense.api.dto.SnapshotResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/waves")
@Tag(name = "Waves", description = "Wave control")
public class WaveController {

    private final GameService service;

    public WaveController(GameService service) {
        this.service = service;
    }

    @PostMapping("/next")
    @Operation(summary = "Start the next wave",
            description = "Moves the game to WAVE_ACTIVE; enemies appear on the following ticks.")
    @ApiResponse(responseCode = "409",
            description = "A wave is already active, or the game is over")
    public SnapshotResponse next() {
        return SnapshotResponse.from(service.startNextWave());
    }
}
