package de.beachboys.aoc2026;

import de.beachboys.Day;
import de.beachboys.Direction;
import de.beachboys.Util;
import org.jooq.lambda.tuple.Tuple2;

import java.util.*;
import java.util.stream.Collectors;

public class Day10 extends Day {

    public Object part1(List<String> input) {
        List<Map<Tuple2<Integer, Integer>, String>> maps = parseInput(input);

        long result = 1;
        for (Map<Tuple2<Integer, Integer>, String> map : maps) {
            Set<Tuple2<Integer, Integer>> robots = map.entrySet().stream().filter(e -> "@".equals(e.getValue())).map(Map.Entry::getKey).collect(Collectors.toSet());
            Set<Tuple2<Integer, Integer>> shelters = map.entrySet().stream().filter(e -> "S".equals(e.getValue())).map(Map.Entry::getKey).collect(Collectors.toSet());

            Map<Tuple2<Integer, Integer>, Integer> distancesFromRobots = getNumberOfInstructionsToReachPos(map, robots);
            long mapResult = 0;
            for (Tuple2<Integer, Integer> shelter : shelters) {
                mapResult += distancesFromRobots.get(shelter);
            }
            result *= mapResult;
        }
        return result;
    }

    public Object part2(List<String> input) {
        List<Map<Tuple2<Integer, Integer>, String>> maps = parseInput(input);

        long result = 1;
        for (Map<Tuple2<Integer, Integer>, String> map : maps) {
            Set<Tuple2<Integer, Integer>> robots = map.entrySet().stream().filter(e -> "@".equals(e.getValue())).map(Map.Entry::getKey).collect(Collectors.toSet());
            Set<Tuple2<Integer, Integer>> shelters = map.entrySet().stream().filter(e -> "S".equals(e.getValue())).map(Map.Entry::getKey).collect(Collectors.toSet());

            Map<Tuple2<Integer, Integer>, Integer> distancesFromShelters = getNumberOfInstructionsToReachPos(map, shelters);
            long mapResult = getNumberOfInstructionsForAllRobotsToReachShelterAtSameTime(distancesFromShelters, robots, shelters);
            result *= mapResult;
        }
        return result;
    }

    private static Map<Tuple2<Integer, Integer>, Integer> getNumberOfInstructionsToReachPos(Map<Tuple2<Integer, Integer>, String> map, Set<Tuple2<Integer, Integer>> start) {
        Map<Tuple2<Integer, Integer>, Integer> seen = new HashMap<>();
        Set<Tuple2<Integer, Integer>> positions = start;
        int numberOfInstructions = 0;
        while (!positions.isEmpty()) {
            Set<Tuple2<Integer, Integer>> newPositions = new HashSet<>();
            for (Tuple2<Integer, Integer> pos : positions) {
                seen.put(pos, numberOfInstructions);
                for (Direction dir : Direction.values()) {
                    Tuple2<Integer, Integer> newPos = dir.move(pos, 1);
                    if (!seen.containsKey(newPos) && map.containsKey(newPos) && !"#".equals(map.get(newPos))) {
                        newPositions.add(newPos);
                    }
                }
            }
            numberOfInstructions++;
            positions = newPositions;
        }
        return seen;
    }

    private long getNumberOfInstructionsForAllRobotsToReachShelterAtSameTime(Map<Tuple2<Integer, Integer>, Integer> distancesToShelter, Set<Tuple2<Integer, Integer>> robots, Set<Tuple2<Integer, Integer>> shelters) {
        Map<Set<Tuple2<Integer, Integer>>, Integer> maxNumberOfInstructions = new HashMap<>();
        Map<Integer, Set<Set<Tuple2<Integer, Integer>>>> queue = new HashMap<>();
        queue.put(0, Set.of(robots));
        maxNumberOfInstructions.put(robots, 0);

        while (!queue.isEmpty()) {
            int nextQueuePriority = queue.keySet().stream().min(Integer::compareTo).orElseThrow();
            Set<Set<Tuple2<Integer, Integer>>> possiblePositions = queue.remove(nextQueuePriority);

            for (Set<Tuple2<Integer, Integer>> positions : possiblePositions) {
                if (shelters.equals(positions)) {
                    return maxNumberOfInstructions.get(positions);
                }

                int oldMaxNumberOfInstructions = maxNumberOfInstructions.get(positions);
                int newMaxNumberOfInstructions = oldMaxNumberOfInstructions + 1;
                for (Direction dir : Direction.values()) {
                    Set<Tuple2<Integer, Integer>> newPositions = new HashSet<>();
                    for (Tuple2<Integer, Integer> position : positions) {
                        Tuple2<Integer, Integer> newPosition = dir.move(position, 1);
                        if (distancesToShelter.containsKey(newPosition)) {
                            newPositions.add(newPosition);
                        } else {
                            newPositions.add(position);
                        }
                    }
                    if (!maxNumberOfInstructions.containsKey(newPositions) || maxNumberOfInstructions.get(newPositions) > newMaxNumberOfInstructions) {
                        maxNumberOfInstructions.put(newPositions, newMaxNumberOfInstructions);

                        // check stuff with big distances to shelter later (performance!)
                        int minAdditionalInstructionsToReachShelters = newPositions.stream().map(distancesToShelter::get).max(Integer::compareTo).orElseThrow();
                        int newQueuePriority = newMaxNumberOfInstructions + minAdditionalInstructionsToReachShelters;
                        Set<Set<Tuple2<Integer, Integer>>> queueEntry = queue.getOrDefault(newQueuePriority, new HashSet<>());
                        queueEntry.add(newPositions);
                        queue.put(newQueuePriority, queueEntry);
                    }
                }
            }
        }
        throw new IllegalArgumentException();
    }

    private static List<Map<Tuple2<Integer, Integer>, String>> parseInput(List<String> input) {
        List<Map<Tuple2<Integer, Integer>, String>> maps = new ArrayList<>();
        int startI = 0;
        for (int i = 0; i < input.size(); i++) {
            String line = input.get(i);
            if (line.isEmpty()) {
                maps.add(Util.buildImageMap(input.subList(startI, i)));
                startI = i + 1;
            }
        }
        maps.add(Util.buildImageMap(input.subList(startI, input.size())));
        return maps;
    }

}
