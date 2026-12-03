package edu.akdenizcse5051.towerdefense.cli;

import com.fasterxml.jackson.databind.JsonNode;
import java.util.Arrays;

/** Draws the map and game status as plain text from the API's JSON. */
public final class BoardRenderer {

    private BoardRenderer() {
    }

    public static String render(JsonNode init, JsonNode snapshot) {
        int width = init.get("gridWidth").asInt();
        int height = init.get("gridHeight").asInt();
        char[][] grid = new char[height][width];
        for (char[] row : grid) {
            Arrays.fill(row, ' ');
        }
        drawPath(grid, init.get("waypoints"));
        for (JsonNode tower : snapshot.get("towers")) {
            put(grid, tower.get("x").asDouble(), tower.get("y").asDouble(),
                    tower.get("type").asText().charAt(0));
        }
        for (JsonNode enemy : snapshot.get("enemies")) {
            put(grid, enemy.get("x").asDouble(), enemy.get("y").asDouble(),
                    enemySymbol(enemy.get("type").asText()));
        }
        StringBuilder out = new StringBuilder();
        appendBoard(out, grid);
        appendStatus(out, init, snapshot);
        appendTowers(out, snapshot);
        appendEnemies(out, snapshot);
        return out.toString();
    }

    private static void drawPath(char[][] grid, JsonNode waypoints) {
        for (int i = 1; i < waypoints.size(); i++) {
            double x0 = waypoints.get(i - 1).get("x").asDouble();
            double y0 = waypoints.get(i - 1).get("y").asDouble();
            double x1 = waypoints.get(i).get("x").asDouble();
            double y1 = waypoints.get(i).get("y").asDouble();
            int steps = (int) Math.max(Math.abs(x1 - x0), Math.abs(y1 - y0));
            for (int s = 0; s <= steps; s++) {
                double t = steps == 0 ? 0 : (double) s / steps;
                put(grid, x0 + (x1 - x0) * t, y0 + (y1 - y0) * t, '.');
            }
        }
        JsonNode first = waypoints.get(0);
        JsonNode last = waypoints.get(waypoints.size() - 1);
        put(grid, first.get("x").asDouble(), first.get("y").asDouble(), '>');
        put(grid, last.get("x").asDouble(), last.get("y").asDouble(), 'X');
    }

    private static void put(char[][] grid, double x, double y, char symbol) {
        int col = (int) Math.round(x);
        int row = (int) Math.round(y);
        if (row >= 0 && row < grid.length && col >= 0 && col < grid[0].length) {
            grid[row][col] = symbol;
        }
    }

    private static char enemySymbol(String type) {
        return switch (type) {
            case "ARMORED" -> 'a';
            case "BOSS" -> 'B';
            default -> 'g';
        };
    }

    private static void appendBoard(StringBuilder out, char[][] grid) {
        out.append("    ");
        for (int x = 0; x < grid[0].length; x++) {
            out.append(String.format("%-2d", x % 10));
        }
        out.append('\n');
        for (int y = 0; y < grid.length; y++) {
            out.append(String.format("%2d  ", y));
            for (char cell : grid[y]) {
                out.append(cell).append(' ');
            }
            out.append('\n');
        }
    }

    private static void appendStatus(StringBuilder out, JsonNode init, JsonNode snap) {
        out.append(String.format("%nWave %d/%d | %s | Gold %d | Base HP %d%n",
                snap.get("waveNumber").asInt(), init.get("totalWaves").asInt(),
                snap.get("gameState").asText(), snap.get("gold").asInt(),
                snap.get("baseHealth").asInt()));
    }

    private static void appendTowers(StringBuilder out, JsonNode snap) {
        out.append("Towers:\n");
        for (JsonNode t : snap.get("towers")) {
            out.append(String.format("  %-8s %-7s (%d,%d) range %.1f  %-9s %s%n",
                    t.get("id").asText(), t.get("type").asText(),
                    t.get("x").asInt(), t.get("y").asInt(), t.get("range").asDouble(),
                    t.get("strategy").asText(), t.get("upgrades")));
        }
    }

    private static void appendEnemies(StringBuilder out, JsonNode snap) {
        out.append("Enemies:\n");
        for (JsonNode e : snap.get("enemies")) {
            out.append(String.format("  %-9s %-8s %-9s hp %.0f/%.0f%n",
                    e.get("id").asText(), e.get("type").asText(), e.get("state").asText(),
                    e.get("hp").asDouble(), e.get("maxHp").asDouble()));
        }
    }
}
