package aoc.core;

import aoc.Main.AocException;

import java.time.LocalDate;
import java.time.ZoneId;
import java.time.ZonedDateTime;

/** Event year, number of days, and when each puzzle unlocks (midnight US Eastern). */
public final class AocCalendar {

    public static final int YEAR = 2026;
    /** Since 2025, Advent of Code has 12 puzzles instead of 25. */
    public static final int LAST_DAY = 12;

    private static final ZoneId AOC_ZONE = ZoneId.of("America/New_York");

    private AocCalendar() {
    }

    public static int parseDay(String arg) {
        int day;
        try {
            day = Integer.parseInt(arg.trim());
        } catch (NumberFormatException e) {
            throw new AocException("Day must be a number, got: " + arg);
        }
        if (day < 1 || day > LAST_DAY) {
            throw new AocException("Day must be between 1 and " + LAST_DAY + ", got: " + day);
        }
        return day;
    }

    /** Today's puzzle day, when no day was passed on the command line. */
    public static int today() {
        LocalDate today = LocalDate.now(AOC_ZONE);
        if (today.getYear() != YEAR || today.getMonthValue() != 12 || today.getDayOfMonth() > LAST_DAY) {
            throw new AocException("Today (" + today + ") is not an AoC " + YEAR
                    + " puzzle day. Pass the day explicitly, e.g. ./run.sh 3");
        }
        return today.getDayOfMonth();
    }

    public static void requireUnlocked(int day) {
        ZonedDateTime unlock = ZonedDateTime.of(YEAR, 12, day, 0, 0, 0, 0, AOC_ZONE);
        if (ZonedDateTime.now(AOC_ZONE).isBefore(unlock)) {
            throw new AocException("Day " + day + " unlocks at " + unlock + ". Not yet!");
        }
    }
}
