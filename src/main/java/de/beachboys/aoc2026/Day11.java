package de.beachboys.aoc2026;

import de.beachboys.Day;
import org.jooq.lambda.tuple.Tuple;
import org.jooq.lambda.tuple.Tuple2;

import java.util.*;
import java.util.regex.Pattern;

public class Day11 extends Day {

    public Object part1(List<String> input) {
        long result = 2026;
        for (String line : input) {
            String[] assignmentAndConditionSplit = line.substring("acc = ".length()).split(Pattern.quote(" if "));
            boolean apply = true;
            if (assignmentAndConditionSplit.length > 1) {
                String[] conditionSplit = assignmentAndConditionSplit[1].split(" ");
                long compareValue = Long.parseLong(conditionSplit[2]);
                if (">".equals(conditionSplit[1])) {
                    apply = result > compareValue;
                } else {
                    apply = result < compareValue;
                }
            }
            if (apply) {
                String[] assignmentSplit = assignmentAndConditionSplit[0].split(" ");
                if ("+".equals(assignmentSplit[1])) {
                    result += Long.parseLong(assignmentSplit[2]);
                } else {
                    result = Long.parseLong(assignmentSplit[0]) - result;
                }
            }
        }
        return result;
    }

    public Object part2(List<String> input) {
        List<Tuple2<Long, Long>> ranges = List.of(Tuple.range(2026L, 2026L));
        for (int i = input.size() - 1; i >= 0; i--) {
            String line = input.get(i);

            List<Long> sortedThresholdList = getSortedCriticalThreshholdList(line);
            List<Tuple2<Long, Long>> subRanges = buildSubRanges(ranges, sortedThresholdList);

            List<Tuple2<Long, Long>> sortedNewSubRanges = new ArrayList<>();
            for (Tuple2<Long, Long> subRange : subRanges) {
                var previousValuesForLowerBound = getPreviousValues(subRange.v1, line);
                var previousValuesForUpperBound = getPreviousValues(subRange.v2, line);
                if (previousValuesForLowerBound.size() != previousValuesForUpperBound.size()) {
                    throw new IllegalArgumentException("Subranges not detailed enough, check thresholds!");
                }
                for (int j = 0; j < previousValuesForLowerBound.size(); j++) {
                    sortedNewSubRanges.add(Tuple.range(Math.min(previousValuesForLowerBound.get(j), previousValuesForUpperBound.get(j)), Math.max(previousValuesForLowerBound.get(j), previousValuesForUpperBound.get(j))));
                }
            }
            sortedNewSubRanges.sort(Comparator.comparing(Tuple2::v1));
            ranges = combineRanges(sortedNewSubRanges);
        }

        long result = 0L;
        for (Tuple2<Long, Long> range : ranges) {
            result += range.v2 - range.v1 + 1;
        }
        return result;
    }

    private static List<Long> getSortedCriticalThreshholdList(String line) {
        String[] assignmentAndConditionSplit = line.substring("acc = ".length()).split(Pattern.quote(" if "));
        String[] assignmentSplit = assignmentAndConditionSplit[0].split(" ");
        Set<Long> thresholds = new HashSet<>();
        if (assignmentAndConditionSplit.length > 1) {
            String[] conditionSplit = assignmentAndConditionSplit[1].split(" ");

            long compareValue = Long.parseLong(conditionSplit[2]);
            thresholds.add(compareValue);
            thresholds.add(compareValue + 1);
            thresholds.add(compareValue - 1);

            long oldValueForCompareValue = "+".equals(assignmentSplit[1]) ? compareValue + Long.parseLong(assignmentSplit[2]) : Long.parseLong(assignmentSplit[0]) - compareValue;
            thresholds.add(oldValueForCompareValue);
            thresholds.add(oldValueForCompareValue + 1);
            thresholds.add(oldValueForCompareValue - 1);
        }

        List<Long> sortedThresholdList = new ArrayList<>(thresholds);
        sortedThresholdList.sort(Long::compareTo);
        return sortedThresholdList;
    }

    private static List<Tuple2<Long, Long>> buildSubRanges(List<Tuple2<Long, Long>> ranges, List<Long> sortedThresholdList) {
        List<Tuple2<Long, Long>> subRanges = new ArrayList<>();
        for (Tuple2<Long, Long> range : ranges) {
            long currentLowerBound = range.v1;
            for (long threshold : sortedThresholdList) {
                if (range.v1 <= threshold && range.v2 >= threshold) {
                    subRanges.add(Tuple.range(currentLowerBound, threshold));
                    currentLowerBound = threshold + 1;
                }
            }
            if (currentLowerBound <= range.v2) {
                subRanges.add(Tuple.range(currentLowerBound, range.v2));
            }
        }
        return subRanges;
    }

    private List<Long> getPreviousValues(long value, String line) {
        List<Long> newValues = new ArrayList<>();
        String[] assignmentAndConditionSplit = line.substring("acc = ".length()).split(Pattern.quote(" if "));
        String[] assignmentSplit = assignmentAndConditionSplit[0].split(" ");

        long oldValue;
        if ("+".equals(assignmentSplit[1])) {
            oldValue = value - Long.parseLong(assignmentSplit[2]);
        } else {
            oldValue = Long.parseLong(assignmentSplit[0]) - value;
        }

        if (assignmentAndConditionSplit.length > 1) {
            String[] conditionSplit = assignmentAndConditionSplit[1].split(" ");
            long compareValue = Long.parseLong(conditionSplit[2]);
            boolean compareAccGTCompareValue = ">".equals(conditionSplit[1]);
            if (compareAccGTCompareValue && value <= compareValue || !compareAccGTCompareValue && value >= compareValue) {
                newValues.add(value);
            }
            if (compareAccGTCompareValue && oldValue > compareValue || !compareAccGTCompareValue && oldValue < compareValue) {
                newValues.add(oldValue);
            }
        } else {
            newValues.add(oldValue);
        }

        return newValues;
    }

    private List<Tuple2<Long, Long>> combineRanges(List<Tuple2<Long, Long>> sortedRanges) {
        List<Tuple2<Long, Long>> mergedRanges = new ArrayList<>();
        if (!sortedRanges.isEmpty()) {
            long start = sortedRanges.getFirst().v1;
            long end  = sortedRanges.getFirst().v2;
            for (int i = 1; i < sortedRanges.size(); i++) {
                if (sortedRanges.get(i).v1 > end + 1) {
                    mergedRanges.add(Tuple.range(start, end));
                    start = sortedRanges.get(i).v1;
                    end = sortedRanges.get(i).v2;
                } else {
                    end = Math.max(end, sortedRanges.get(i).v2);
                }
            }
            mergedRanges.add(Tuple.range(start, end));
        }
        return mergedRanges;
    }

}
