package de.beachboys.aoc2026;

import de.beachboys.Day;
import de.beachboys.Direction;
import de.beachboys.Util;
import org.jooq.lambda.tuple.Tuple2;

import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

public class Day09 extends Day {

    public Object part1(List<String> input) {
        return runLogic(input, Function.identity());
    }

    public Object part2(List<String> input) {
        return runLogic(input, this::deduceTracesByTryingVariations);
    }

    private long runLogic(List<String> input, Function<Map<Tuple2<Integer, Integer>, Set<String>>, Map<Tuple2<Integer, Integer>, Set<String>>> additionalDeduction) {
        Map<Tuple2<Integer, Integer>, String> originalMap = Util.buildImageMap(input);
        Map<Tuple2<Integer, Integer>, Set<String>> mapWithPossibilities = buildMapWithPossibilities(originalMap);

        setDirectlyDeducibleTraces(mapWithPossibilities, mapWithPossibilities.values().stream().filter(s -> s.size() > 1).count());
        mapWithPossibilities = additionalDeduction.apply(mapWithPossibilities);

        return getPrintTime(mapWithPossibilities);
    }

    private void setDirectlyDeducibleTraces(Map<Tuple2<Integer, Integer>, Set<String>> mapWithPossibilities, long numDots) {
        boolean changed = true;
        while (changed) {
            changed = false;
            Set<Tuple2<Integer, Integer>> toCheck = mapWithPossibilities.entrySet().stream().filter(e -> e.getValue().size() > 1).map(Map.Entry::getKey).collect(Collectors.toSet());
            for (Tuple2<Integer, Integer> pos : toCheck) {
                Set<String> possibleValues = getPossibleValues(mapWithPossibilities, pos);
                if (!possibleValues.equals(mapWithPossibilities.get(pos))) {
                    changed = true;
                    mapWithPossibilities.put(pos, possibleValues);
                }
                if (possibleValues.isEmpty()) {
                    throw new IllegalArgumentException();
                }
                if (possibleValues.size() == 1) {
                    numDots--;
                    if (numDots > 0 && closesLoop(mapWithPossibilities, pos)) {
                        throw new IllegalArgumentException();
                    }
                }
            }
        }
    }

    private static Set<String> getPossibleValues(Map<Tuple2<Integer, Integer>, Set<String>> mapWithPossibilities, Tuple2<Integer, Integer> pos) {
        Set<String> north = mapWithPossibilities.get(Direction.NORTH.move(pos, 1));
        Set<String> east = mapWithPossibilities.get(Direction.EAST.move(pos, 1));
        Set<String> west = mapWithPossibilities.get(Direction.WEST.move(pos, 1));
        Set<String> south = mapWithPossibilities.get(Direction.SOUTH.move(pos, 1));

        boolean canConnectN = north != null && (north.contains("|") || north.contains("F") || north.contains("7"));
        boolean canConnectS = south != null && (south.contains("|") || south.contains("J") || south.contains("L"));
        boolean canConnectE = east != null && (east.contains("-") || east.contains("J") || east.contains("7"));
        boolean canConnectW = west != null && (west.contains("-") || west.contains("F") || west.contains("L"));

        boolean mustConnectN = canConnectN && !(north.contains("#") || north.contains("-") || north.contains("L") || north.contains("J"));
        boolean mustConnectS = canConnectS && !(south.contains("#") || south.contains("-") || south.contains("F") || south.contains("7"));
        boolean mustConnectE = canConnectE && !(east.contains("#") || east.contains("|") || east.contains("F") || east.contains("L"));
        boolean mustConnectW = canConnectW && !(west.contains("#") || west.contains("|") || west.contains("7") || west.contains("J"));

        Set<String> possibleValues = new HashSet<>();
        if (canConnectN && canConnectS && !mustConnectE && !mustConnectW) {
            possibleValues.add("|");
        }
        if (canConnectN && canConnectE && !mustConnectS && !mustConnectW) {
            possibleValues.add("L");
        }
        if (canConnectN && canConnectW && !mustConnectE && !mustConnectS) {
            possibleValues.add("J");
        }
        if (canConnectS && canConnectE && !mustConnectN && !mustConnectW) {
            possibleValues.add("F");
        }
        if (canConnectS && canConnectW && !mustConnectE && !mustConnectN) {
            possibleValues.add("7");
        }
        if (canConnectW && canConnectE && !mustConnectN && !mustConnectS) {
            possibleValues.add("-");
        }
        return possibleValues;
    }

    private Map<Tuple2<Integer, Integer>, Set<String>> deduceTracesByTryingVariations(Map<Tuple2<Integer, Integer>, Set<String>> mapWithPossibilities) {
        long numDots = mapWithPossibilities.values().stream().filter(s -> s.size() > 1).count();
        if (numDots == 0) {
            return mapWithPossibilities;
        }

        Map.Entry<Tuple2<Integer, Integer>, Set<String>> entryToTryValuesFor = mapWithPossibilities.entrySet().stream().filter(e -> e.getValue().size() > 1).findAny().orElseThrow();
        for (String possibleValue : entryToTryValuesFor.getValue()) {
            Map<Tuple2<Integer, Integer>, Set<String>> mapWithPossibilitiesToTry = new HashMap<>(mapWithPossibilities);
            mapWithPossibilitiesToTry.put(entryToTryValuesFor.getKey(), Set.of(possibleValue));
            try {
                setDirectlyDeducibleTraces(mapWithPossibilitiesToTry, numDots - 1);
                return deduceTracesByTryingVariations(mapWithPossibilitiesToTry);
            } catch (IllegalArgumentException e) {
                // map was illegal, try next value
            }
        }

        throw new IllegalArgumentException();
    }

    private boolean closesLoop(Map<Tuple2<Integer, Integer>, Set<String>> mapWithPossibilities, Tuple2<Integer, Integer> start) {
        String startValue = mapWithPossibilities.get(start).stream().findFirst().orElseThrow();
        Direction leavingStartDir = ("|".equals(startValue) || "J".equals(startValue) || "L".equals(startValue)) ? Direction.NORTH : ("F".equals(startValue) || "7".equals(startValue)) ? Direction.SOUTH : Direction.WEST;

        Direction dir = getLeavingDirection(startValue, leavingStartDir);
        Tuple2<Integer, Integer> pos = dir.move(start, 1);
        Set<String> possibleValues = mapWithPossibilities.get(pos);
        while (!(pos.equals(start) || possibleValues.size() > 1)) {
            dir = getLeavingDirection(possibleValues.stream().findFirst().orElseThrow(), dir);
            pos = dir.move(pos, 1);
            possibleValues = mapWithPossibilities.get(pos);
        }

        return pos.equals(start);
    }

    private Direction getLeavingDirection(String value, Direction enteringDirection) {
        switch (value) {
            case "|":
            case "-":
                return enteringDirection;
            case "L":
                if (Direction.SOUTH.equals(enteringDirection)) {
                    return Direction.EAST;
                } else {
                    return Direction.NORTH;
                }
            case "J":
                if (Direction.SOUTH.equals(enteringDirection)) {
                    return Direction.WEST;
                } else {
                    return Direction.NORTH;
                }
            case "7":
                if (Direction.NORTH.equals(enteringDirection)) {
                    return Direction.WEST;
                } else {
                    return Direction.SOUTH;
                }
            case "F":
                if (Direction.NORTH.equals(enteringDirection)) {
                    return Direction.EAST;
                } else {
                    return Direction.SOUTH;
                }
            default:
                throw new IllegalArgumentException();
        }
    }

    private static long getPrintTime(Map<Tuple2<Integer, Integer>, Set<String>> mapWithPossibilities) {
        long time = 0;
        for (Map.Entry<Tuple2<Integer, Integer>, Set<String>> mapEntry : mapWithPossibilities.entrySet()) {
            long posFactor = 1 + mapEntry.getKey().v1 * 1000L + mapEntry.getKey().v2;
            long tracePrintTime = 0;
            if (mapEntry.getValue().size() == 1) {
                tracePrintTime = switch (mapEntry.getValue().stream().findFirst().orElseThrow()) {
                    case "|" -> 2;
                    case "-" -> 3;
                    case "F" -> 5;
                    case "7" -> 7;
                    case "L" -> 11;
                    case "J" -> 13;
                    default -> 0;
                };
            }
            time += posFactor * tracePrintTime;
        }
        return time;
    }

    private static Map<Tuple2<Integer, Integer>, Set<String>> buildMapWithPossibilities(Map<Tuple2<Integer, Integer>, String> originalMap) {
        Map<Tuple2<Integer, Integer>, Set<String>> mapWithPossibilities = new HashMap<>();
        for (Tuple2<Integer, Integer> pos : originalMap.keySet()) {
            String value = originalMap.get(pos);
            if (".".equals(value)) {
                mapWithPossibilities.put(pos, Set.of("|", "-", "J", "F", "L", "7"));
            } else {
                mapWithPossibilities.put(pos, Set.of(value));
            }
        }
        return mapWithPossibilities;
    }

}
