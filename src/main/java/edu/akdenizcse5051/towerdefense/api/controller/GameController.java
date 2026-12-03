package edu.akdenizcse5051.towerdefense.api.controller;

import edu.akdenizcse5051.towerdefense.api.GameService;
import edu.akdenizcse5051.towerdefense.api.dto.InitResponse;
import edu.akdenizcse5051.towerdefense.api.dto.SnapshotResponse;
import edu.akdenizcse5051.towerdefense.api.dto.TickRequest;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/game")
public class GameController {

    private final GameService service;

    public GameController(GameService service) {
        this.service = service;
    }

    @PostMapping("/init")
    public InitResponse init() {
        return service.init();
    }

    @GetMapping("/info")
    public InitResponse info() {
        return service.info();
    }

    @GetMapping("/state")
    public SnapshotResponse state() {
        return SnapshotResponse.from(service.state());
    }

    @PostMapping("/tick")
    public SnapshotResponse tick(@Valid @RequestBody TickRequest request) {
        return SnapshotResponse.from(service.tick(request.deltaTime()));
    }
}
