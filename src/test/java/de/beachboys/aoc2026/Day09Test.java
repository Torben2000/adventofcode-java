package de.beachboys.aoc2026;

import de.beachboys.Day;
import de.beachboys.DayTest;
import de.beachboys.IOHelper;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.List;
import java.util.stream.Stream;

public class Day09Test extends DayTest {

    private final Day day = new Day09();

    private static Stream<Arguments> provideTestDataForPart1() {
        return Stream.of(
                Arguments.of(List.of("...#..",
                        "......",
                        "F...F.",
                        "L..7..",
                        "......",
                        "...#.."), 290521, null),
                Arguments.of(List.of("F-7",
                        "|#|",
                        "L-J"), 50104, null),
                Arguments.of(List.of("..........",
                        ".|.F..|...",
                        "..|....-..",
                        "...L.F-..J",
                        "L...#...-.",
                        ".....-...|",
                        "..7#L..|..",
                        "|.........",
                        "..||..-.-.",
                        ".........."), 1853455, null)

        );
    }

    private static Stream<Arguments> provideTestDataForPart2() {
        return Stream.of(
                Arguments.of(List.of("...#..",
                        "......",
                        "F...F.",
                        "L..7..",
                        "......",
                        "...#.."), 662985, null),
                Arguments.of(List.of("..........",
                        ".|.F..|...",
                        "..|....-..",
                        "...L.F-..J",
                        "L...#...-.",
                        ".....-...|",
                        "..7#L..|..",
                        "|.........",
                        "..||..-.-.",
                        ".........."), 2663193, null)

        );
    }

    @ParameterizedTest
    @MethodSource("provideTestDataForPart1")
    public void testPart1(List<String> input, Object expected, IOHelper io) {
        testPart1(this.day, input, expected, io);
    }

    @ParameterizedTest
    @MethodSource("provideTestDataForPart2")
    public void testPart2(List<String> input, Object expected, IOHelper io) {
        testPart2(this.day, input, expected, io);
    }

}