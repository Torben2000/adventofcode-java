package de.beachboys.aoc2026;

import de.beachboys.Day;

import java.util.List;

public class Day08 extends Day {

    private String seed ;
    private long seedLength;

    public Object part1(List<String> input) {
        return getPassword(input, 0);
    }

    public Object part2(List<String> input) {
        return getPassword(input, 100000000000000L);
    }

    private String getPassword(List<String> input, long offset) {
        seed = input.get(0).substring("Seed: ".length());
        seedLength = seed.length();
        long passwordStart = Integer.parseInt(input.get(1).substring("Password start: ".length())) + offset - 1;
        int passwordLength = Integer.parseInt(input.get(2).substring("Password length: ".length()));

        StringBuilder password = new StringBuilder();
        for (int i = 0; i < passwordLength; i++) {
            password.append(getCharacter(passwordStart + i));
        }
        return password.toString();
    }

    private char getCharacter(long pos) {
        if (pos < seedLength) {
            return seed.charAt((int)pos);
        }
        long iteration = 0; // this starting point can probably be optimized
        while (seedLength + iteration * (iteration + 1) / 2 <= pos) {
            iteration++;
        }

        long indexInIteration = pos - seedLength - (iteration * (iteration - 1) / 2);
        long positionCopiedFrom = (iteration - 1) + (iteration - 1) - indexInIteration;
        return getCharacter(positionCopiedFrom);
    }

}
