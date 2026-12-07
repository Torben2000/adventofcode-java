package de.beachboys.aoc2026;

import de.beachboys.Day;
import de.beachboys.DayTest;
import de.beachboys.IOHelper;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.List;
import java.util.stream.Stream;

public class Day07Test extends DayTest {

    private final Day day = new Day07();

    private static Stream<Arguments> provideTestDataForPart1() {
        return Stream.of(
                Arguments.of(List.of("A is at 10606,13707",
                        "B is +17,-161 from A",
                        "C is -91,+60 from D",
                        "E is at 10379,13888",
                        "G is +0,-0 from H",
                        "SHOVEL is between F and C",
                        "F is at 9960,13817",
                        "D is between E and B"), "10185,13797", null)
        );
    }

    private static Stream<Arguments> provideTestDataForPart2() {
        return Stream.of(
                Arguments.of(List.of("A is at 10606,13707",
                        "B is +17,-161 from A",
                        "C is -91,+60 from D",
                        "E is at 10379,13888",
                        "G is +0,-0 from H",
                        "X is between F and C",
                        "F is at 9960,13817",
                        "D is between E and B"), "10185,13797", null)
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