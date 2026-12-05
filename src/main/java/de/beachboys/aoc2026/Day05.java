package de.beachboys.aoc2026;

import de.beachboys.Day;

import java.util.*;
import java.util.function.Predicate;
import java.util.regex.Pattern;

public class Day05 extends Day {

    public Object part1(List<String> input) {
        List<String> buttons = parseButtons(input);

        Set<Long> numbers = new HashSet<>();
        numbers.add(0L);
        for (int i = 0; i < 3; i++) {
            pressAnyButtonForAllNumbers(numbers, buttons, result -> true);
        }
        return numbers.stream().reduce(0L, Long::sum);
    }

    public Object part2(List<String> input) {
        List<String> buttons = parseButtons(input);

        Set<Long> numbers = new HashSet<>();
        numbers.add(0L);
        boolean newNumbersAdded = true;
        while (newNumbersAdded) {
            newNumbersAdded = pressAnyButtonForAllNumbers(numbers, buttons, result -> result < 10000L);
        }
        return numbers.stream().reduce(0L, Long::sum);
    }

    private boolean pressAnyButtonForAllNumbers(Set<Long> numbers, List<String> buttons, Predicate<Long> onlyAddIf) {
        boolean newNumbersAdded = false;
        List<Long> numbersAsCopiedList = new ArrayList<>(numbers);
        for (long number : numbersAsCopiedList) {
            for (String button : buttons) {
                long result = pressButton(button, number);
                if (onlyAddIf.test(result)) {
                    newNumbersAdded |= numbers.add(result);
                }
            }
        }
        return newNumbersAdded;
    }

    private long pressButton(String button, long number) {
        if ("bksp".equals(button)) {
            return number / 10;
        } else if ("oct".equals(button)) {
            return Long.parseLong(Long.toOctalString(number));
        } else if (button.contains("->")) {
            String[] replacement = button.split("->");
            String numberAsString = Long.toString(number);
            return Long.parseLong(numberAsString.replaceAll(replacement[0], replacement[1]));
        } else if (button.startsWith("/")) {
            return number / Long.parseLong(button.substring(1));
        } else if (button.startsWith("*")) {
            return number * Long.parseLong(button.substring(1));
        } else {
            return number * 10 + Long.parseLong(button);
        }
    }

    private static List<String> parseButtons(List<String> input) {
        List<String> buttons = new ArrayList<>();
        String[] buttonsWithBrackets = input.getFirst().split(Pattern.quote(" "));
        for (String buttonWithBrackets : buttonsWithBrackets) {
            String buttonInstruction = buttonWithBrackets.substring(1, buttonWithBrackets.length() - 1);
            buttons.add(buttonInstruction);
        }
        return buttons;
    }

}
