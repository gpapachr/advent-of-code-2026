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
 * <p>The session cookie comes from the {@code AOC_SESSION} environment variable or,
 * failing that, from the {@code .aoc-session} file in the project root. Both
 * {@code inputs/} and {@code .aoc-session} are gitignored.
 */
public final class InputDownloader {

    private static final String SESSION_ENV = "AOC_SESSION";
    private static final String SESSION_FILE = ".aoc-session";
    private static final String USER_AGENT_ENV = "AOC_USER_AGENT";
    private static final String DEFAULT_USER_AGENT = "advent-of-code-2026 personal Java input downloader";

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
        String userAgent = System.getenv().getOrDefault(USER_AGENT_ENV, DEFAULT_USER_AGENT);

        HttpRequest request = HttpRequest.newBuilder(uri)
                .header("Cookie", "session=" + readSession())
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

    private String readSession() {
        String fromEnv = System.getenv(SESSION_ENV);
        if (fromEnv != null && !fromEnv.isBlank()) {
            return fromEnv.trim();
        }
        Path file = projectRoot.resolve(SESSION_FILE);
        if (Files.exists(file)) {
            try {
                String fromFile = Files.readString(file).trim();
                if (!fromFile.isEmpty()) {
                    return fromFile;
                }
            } catch (IOException e) {
                throw new AocException("Could not read " + file, e);
            }
        }
        throw new AocException("No session cookie. Set " + SESSION_ENV + " or put it in " + SESSION_FILE
                + " (browser dev tools > Cookies > adventofcode.com > 'session').");
    }
}
