package de.beachboys.aoc2026;

import de.beachboys.Day;

import java.util.*;
import java.util.stream.Collectors;

public class Day02 extends Day {
    private static final String COLOR_ORDER = "roygbv";

    public Object part1(List<String> input) {
        return getTravelDistance(input.getFirst());
    }

    public Object part2(List<String> input) {
        long result = 0;
        for (String line : input) {
            Set<Character> distinctChar = line.chars().mapToObj((int c) -> (char) c).collect(Collectors.toSet());
            StringBuilder maxDistanceProgramForDistinctColors = new StringBuilder();
            maxDistanceProgramForDistinctColors.append(COLOR_ORDER.charAt(0));
            for (int i = COLOR_ORDER.length() - 1; i >= 1; i--) {
                char color = COLOR_ORDER.charAt(i);
                if (distinctChar.contains(color)) {
                    maxDistanceProgramForDistinctColors.append(color);
                }
            }

            result += getTravelDistance(maxDistanceProgramForDistinctColors.toString());
            long remainingTravelsToSameColor = line.length() - maxDistanceProgramForDistinctColors.length();
            result += remainingTravelsToSameColor * COLOR_ORDER.length();
        }
        return result;
    }

    private long getTravelDistance(String program) {
        long result = 0;
        int pos = 0;
        for (char currentColor : program.toCharArray()) {
            int newPos = COLOR_ORDER.indexOf(currentColor);
            if (newPos <= pos) {
                result += COLOR_ORDER.length();
            }
            result += newPos - pos;
            pos = newPos;
        }
        return result;
    }

}
