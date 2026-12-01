package de.beachboys.aoc2026;

import de.beachboys.Day;
import de.beachboys.DayTest;
import de.beachboys.IOHelper;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.List;
import java.util.stream.Stream;

public class Day01Test extends DayTest {

    private final Day day = new Day01();

    private static Stream<Arguments> provideTestDataForPart1() {
        return Stream.of(
                Arguments.of(List.of("57",
                        "57",
                        "55",
                        "57",
                        "76",
                        "78",
                        "57",
                        "45",
                        "43",
                        "78",
                        "43",
                        "76",
                        "43",
                        "78",
                        "57",
                        "45",
                        "57",
                        "76",
                        "43",
                        "43",
                        "76"), 186276, null)
        );
    }

    private static Stream<Arguments> provideTestDataForPart2() {
        return Stream.of(
                Arguments.of(List.of("57",
                        "57",
                        "55",
                        "57",
                        "76",
                        "78",
                        "57",
                        "45",
                        "43",
                        "78",
                        "43",
                        "76",
                        "43",
                        "78",
                        "57",
                        "45",
                        "57",
                        "76",
                        "43",
                        "43",
                        "76"), 193050, null)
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