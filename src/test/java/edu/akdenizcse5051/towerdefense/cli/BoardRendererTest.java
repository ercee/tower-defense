package edu.akdenizcse5051.towerdefense.cli;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.List;
import org.junit.jupiter.api.Test;

class BoardRendererTest {

    private static final ObjectMapper MAPPER = new ObjectMapper();

    private static JsonNode json(String text) throws Exception {
        return MAPPER.readTree(text);
    }

    private final String init = """
            {"gridWidth":4,"gridHeight":3,"totalWaves":5,
             "waypoints":[{"x":0,"y":1},{"x":3,"y":1}]}""";

    private final String snapshot = """
            {"towers":[{"id":"tower-1","type":"ARCHER","x":1,"y":0,"range":3.0,
                        "strategy":"NEAREST","upgrades":["RANGE_BOOST"]}],
             "enemies":[{"id":"enemy-1","type":"GOBLIN","state":"FROZEN",
                         "x":1.6,"y":1.0,"hp":12.0,"maxHp":30.0}],
             "gold":150,"baseHealth":9,"waveNumber":2,"gameState":"WAVE_ACTIVE"}""";

    @Test
    void drawsPathTowersAndEnemiesOnTheGrid() throws Exception {
        String board = BoardRenderer.render(json(init), json(snapshot));
        List<String> lines = board.lines().toList();

        assertEquals("0 A", lines.get(1).trim().replaceAll("\\s+", " "));
        assertEquals("1 > . g X", lines.get(2).trim().replaceAll("\\s+", " "));
    }

    @Test
    void showsStatusTowerAndEnemyDetails() throws Exception {
        String board = BoardRenderer.render(json(init), json(snapshot));

        assertTrue(board.contains("Wave 2/5 | WAVE_ACTIVE | Gold 150 | Base HP 9"));
        assertTrue(board.contains("tower-1"));
        assertTrue(board.contains("[\"RANGE_BOOST\"]"));
        assertTrue(board.contains("enemy-1"));
        assertTrue(board.contains("FROZEN"));
        assertTrue(board.contains("hp 12/30"));
    }

    @Test
    void resolveAcceptsPrefixesAndRejectsUnknownValues() {
        List<String> options = List.of("ARCHER", "CANNON", "ICE");

        assertEquals("ARCHER", TerminalClient.resolve("a", options));
        assertEquals("CANNON", TerminalClient.resolve("Cannon", options));
        assertEquals("ICE", TerminalClient.resolve("i", options));
        assertThrows(IllegalArgumentException.class,
                () -> TerminalClient.resolve("laser", options));
    }
}
