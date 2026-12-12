package de.beachboys.aoc2026;

import de.beachboys.Day;
import de.beachboys.Direction;
import de.beachboys.Util;
import org.jooq.lambda.tuple.Tuple;
import org.jooq.lambda.tuple.Tuple2;
import org.jooq.lambda.tuple.Tuple4;

import java.util.*;
import java.util.stream.Collectors;

public class Day12 extends Day {

    private final Map<Tuple4<Integer, String, Direction, Direction>, Long> costs = new HashMap<>();
    private final Map<String, Map<Tuple2<Integer, Integer>, String>> mapsRecursive = new HashMap<>();
    private final Map<String, Map<Tuple2<Integer, Integer>, String>> mapsMundane = new HashMap<>();
    int maxX;
    int maxY;

    public Object part1(List<String> input) {
        parseInput(input);
        setStepsForMundaneMaps();
        // 1 level + 8 recursions => 9
        return getSteps(9, "T", Direction.WEST, Direction.EAST);
    }

    private long getSteps(int level, String id, Direction startBorder, Direction endBorder) {
        Tuple4<Integer, String, Direction, Direction> key = Tuple.tuple(level, id, startBorder, endBorder);
        if (costs.containsKey(key)) {
            return costs.get(key);
        }

        Map<Tuple2<Integer, Integer>, String> map = mapsRecursive.get(id);
        Set<Tuple2<Tuple2<Integer, Integer>, Direction>> start = getBorderSetForRecursiveMap(startBorder, map);
        Set<Tuple2<Tuple2<Integer, Integer>, Direction>> end = getBorderSetForRecursiveMap(endBorder, map);
        Set<Tuple2<Tuple2<Integer, Integer>, Direction>> seen = new HashSet<>();
        Map<Long, Set<Tuple2<Tuple2<Integer, Integer>, Direction>>> queue = new HashMap<>();

        queue.put(0L, start);

        while (!queue.isEmpty()) {
            long steps = queue.keySet().stream().min(Long::compareTo).orElseThrow();
            Set<Tuple2<Tuple2<Integer, Integer>, Direction>> positionsWithSide = queue.remove(steps);
            for (Tuple2<Tuple2<Integer, Integer>, Direction> positionWithSide : positionsWithSide) {
                if (end.contains(positionWithSide)) {
                    costs.put(key, steps);
                    return steps;
                }
                if (seen.contains(positionWithSide) || !map.containsKey(positionWithSide.v1)) {
                    continue;
                }
                seen.add(positionWithSide);

                // move to neighboring position (e.g. current SOUTH side connects directly ot NORTH side of southern neighbor)
                Set<Tuple2<Tuple2<Integer, Integer>, Direction>> queueEntriesForNewPosition = queue.getOrDefault(steps + 1, new HashSet<>());
                queueEntriesForNewPosition.add(Tuple.tuple(positionWithSide.v2.move(positionWithSide.v1, 1), positionWithSide.v2.getOpposite()));
                queue.put(steps + 1, queueEntriesForNewPosition);

                // switch sides within position => go one level deeper
                for (Direction newSide : Direction.values()) {
                    if (newSide != positionWithSide.v2) {
                        long stepsToSwitchSides = getSteps(level - 1, map.get(positionWithSide.v1), positionWithSide.v2, newSide);
                        if (stepsToSwitchSides != Long.MAX_VALUE) {
                            long stepsForNewSide = steps + stepsToSwitchSides;
                            Set<Tuple2<Tuple2<Integer, Integer>, Direction>> queueEntriesForNewSide = queue.getOrDefault(stepsForNewSide, new HashSet<>());
                            queueEntriesForNewSide.add(Tuple.tuple(positionWithSide.v1, newSide));
                            queue.put(stepsForNewSide, queueEntriesForNewSide);
                        }
                    }
                }
            }
        }
        costs.put(key, Long.MAX_VALUE);

        return Long.MAX_VALUE;
    }

    private Set<Tuple2<Tuple2<Integer, Integer>, Direction>> getBorderSetForRecursiveMap(Direction border, Map<Tuple2<Integer, Integer>, String> map) {
        Set<Tuple2<Integer, Integer>> positions = getPositionsAtBorder(map, border);
        Set<Tuple2<Tuple2<Integer, Integer>, Direction>> set = new HashSet<>();
        for (Tuple2<Integer, Integer> position : positions) {
            set.add(Tuple.tuple(position, border));
        }
        return set;
    }

    private void setStepsForMundaneMaps() {
        for (String id : mapsMundane.keySet()) {
            Map<Tuple2<Integer, Integer>, String> map = mapsMundane.get(id);
            for (Direction startBorder : Direction.values()) {
                Tuple2<Integer, Integer> startPos = getPositionsAtBorder(map, startBorder).stream().filter(pos -> ".".equals(map.get(pos))).findAny().orElseThrow();
                for (Direction endBorder : Direction.values()) {
                    if (startBorder != endBorder) {
                        Tuple2<Integer, Integer> endPos = getPositionsAtBorder(map, endBorder).stream().filter(pos -> ".".equals(map.get(pos))).findAny().orElseThrow();
                        costs.put(Tuple.tuple(0, id, startBorder, endBorder), getStepsMundane(map, startPos, endPos));
                    }
                }
            }
        }
    }

    private long getStepsMundane(Map<Tuple2<Integer, Integer>, String> map, Tuple2<Integer, Integer> start, Tuple2<Integer, Integer> end) {
        Set<Tuple2<Integer, Integer>> seen = new HashSet<>();
        Set<Tuple2<Integer, Integer>> positions = Set.of(start);
        long steps = 0;
        while (!positions.isEmpty()) {
            Set<Tuple2<Integer, Integer>> newPositions = new HashSet<>();
            for (Tuple2<Integer, Integer> pos : positions) {
                if (end.equals(pos)) {
                    return steps;
                }
                seen.add(pos);
                for (Direction dir : Direction.values()) {
                    Tuple2<Integer, Integer> newPos = dir.move(pos, 1);
                    if (!seen.contains(newPos) && map.containsKey(newPos) && !"#".equals(map.get(newPos))) {
                        newPositions.add(newPos);
                    }
                }
            }
            steps++;
            positions = newPositions;
        }
        return Long.MAX_VALUE;
    }

    private Set<Tuple2<Integer, Integer>> getPositionsAtBorder(Map<Tuple2<Integer, Integer>, String> map, Direction borderSide) {
        return switch (borderSide) {
            case NORTH -> map.keySet().stream().filter(k -> k.v2 == 0).collect(Collectors.toSet());
            case SOUTH -> map.keySet().stream().filter(k -> k.v2 == maxY).collect(Collectors.toSet());
            case WEST -> map.keySet().stream().filter(k -> k.v1 == 0).collect(Collectors.toSet());
            case EAST -> map.keySet().stream().filter(k -> k.v1 == maxX).collect(Collectors.toSet());
        };
    }

    private void parseInput(List<String> input) {
        costs.clear();
        mapsMundane.clear();
        mapsRecursive.clear();

        int startI = 0;
        String id = "";
        int mode = 0;
        for (int i = 0; i < input.size(); i++) {
            String line = input.get(i);
            if (line.startsWith("Room")) {
                id = line.substring("Room \"".length(), "Room \"".length()+1);
            } else if (line.isEmpty()) {
                mode = (mode+1)%4;
                if (mode == 3) {
                    mapsMundane.put(id, Util.buildImageMap(input.subList(startI, i)));
                } else if (mode == 2){
                    mapsRecursive.put(id, Util.buildImageMap(input.subList(startI, i)));
                }
                startI = i+1;
            }
        }
        Map<Tuple2<Integer, Integer>, String> lastMap = Util.buildImageMap(input.subList(startI, input.size()));
        mapsMundane.put(id, lastMap);

        maxX = lastMap.keySet().stream().mapToInt(Tuple2::v1).max().orElseThrow();
        maxY = lastMap.keySet().stream().mapToInt(Tuple2::v2).max().orElseThrow();
    }


    public Object part2(List<String> input) {
        return "There is no puzzle! :-)";
    }

}
