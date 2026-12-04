package de.beachboys.aoc2026;

import de.beachboys.Day;

import java.util.List;

public class Day04 extends Day {

    public Object part1(List<String> input) {
        long result = 0;
        for (String line : input) {
            result += getShortestInstructionLength(line);
        }
        return result;
    }

    public Object part2(List<String> input) {
        return getShortestInstructionLength(String.join("", input));
    }

    private static int getShortestInstructionLength(String barcode) {
        int shortestInstructionLength = Integer.MAX_VALUE;
        for (int instructionLength = 1; instructionLength <= barcode.length(); instructionLength++) {
            if (isPossible(barcode, instructionLength)) {
                shortestInstructionLength = instructionLength;
                break;
            }
        }
        return shortestInstructionLength;
    }

    private static boolean isPossible(String barcode, int instructionLength) {
        String instruction = barcode.substring(0, instructionLength);
        for (int instructionIndex = 0; instructionIndex < instructionLength; instructionIndex++) {
            for (int i = 0; i <= barcode.length() / instructionLength; i++) {
                int barcodeIndex = i * instructionLength + instructionIndex;
                if (barcodeIndex < barcode.length()) {
                    char barcodeChar = barcode.charAt(barcodeIndex);
                    char instructionChar = instruction.charAt(instructionIndex);

                    if (instructionChar != barcodeChar && '?' != instructionChar && '?' != barcodeChar) {
                        return false;
                    }
                    if (instructionChar == '?') {
                        instruction = instruction.substring(0, instructionIndex) + barcodeChar + instruction.substring(instructionIndex + 1);
                    }
                }
            }
        }
        return true;
    }

}
