package de.beachboys.aoc2026;

import de.beachboys.Day;
import de.beachboys.DayTest;
import de.beachboys.IOHelper;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.List;
import java.util.stream.Stream;

public class Day12Test extends DayTest {

    private final Day day = new Day12();

    private static Stream<Arguments> provideTestDataForPart1() {
        return Stream.of(
                Arguments.of(List.of("Room \"T\":",
                        "",
                        "92tt9",
                        "2929t",
                        "TTt2T",
                        "ttt29",
                        "99t9t",
                        "",
                        "##.##",
                        "##..#",
                        "..#..",
                        "#...#",
                        "##.##",
                        "",
                        "",
                        "Room \"t\":",
                        "",
                        "t9tt9",
                        "9t2tt",
                        "t9t9t",
                        "tt22t",
                        "9tt29",
                        "",
                        "##.##",
                        "##..#",
                        "..#..",
                        "#..##",
                        "##.##",
                        "",
                        "",
                        "Room \"9\":",
                        "",
                        "92229",
                        "ttt9t",
                        "t2ttt",
                        "t9t29",
                        "9tt9t",
                        "",
                        "##.##",
                        "###.#",
                        "..#..",
                        "#.###",
                        "##.##",
                        "",
                        "",
                        "Room \"2\":",
                        "",
                        "92299",
                        "222t2",
                        "222t2",
                        "9t222",
                        "29229",
                        "",
                        "##.##",
                        "#..##",
                        "..#..",
                        "##..#",
                        "##.##"), 19472200, null)

        );
    }

    private static Stream<Arguments> provideTestDataForPart2() {
        return Stream.of(
                Arguments.of(List.of("Nothing to see here"), "There is no puzzle! :-)", null)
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