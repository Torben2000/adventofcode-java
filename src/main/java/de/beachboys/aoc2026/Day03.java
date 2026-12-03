package de.beachboys.aoc2026;

import de.beachboys.Day;
import de.beachboys.Util;
import org.jooq.lambda.tuple.Tuple;
import org.jooq.lambda.tuple.Tuple2;

import java.util.*;

public class Day03 extends Day {

    public Object part1(List<String> input) {
        Set<Tuple2<Integer, Integer>> trees = Util.buildConwaySet(input, "#");

        Set<Set<Tuple2<Integer, Integer>>> squares = new HashSet<>();
        for (Tuple2<Integer, Integer> tree1 : trees) {
            for (Tuple2<Integer, Integer> tree2 : trees) {
                if (tree1 != tree2) {
                    if (!Objects.equals(tree1.v1, tree2.v1) && !Objects.equals(tree1.v2, tree2.v2) && Math.abs(tree1.v1 - tree2.v1) == Math.abs(tree1.v2 - tree2.v2)) {
                        Tuple2<Integer, Integer> tree3 = Tuple.tuple(tree1.v1, tree2.v2);
                        Tuple2<Integer, Integer> tree4 = Tuple.tuple(tree2.v1, tree1.v2);
                        if (trees.contains(tree3) && trees.contains(tree4)) {
                            squares.add(Set.of(tree1, tree2, tree3, tree4));
                        }
                    }
                }
            }
        }

        return squares.size();
    }

    public Object part2(List<String> input) {
        Set<Tuple2<Integer, Integer>> trees = Util.buildConwaySet(input, "#");

        Set<Set<Tuple2<Integer, Integer>>> squares = new HashSet<>();
        for (Tuple2<Integer, Integer> tree1 : trees) {
            for (Tuple2<Integer, Integer> tree2 : trees) {
                if (tree1 != tree2) {
                    int dx = tree2.v1 - tree1.v1;
                    int dy = tree2.v2 - tree1.v2;
                    Tuple2<Integer, Integer> tree3 = Tuple.tuple(tree2.v1 + dy, tree2.v2 - dx);
                    Tuple2<Integer, Integer> tree4 = Tuple.tuple(tree3.v1 - dx, tree3.v2 - dy);
                    if (trees.contains(tree3) && trees.contains(tree4) ) {
                        squares.add(Set.of(tree1, tree2, tree3, tree4));
                    }
                }
            }
        }

        return squares.size();
    }

}
