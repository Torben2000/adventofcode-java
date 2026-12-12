package de.beachboys.aoc2026;

import de.beachboys.Day;
import de.beachboys.DayTest;
import de.beachboys.IOHelper;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.List;
import java.util.stream.Stream;

public class Day11Test extends DayTest {

    private final Day day = new Day11();

    private static Stream<Arguments> provideTestDataForPart1() {
        return Stream.of(
                Arguments.of(List.of("acc = acc + 48 if acc < 460",
                        "acc = 1538 - acc",
                        "acc = 2109 - acc if acc > 1055",
                        "acc = acc + 513",
                        "acc = acc + -8 if acc > 1554",
                        "acc = 3937 - acc",
                        "acc = 4773 - acc if acc > 2385",
                        "acc = acc + 1 if acc > 2380",
                        "acc = 4765 - acc if acc < 2382",
                        "acc = acc + -1 if acc < 2384",
                        "acc = 4769 - acc if acc < 2385",
                        "acc = acc + -359"), 3545, null)
        );
    }

    private static Stream<Arguments> provideTestDataForPart2() {
        return Stream.of(
                Arguments.of(List.of("acc = acc + 48 if acc < 460",
                        "acc = 1538 - acc",
                        "acc = 2109 - acc if acc > 1055",
                        "acc = acc + 513",
                        "acc = acc + -8 if acc > 1554",
                        "acc = 3937 - acc",
                        "acc = 4773 - acc if acc > 2385",
                        "acc = acc + 1 if acc > 2380",
                        "acc = 4765 - acc if acc < 2382",
                        "acc = acc + -1 if acc < 2384",
                        "acc = 4769 - acc if acc < 2385",
                        "acc = acc + -359"), 40, null)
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