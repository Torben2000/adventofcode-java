package de.beachboys.aoc2026;

import de.beachboys.Day;
import de.beachboys.Direction;
import de.beachboys.Util;
import org.jooq.lambda.tuple.Tuple;
import org.jooq.lambda.tuple.Tuple2;

import java.util.*;
import java.util.regex.Pattern;

public class Day06 extends Day {

    public Object part1(List<String> input) {
        Map<Integer, Set<Integer>> connections = parseInput(input);
        return findCenterElement(connections);
    }

    public Object part2(List<String> input) {
        int idToFind = Util.getIntValueFromUser("ID to find", 2026, io);
        int x1 = Util.getIntValueFromUser("ID 1 x coordinate", 47, io);
        int y1 = Util.getIntValueFromUser("ID 1 y coordinate", 30, io);
        int x2 = Util.getIntValueFromUser("ID 2 x coordinate", 29, io);
        int y2 = Util.getIntValueFromUser("ID 2 y coordinate", 59, io);
        int x3 = Util.getIntValueFromUser("ID 3 x coordinate", 56, io);
        int y3 = Util.getIntValueFromUser("ID 3 y coordinate", 35, io);

        Tuple2<Integer, Integer> pos1 = Tuple.tuple(x1, y1);
        Tuple2<Integer, Integer> pos2 = Tuple.tuple(x2, y2);
        Tuple2<Integer, Integer> pos3 = Tuple.tuple(x3, y3);

        Map<Integer, Set<Integer>> connections = parseInput(input);
        List<Map<Tuple2<Integer, Integer>, Integer>> validGrids = getValidGrids(connections);

        for (Map<Tuple2<Integer, Integer>, Integer> grid : validGrids) {
            Tuple2<Integer, Integer> relativePos1 = grid.entrySet().stream().filter(e -> e.getValue() == 1).findFirst().map(Map.Entry::getKey).orElseThrow();
            Tuple2<Integer, Integer> relativePos2 = grid.entrySet().stream().filter(e -> e.getValue() == 2).findFirst().map(Map.Entry::getKey).orElseThrow();
            Tuple2<Integer, Integer> relativePos3 = grid.entrySet().stream().filter(e -> e.getValue() == 3).findFirst().map(Map.Entry::getKey).orElseThrow();
            Tuple2<Integer, Integer> relativePosToFind = grid.entrySet().stream().filter(e -> e.getValue() == idToFind).findFirst().map(Map.Entry::getKey).orElseThrow();

            int dx = relativePos1.v1 - pos1.v1;
            int dy = relativePos1.v2 - pos1.v2;
            if (dx == (relativePos2.v1 - pos2.v1) && dx == (relativePos3.v1 - pos3.v1) && dy == (relativePos2.v2 - pos2.v2) && dy == (relativePos3.v2 - pos3.v2)) {
                return (relativePosToFind.v1 - dx) + "," + (relativePosToFind.v2 - dy);
            }
        }
       throw new IllegalArgumentException();
    }

    private List<Map<Tuple2<Integer, Integer>, Integer>> getValidGrids(Map<Integer, Set<Integer>> connections) {
        int center = findCenterElement(connections);

        List<Integer> centerAndNeighbors = new ArrayList<>(connections.get(center));
        List<Map<Tuple2<Integer, Integer>, Integer>> validGrids = new ArrayList<>();
        for (int i = 0; i < centerAndNeighbors.size(); i++) {
            for (int j = 0; j < centerAndNeighbors.size(); j++) {
                if (i != j) {
                    for (int k = 0; k < centerAndNeighbors.size(); k++) {
                        if (i != k && j != k) {
                            for (int l = 0; l < centerAndNeighbors.size(); l++) {
                                if (i != l && j != l && k != l) {
                                    Map<Tuple2<Integer, Integer>, Integer> centerOfGrid = new HashMap<>();
                                    centerOfGrid.put(Tuple.tuple(0, 0), center);
                                    centerOfGrid.put(Tuple.tuple(0,1), centerAndNeighbors.get(i));
                                    centerOfGrid.put(Tuple.tuple(1,0), centerAndNeighbors.get(j));
                                    centerOfGrid.put(Tuple.tuple(0,-1), centerAndNeighbors.get(k));
                                    centerOfGrid.put(Tuple.tuple(-1,0), centerAndNeighbors.get(l));
                                    Map<Tuple2<Integer, Integer>, Integer> grid = constructGrid(centerOfGrid, connections);
                                    if (grid.size() == connections.size()) {
                                        validGrids.add(grid);
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
        return validGrids;
    }

    private static int findCenterElement(Map<Integer, Set<Integer>> map) {
        Map<Integer, Set<Integer>> currentMap = map;
        while (currentMap.size() > 1) {
            Map<Integer, Set<Integer>> mapWithoutOuterElements = new HashMap<>();
            int minConnectedIds = currentMap.values().stream().mapToInt(Set::size).min().orElseThrow();
            currentMap.entrySet().stream().filter(e -> e.getValue().size() > minConnectedIds).forEach(e -> mapWithoutOuterElements.put(e.getKey(), new HashSet<>(e.getValue())));
            mapWithoutOuterElements.values().forEach(connectedIds -> connectedIds.retainAll(mapWithoutOuterElements.keySet()));
            currentMap = mapWithoutOuterElements;
        }
        return currentMap.keySet().stream().findAny().orElseThrow();
    }

    private Map<Tuple2<Integer, Integer>, Integer> constructGrid(Map<Tuple2<Integer, Integer>, Integer> initialGrid, Map<Integer, Set<Integer>> connections) {
        Set<Tuple2<Integer, Integer>> currentPositionsToFindNeighbors = initialGrid.keySet();
        Map<Tuple2<Integer, Integer>, Integer> grid = new HashMap<>(initialGrid);
        while (connections.size() > grid.size()) {
            Set<Tuple2<Integer, Integer>> nextPositionsToFindNeighbors = new HashSet<>();
            while (!currentPositionsToFindNeighbors.isEmpty()) {
                Set<Tuple2<Integer, Integer>> positionsToTryAgain = new HashSet<>();
                for (Tuple2<Integer, Integer> currentPosition : currentPositionsToFindNeighbors) {
                    int currentId = grid.get(currentPosition);
                    Set<Integer> neighborIds = new HashSet<>(connections.get(currentId));
                    Set<Tuple2<Integer, Integer>> neighborPositions = new HashSet<>(Direction.getDirectNeighbors(currentPosition));
                    int lastNeighborPositionsSize = 5;
                    while (neighborPositions.size() > 1 && neighborPositions.size() < lastNeighborPositionsSize) {
                        lastNeighborPositionsSize = neighborPositions.size();
                        neighborIds.removeAll(grid.values());
                        neighborPositions.removeAll(grid.keySet());
                        for (var neighborPosition : neighborPositions) {
                            HashSet<Tuple2<Integer, Integer>> neighborsOfNeighbor = new HashSet<>(Direction.getDirectNeighbors(neighborPosition));
                            for (var neighborOfNeighbor : neighborsOfNeighbor) {
                                if (!currentPosition.equals(neighborOfNeighbor) && grid.containsKey(neighborOfNeighbor)) {
                                    Set<Integer> possibleIds = new HashSet<>(connections.get(grid.get(neighborOfNeighbor)));
                                    possibleIds.retainAll(neighborIds);
                                    if (possibleIds.size() == 1) {
                                        int neighborId = possibleIds.stream().findAny().orElseThrow();
                                        grid.put(neighborPosition, neighborId);
                                        nextPositionsToFindNeighbors.add(neighborPosition);
                                        neighborIds.remove(neighborId);
                                    }
                                }
                            }
                        }
                    }
                    if (neighborPositions.size() > 1) {
                        // still indeterministic => try again after other positions
                        positionsToTryAgain.add(currentPosition);
                        continue;
                    }

                    if (!neighborPositions.isEmpty() && neighborIds.size() == 1) {
                        Tuple2<Integer, Integer> onlyNeighborPositionLeft = neighborPositions.stream().findAny().orElseThrow();
                        grid.put(onlyNeighborPositionLeft, neighborIds.stream().findAny().orElseThrow());
                        nextPositionsToFindNeighbors.add(onlyNeighborPositionLeft);
                    }
                }
                if (positionsToTryAgain.size() == currentPositionsToFindNeighbors.size()) {
                    // cannot continue => return what we have
                    return grid;
                }
                currentPositionsToFindNeighbors = positionsToTryAgain;
            }
            currentPositionsToFindNeighbors = nextPositionsToFindNeighbors;
        }
        return grid;
    }

    private static Map<Integer, Set<Integer>> parseInput(List<String> input) {
        Map<Integer, Set<Integer>> map = new HashMap<>();
        for (String line : input) {
            String[] split = line.split(Pattern.quote("-"));
            int id = Integer.parseInt(split[0]);

            String[] connectedIdStrings = split[1].split(",");
            for (String connectedIdString : connectedIdStrings) {
                int connectedId = Integer.parseInt(connectedIdString);
                linkIds(map, id, connectedId);
                linkIds(map, connectedId, id);
            }
        }
        return map;
    }

    private static void linkIds(Map<Integer, Set<Integer>> map, int id, int connectedId) {
        Set<Integer> connectedIdSet = map.getOrDefault(id, new HashSet<>());
        connectedIdSet.add(connectedId);
        map.put(id, connectedIdSet);
    }

}
