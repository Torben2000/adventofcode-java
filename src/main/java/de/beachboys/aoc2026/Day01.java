package de.beachboys.aoc2026;

import de.beachboys.Day;

import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Day01 extends Day {

    public Object part1(List<String> input) {
        List<Long> sortedByCount = sortByCount(input);
        return sortedByCount.getLast() * sortedByCount.get(sortedByCount.size() - 2) * sortedByCount.get(sortedByCount.size() - 3);
    }

    public Object part2(List<String> input) {
        List<Long> sortedByCount = sortByCount(input);
        return sortedByCount.get(0) * sortedByCount.get(1) * sortedByCount.get(2);
    }

    private static List<Long> sortByCount(List<String> input) {
        Map<Long, Long> valueToCount = new HashMap<>();
        for (String line : input) {
            Long value = Long.valueOf(line);
            valueToCount.put(value, valueToCount.getOrDefault(value, 0L) + 1);
        }
        return valueToCount.entrySet().stream().sorted(Comparator.comparingLong(Map.Entry::getValue)).map(Map.Entry::getKey).toList();
    }

}
