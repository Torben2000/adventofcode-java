package de.beachboys.aoc2026;

import com.microsoft.z3.*;
import de.beachboys.Day;

import java.util.*;
import java.util.regex.Pattern;

public class Day07 extends Day {

    private final Map<String, RealExpr> xValues = new HashMap<>();
    private final Map<String, RealExpr> yValues = new HashMap<>();
    private Context z3Context;
    private Solver z3Solver;

    public Object part1(List<String> input) {
        return solve(input, "SHOVEL");
    }

    public Object part2(List<String> input) {
        return solve(input, "X");
    }

    private String solve(List<String> input, String idToFInd) {
        resetContext();

        for (String line : input) {
            String[] idAndInstruction = line.split(Pattern.quote(" "), 2);
            String id = idAndInstruction[0];
            String instruction = idAndInstruction[1];

            if (instruction.startsWith("is at ")) {
                String[] pos = instruction.substring("is at ".length()).split(",");
                RatNum xPos = z3Context.mkReal(Integer.parseInt(pos[0]));
                RatNum yPos = z3Context.mkReal(Integer.parseInt(pos[1]));
                addEq(getXVar(id), xPos);
                addEq(getYVar(id), yPos);
            } else if (instruction.startsWith("is between ")) {
                String[] others = instruction.substring("is between ".length()).split(" and ");

                var sumX = z3Context.mkAdd(getXVar(others[0]), getXVar(others[1]));
                var mulX = z3Context.mkMul(getXVar(id), z3Context.mkReal(2));
                addEq(sumX, mulX);
                var sumY = z3Context.mkAdd(getYVar(others[0]), getYVar(others[1]));
                var mulY = z3Context.mkMul(getYVar(id), z3Context.mkReal(2));
                addEq(sumY, mulY);
            } else if (instruction.contains(" from ")) {
                String[] deltaAndOther = instruction.substring("is ".length()).split(" from ");
                String[] delta = deltaAndOther[0].split(",");

                var sumX = z3Context.mkAdd(getXVar(deltaAndOther[1]), z3Context.mkReal(Integer.parseInt(delta[0])));
                addEq(getXVar(id), sumX);
                var sumY = z3Context.mkAdd(getYVar(deltaAndOther[1]), z3Context.mkReal(Integer.parseInt(delta[1])));
                addEq(getYVar(id), sumY);
            }
        }

        if (Status.SATISFIABLE.equals(z3Solver.check())) {
            Model z3Model = z3Solver.getModel();
            return z3Model.eval(getXVar(idToFInd), false) + "," + z3Model.eval(getYVar(idToFInd), false);
        }

        throw new IllegalArgumentException();
    }

    private void resetContext() {
        z3Context = new Context();
        z3Solver = z3Context.mkSolver();
        xValues.clear();
        yValues.clear();
    }

    private void addEq(ArithExpr<RealSort> x, ArithExpr<RealSort> y) {
        z3Solver.add(z3Context.mkEq(x, y));
    }

    private RealExpr getYVar(String id) {
        return getVar(yValues, id, "_Y");
    }

    private RealExpr getXVar(String id) {
        return getVar(xValues, id, "_X");
    }

    private RealExpr getVar(Map<String, RealExpr> map, String id, String suffix) {
        if (!map.containsKey(id)) {
            map.put(id, z3Context.mkRealConst(id + suffix));
        }
        return map.get(id);
    }



}
