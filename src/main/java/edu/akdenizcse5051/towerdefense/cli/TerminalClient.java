package edu.akdenizcse5051.towerdefense.cli;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import java.io.IOException;
import java.util.List;
import java.util.Scanner;

/** Simple text UI: type commands, see the board. Talks to the running API server. */
public final class TerminalClient {

    private static final String CLEAR_SCREEN = "\033[H\033[2J";
    private static final List<String> TOWERS = List.of("ARCHER", "CANNON", "ICE");
    private static final List<String> UPGRADES =
            List.of("POISON_ARROW", "DOUBLE_SHOT", "RANGE_BOOST");
    private static final List<String> STRATEGIES = List.of("NEAREST", "LOWEST_HP", "FASTEST");
    private static final double STEP_SECONDS = 0.1;
    private static final long STEP_MILLIS = 100;
    private static final long WATCH_MILLIS = 500;
    private static final String HELP = """
            Commands:
              b <A|C|I> <x> <y>   build Archer / Cannon / Ice tower
              u <tower> <P|D|R>   upgrade: Poison arrow / Double shot / Range boost
              s <tower> <N|L|F>   strategy: Nearest / Lowest hp / Fastest
              w                   start the next wave
              t [seconds]         advance time (default 0.1)
              r [seconds]         run in real time (default 10), stops when the wave ends
              m [seconds]         monitor the live game (read-only); until Enter unless a time is given
              i                   start a new game
              h                   this help       q   quit
            <tower> is an id like tower-1, or just the number 1.
            Map: '>' start, 'X' base, '.' path, A/C/I towers, g/a/B enemies.
            """;

    private final GameClient client;
    private JsonNode init;
    private JsonNode snapshot;
    private Scanner input;

    private TerminalClient(GameClient client) {
        this.client = client;
    }

    /** Usage: [--watch] [serverUrl]. With --watch the client only monitors, forever. */
    public static void main(String[] args) {
        List<String> params = List.of(args);
        String url = params.stream()
                .filter(a -> !a.startsWith("--"))
                .findFirst()
                .orElse("http://localhost:8080");
        TerminalClient terminal = new TerminalClient(new GameClient(url));
        if (params.contains("--watch")) {
            terminal.monitorForever();
        } else {
            terminal.run(new Scanner(System.in));
        }
    }

    /** Non-interactive and read-only: never resets or changes the game; stop with Ctrl-C. */
    private void monitorForever() {
        while (true) {
            try {
                if (init == null) {
                    init = client.info();
                }
                snapshot = client.state();
                System.out.print(CLEAR_SCREEN + BoardRenderer.render(init, snapshot));
                System.out.println("[monitoring - Ctrl-C to quit]");
            } catch (ApiException e) {
                System.out.print(CLEAR_SCREEN);
                System.out.println("Waiting for the server: " + e.getMessage());
            }
            pause(WATCH_MILLIS);
        }
    }

    private void run(Scanner in) {
        input = in;
        try {
            newGame();
        } catch (ApiException e) {
            System.out.println(e.getMessage());
            return;
        }
        draw();
        boolean running = true;
        while (running) {
            System.out.print("> ");
            if (!in.hasNextLine()) {
                break;
            }
            String line = in.nextLine().trim();
            if (!line.isEmpty()) {
                running = execute(line.split("\\s+"));
            }
        }
    }

    private boolean execute(String[] args) {
        try {
            switch (args[0].toLowerCase()) {
                case "q" -> {
                    return false;
                }
                case "h" -> System.out.print(HELP);
                case "b" -> {
                    snapshot = client.buildTower(resolve(arg(args, 1), TOWERS),
                            integer(arg(args, 2)), integer(arg(args, 3)));
                    draw();
                }
                case "u" -> {
                    snapshot = client.upgradeTower(towerId(arg(args, 1)),
                            resolve(arg(args, 2), UPGRADES));
                    draw();
                }
                case "s" -> {
                    snapshot = client.changeStrategy(towerId(arg(args, 1)),
                            resolve(arg(args, 2), STRATEGIES));
                    draw();
                }
                case "w" -> {
                    snapshot = client.nextWave();
                    draw();
                }
                case "t" -> {
                    snapshot = client.tick(seconds(args, STEP_SECONDS));
                    draw();
                }
                case "r" -> runRealTime(seconds(args, 10));
                case "m" -> watch(args.length < 2
                        ? Double.POSITIVE_INFINITY : seconds(args, 0));
                case "i" -> {
                    newGame();
                    draw();
                }
                default -> System.out.println("Unknown command. Type h for help.");
            }
        } catch (ApiException | IllegalArgumentException e) {
            System.out.println("! " + e.getMessage());
        }
        return true;
    }

    private void newGame() {
        init = client.init();
        ObjectNode empty = new ObjectMapper().createObjectNode();
        empty.putArray("towers");
        empty.putArray("enemies");
        empty.set("gold", init.get("gold"));
        empty.set("baseHealth", init.get("baseHealth"));
        empty.set("waveNumber", init.get("currentWave"));
        empty.set("gameState", init.get("gameState"));
        snapshot = empty;
    }

    private void runRealTime(double seconds) {
        boolean waveWasActive = "WAVE_ACTIVE".equals(state());
        int steps = (int) Math.round(seconds / STEP_SECONDS);
        for (int i = 1; i <= steps; i++) {
            snapshot = client.tick(STEP_SECONDS);
            if (i % 5 == 0) {
                draw();
            }
            if (isFinished(waveWasActive)) {
                break;
            }
            pause(STEP_MILLIS);
        }
        draw();
    }

    /** Polls the read-only state endpoint; time only moves if someone else ticks. */
    private void watch(double seconds) {
        long deadline = Double.isInfinite(seconds)
                ? Long.MAX_VALUE
                : System.currentTimeMillis() + (long) (seconds * 1000);
        while (System.currentTimeMillis() < deadline && !enterPressed()) {
            snapshot = client.state();
            draw();
            System.out.println("[monitoring, press Enter to stop]");
            pause(WATCH_MILLIS);
        }
        draw();
    }

    private boolean enterPressed() {
        try {
            if (System.in.available() > 0) {
                input.nextLine();
                return true;
            }
        } catch (IOException e) {
            return true;
        }
        return false;
    }

    private boolean isFinished(boolean waveWasActive) {
        String state = state();
        return state.equals("VICTORY") || state.equals("GAME_OVER")
                || (waveWasActive && state.equals("PREPARATION"));
    }

    private String state() {
        return snapshot.get("gameState").asText();
    }

    private void pause(long millis) {
        try {
            Thread.sleep(millis);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    private void draw() {
        System.out.print(CLEAR_SCREEN + BoardRenderer.render(init, snapshot));
        System.out.println("(h = help)");
    }

    private static String arg(String[] args, int index) {
        if (index >= args.length) {
            throw new IllegalArgumentException("Missing argument. Type h for help.");
        }
        return args[index];
    }

    private static int integer(String text) {
        try {
            return Integer.parseInt(text);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("'" + text + "' is not a whole number");
        }
    }

    private static double seconds(String[] args, double fallback) {
        if (args.length < 2) {
            return fallback;
        }
        try {
            return Double.parseDouble(args[1]);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("'" + args[1] + "' is not a number");
        }
    }

    private static String towerId(String text) {
        return text.matches("\\d+") ? "tower-" + text : text;
    }

    /** Accepts a full name or any unambiguous prefix, case-insensitive. */
    static String resolve(String text, List<String> options) {
        String upper = text.toUpperCase();
        return options.stream()
                .filter(option -> option.startsWith(upper))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException(
                        "Unknown value '" + text + "', use one of " + options));
    }
}
