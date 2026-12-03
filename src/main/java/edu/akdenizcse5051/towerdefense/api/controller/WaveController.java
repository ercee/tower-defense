package edu.akdenizcse5051.towerdefense.api.controller;

import edu.akdenizcse5051.towerdefense.api.GameService;
import edu.akdenizcse5051.towerdefense.api.dto.SnapshotResponse;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/waves")
public class WaveController {

    private final GameService service;

    public WaveController(GameService service) {
        this.service = service;
    }

    @PostMapping("/next")
    public SnapshotResponse next() {
        return SnapshotResponse.from(service.startNextWave());
    }
}
