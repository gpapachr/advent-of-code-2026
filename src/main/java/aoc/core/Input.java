package aoc.core;

import aoc.Main.AocException;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.List;
import java.util.regex.Pattern;

/**
 * Puzzle input with the usual parsing helpers. Trailing newlines are removed;
 * everything else is kept exactly as given.
 */
public final class Input {

    private static final Pattern NUMBER = Pattern.compile("-?\\d+");
    private static final Pattern BLANK_LINE = Pattern.compile("\\R\\s*\\R");

    private final String raw;

    private Input(String raw) {
        this.raw = raw.replace("\r\n", "\n").stripTrailing();
    }

    /** Builds input from a string; handy in tests with text blocks. */
    public static Input of(String text) {
        return new Input(text);
    }

    public static Input fromFile(Path file) {
        try {
            return new Input(Files.readString(file));
        } catch (IOException e) {
            throw new AocException("Could not read input " + file, e);
        }
    }

    /** The whole input as one string. */
    public String raw() {
        return raw;
    }

    public List<String> lines() {
        return raw.lines().toList();
    }

    /** Sections separated by blank lines, each as its own Input. */
    public List<Input> blocks() {
        return Arrays.stream(BLANK_LINE.split(raw)).map(Input::new).toList();
    }

    /** The input as a character grid, indexed {@code grid[row][col]}. */
    public char[][] grid() {
        return raw.lines().map(String::toCharArray).toArray(char[][]::new);
    }

    /** Every integer in the input, in order (negative numbers included). */
    public long[] numbers() {
        return numbers(raw);
    }

    /** The integers of each line, one array per line. */
    public List<long[]> numbersPerLine() {
        return raw.lines().map(Input::numbers).toList();
    }

    /** Every integer in a piece of text, in order (negative numbers included). */
    public static long[] numbers(String text) {
        return NUMBER.matcher(text).results().mapToLong(m -> Long.parseLong(m.group())).toArray();
    }

    @Override
    public String toString() {
        return raw;
    }
}
