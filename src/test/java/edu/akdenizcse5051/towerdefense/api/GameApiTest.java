package edu.akdenizcse5051.towerdefense.api;

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

/** Contract tests for the six endpoints, against the real wired application. */
@SpringBootTest
@AutoConfigureMockMvc
class GameApiTest {

    @Autowired
    private MockMvc mvc;

    @BeforeEach
    void resetGame() throws Exception {
        mvc.perform(post("/api/game/init")).andExpect(status().isOk());
    }

    private ResultActions postJson(String url, String body) throws Exception {
        return mvc.perform(post(url).contentType(MediaType.APPLICATION_JSON).content(body));
    }

    private ResultActions putJson(String url, String body) throws Exception {
        return mvc.perform(put(url).contentType(MediaType.APPLICATION_JSON).content(body));
    }

    private void buildArcher(int x, int y) throws Exception {
        postJson("/api/towers",
                "{\"type\":\"ARCHER\",\"x\":" + x + ",\"y\":" + y + "}")
                .andExpect(status().isCreated());
    }

    @Test
    void initReturnsMapAndStartingState() throws Exception {
        mvc.perform(post("/api/game/init"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.gridWidth").value(12))
                .andExpect(jsonPath("$.gridHeight").value(8))
                .andExpect(jsonPath("$.waypoints", hasSize(6)))
                .andExpect(jsonPath("$.waypoints[0].x").value(0))
                .andExpect(jsonPath("$.waypoints[0].y").value(3))
                .andExpect(jsonPath("$.gold").value(200))
                .andExpect(jsonPath("$.baseHealth").value(10))
                .andExpect(jsonPath("$.currentWave").value(0))
                .andExpect(jsonPath("$.totalWaves").value(5))
                .andExpect(jsonPath("$.gameState").value("PREPARATION"));
    }

    @Test
    void tickReturnsTheSnapshotShape() throws Exception {
        postJson("/api/game/tick", "{\"deltaTime\":0.1}")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.towers", hasSize(0)))
                .andExpect(jsonPath("$.enemies", hasSize(0)))
                .andExpect(jsonPath("$.projectiles", hasSize(0)))
                .andExpect(jsonPath("$.gold").value(200))
                .andExpect(jsonPath("$.baseHealth").value(10))
                .andExpect(jsonPath("$.waveNumber").value(0))
                .andExpect(jsonPath("$.gameState").value("PREPARATION"));
    }

    @Test
    void stateIsReadOnlyAndReflectsTheCurrentGame() throws Exception {
        buildArcher(0, 0);
        mvc.perform(post("/api/waves/next")).andExpect(status().isOk());

        mvc.perform(get("/api/game/state"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.towers", hasSize(1)))
                .andExpect(jsonPath("$.enemies", hasSize(0)))
                .andExpect(jsonPath("$.projectiles", hasSize(0)))
                .andExpect(jsonPath("$.gold").value(150))
                .andExpect(jsonPath("$.waveNumber").value(1))
                .andExpect(jsonPath("$.gameState").value("WAVE_ACTIVE"));

        // Reading twice must not advance time: no enemy spawns without a tick.
        mvc.perform(get("/api/game/state"))
                .andExpect(jsonPath("$.enemies", hasSize(0)));
    }

    @Test
    void infoReturnsTheMapWithoutResettingTheGame() throws Exception {
        buildArcher(0, 0);

        mvc.perform(get("/api/game/info"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.gridWidth").value(12))
                .andExpect(jsonPath("$.waypoints", hasSize(6)))
                .andExpect(jsonPath("$.totalWaves").value(5))
                .andExpect(jsonPath("$.gold").value(150));

        mvc.perform(get("/api/game/state"))
                .andExpect(jsonPath("$.towers", hasSize(1)));
    }

    @Test
    void openApiDocumentDescribesEveryEndpoint() throws Exception {
        mvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.info.title").value("Tower Defense Engine API"))
                .andExpect(jsonPath("$.paths['/api/game/init'].post").exists())
                .andExpect(jsonPath("$.paths['/api/game/info'].get").exists())
                .andExpect(jsonPath("$.paths['/api/game/state'].get").exists())
                .andExpect(jsonPath("$.paths['/api/game/tick'].post").exists())
                .andExpect(jsonPath("$.paths['/api/waves/next'].post").exists())
                .andExpect(jsonPath("$.paths['/api/towers'].post.responses['409']").exists())
                .andExpect(jsonPath("$.paths['/api/towers/{towerId}/upgrade'].post").exists())
                .andExpect(jsonPath("$.paths['/api/towers/{towerId}/strategy'].put").exists());
    }

    @Test
    void swaggerUiIsServed() throws Exception {
        mvc.perform(get("/swagger-ui.html")).andExpect(status().is3xxRedirection());
        mvc.perform(get("/swagger-ui/index.html")).andExpect(status().isOk());
    }

    @Test
    void tickRejectsNonPositiveOrMissingDelta() throws Exception {
        postJson("/api/game/tick", "{\"deltaTime\":0}").andExpect(status().isBadRequest());
        postJson("/api/game/tick", "{\"deltaTime\":-1}").andExpect(status().isBadRequest());
        postJson("/api/game/tick", "{}").andExpect(status().isBadRequest());
    }

    @Test
    void nextWaveActivatesTheWaveAndTickSpawnsEnemies() throws Exception {
        mvc.perform(post("/api/waves/next"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.gameState").value("WAVE_ACTIVE"))
                .andExpect(jsonPath("$.waveNumber").value(1));

        postJson("/api/game/tick", "{\"deltaTime\":0.1}")
                .andExpect(jsonPath("$.enemies", hasSize(1)))
                .andExpect(jsonPath("$.enemies[0].type").value("GOBLIN"))
                .andExpect(jsonPath("$.enemies[0].state").value("NORMAL"));
    }

    @Test
    void secondNextWaveWhileActiveIsAConflict() throws Exception {
        mvc.perform(post("/api/waves/next")).andExpect(status().isOk());

        mvc.perform(post("/api/waves/next"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.error").exists());
    }

    @Test
    void buildTowerChargesGoldAndReturnsTheTower() throws Exception {
        postJson("/api/towers", "{\"type\":\"ARCHER\",\"x\":0,\"y\":0}")
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.gold").value(150))
                .andExpect(jsonPath("$.towers", hasSize(1)))
                .andExpect(jsonPath("$.towers[0].id").value("tower-1"))
                .andExpect(jsonPath("$.towers[0].type").value("ARCHER"))
                .andExpect(jsonPath("$.towers[0].strategy").value("NEAREST"));
    }

    @Test
    void buildTowerRejectsBadPlacementsAndBadInput() throws Exception {
        postJson("/api/towers", "{\"type\":\"ARCHER\",\"x\":1,\"y\":3}")
                .andExpect(status().isBadRequest());
        postJson("/api/towers", "{\"type\":\"ARCHER\",\"x\":12,\"y\":0}")
                .andExpect(status().isBadRequest());
        postJson("/api/towers", "{\"type\":\"LASER\",\"x\":0,\"y\":0}")
                .andExpect(status().isBadRequest());
        postJson("/api/towers", "{\"type\":\"ARCHER\",\"x\":0}")
                .andExpect(status().isBadRequest());
    }

    @Test
    void buildTowerConflictsOnOccupiedCellOrLowGold() throws Exception {
        buildArcher(0, 0);
        postJson("/api/towers", "{\"type\":\"ARCHER\",\"x\":0,\"y\":0}")
                .andExpect(status().isConflict());

        postJson("/api/towers", "{\"type\":\"CANNON\",\"x\":1,\"y\":0}")
                .andExpect(status().isCreated());
        postJson("/api/towers", "{\"type\":\"CANNON\",\"x\":2,\"y\":0}")
                .andExpect(status().isConflict());
    }

    @Test
    void upgradeWrapsTheTower() throws Exception {
        buildArcher(0, 0);

        postJson("/api/towers/tower-1/upgrade", "{\"upgradeType\":\"RANGE_BOOST\"}")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.towers[0].upgrades[0]").value("RANGE_BOOST"))
                .andExpect(jsonPath("$.towers[0].range").value(4.0))
                .andExpect(jsonPath("$.gold").value(110));
    }

    @Test
    void upgradeErrorsMapToTheRightStatus() throws Exception {
        buildArcher(0, 0);
        postJson("/api/towers/tower-1/upgrade", "{\"upgradeType\":\"RANGE_BOOST\"}");

        postJson("/api/towers/tower-1/upgrade", "{\"upgradeType\":\"RANGE_BOOST\"}")
                .andExpect(status().isConflict());
        postJson("/api/towers/nope/upgrade", "{\"upgradeType\":\"DOUBLE_SHOT\"}")
                .andExpect(status().isNotFound());
        postJson("/api/towers/tower-1/upgrade", "{\"upgradeType\":\"LASER\"}")
                .andExpect(status().isBadRequest());
    }

    @Test
    void strategyCanBeChanged() throws Exception {
        buildArcher(0, 0);

        putJson("/api/towers/tower-1/strategy", "{\"strategy\":\"LOWEST_HP\"}")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.towers[0].strategy").value("LOWEST_HP"));
    }

    @Test
    void strategyErrorsMapToTheRightStatus() throws Exception {
        putJson("/api/towers/nope/strategy", "{\"strategy\":\"FASTEST\"}")
                .andExpect(status().isNotFound());
        buildArcher(0, 0);
        putJson("/api/towers/tower-1/strategy", "{\"strategy\":\"RANDOM\"}")
                .andExpect(status().isBadRequest());
    }

    @Test
    void initResetsTheGame() throws Exception {
        buildArcher(0, 0);

        mvc.perform(post("/api/game/init")).andExpect(status().isOk());

        postJson("/api/game/tick", "{\"deltaTime\":0.1}")
                .andExpect(jsonPath("$.towers", hasSize(0)))
                .andExpect(jsonPath("$.gold").value(200));
    }
}
