package aoc.core;

import aoc.Main.AocException;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;

/**
 * Downloads a day's puzzle input once and keeps it in {@code inputs/dayNN.txt}.
 *
 * <p>Personal settings come from an environment variable or, failing that, from a
 * gitignored file in the project root:
 * <ul>
 *   <li>session cookie (required): {@code AOC_SESSION} or {@code .aoc-session}</li>
 *   <li>User-Agent with your contact details (recommended by AoC):
 *       {@code AOC_USER_AGENT} or {@code .aoc-user-agent}</li>
 * </ul>
 */
public final class InputDownloader {

    private static final String SESSION_ENV = "AOC_SESSION";
    private static final String SESSION_FILE = ".aoc-session";
    private static final String USER_AGENT_ENV = "AOC_USER_AGENT";
    private static final String USER_AGENT_FILE = ".aoc-user-agent";
    private static final String DEFAULT_USER_AGENT = "advent-of-code Java input downloader";

    private final Path projectRoot;

    public InputDownloader(Path projectRoot) {
        this.projectRoot = projectRoot;
    }

    public static Path inputPath(Path projectRoot, int day) {
        return projectRoot.resolve("inputs").resolve("day%02d.txt".formatted(day));
    }

    /** Returns the input file for the day, downloading it only if it isn't cached yet. */
    public Path ensureInput(int day) {
        Path target = inputPath(projectRoot, day);
        if (Files.exists(target)) {
            System.out.println("Input: " + projectRoot.relativize(target) + " (cached)");
            return target;
        }

        String body = download(day);
        try {
            Files.createDirectories(target.getParent());
            Files.writeString(target, body);
        } catch (IOException e) {
            throw new AocException("Could not write " + target, e);
        }
        System.out.println("Input: " + projectRoot.relativize(target) + " (downloaded)");
        return target;
    }

    private String download(int day) {
        URI uri = URI.create("https://adventofcode.com/%d/day/%d/input".formatted(AocCalendar.YEAR, day));
        String userAgent = readSetting(USER_AGENT_ENV, USER_AGENT_FILE);
        if (userAgent == null) {
            System.out.println("Hint: set " + USER_AGENT_ENV + " or " + USER_AGENT_FILE
                    + " to your repo URL and email, as AoC asks automated tools to do.");
            userAgent = DEFAULT_USER_AGENT;
        }

        HttpRequest request = HttpRequest.newBuilder(uri)
                .header("Cookie", "session=" + requireSession())
                .header("User-Agent", userAgent)
                .timeout(Duration.ofSeconds(20))
                .GET()
                .build();

        try (HttpClient client = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(10)).build()) {
            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
            return switch (response.statusCode()) {
                case 200 -> response.body();
                case 400, 401, 403, 500 -> throw new AocException(
                        "AoC rejected the session cookie (HTTP " + response.statusCode()
                                + "). It may have expired: copy a fresh one from your browser.");
                case 404 -> throw new AocException("Input for day " + day + " not found (HTTP 404). Is it unlocked?");
                default -> throw new AocException("Unexpected HTTP " + response.statusCode() + " from " + uri);
            };
        } catch (IOException e) {
            throw new AocException("Could not download " + uri + ": " + e.getMessage(), e);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new AocException("Download interrupted", e);
        }
    }

    private String requireSession() {
        String session = readSetting(SESSION_ENV, SESSION_FILE);
        if (session == null) {
            throw new AocException("No session cookie. Set " + SESSION_ENV + " or put it in " + SESSION_FILE
                    + " (browser dev tools > Cookies > adventofcode.com > 'session').");
        }
        return session;
    }

    /** The environment variable if set, else the first line of the file in the project root, else null. */
    private String readSetting(String envName, String fileName) {
        String fromEnv = System.getenv(envName);
        if (fromEnv != null && !fromEnv.isBlank()) {
            return fromEnv.trim();
        }
        Path file = projectRoot.resolve(fileName);
        if (!Files.exists(file)) {
            return null;
        }
        try {
            String fromFile = Files.readString(file).strip();
            return fromFile.isEmpty() ? null : fromFile.lines().findFirst().orElseThrow().strip();
        } catch (IOException e) {
            throw new AocException("Could not read " + file, e);
        }
    }
}
