
package com.neurosolve.solver;

import java.util.Map;

public class Constraint {

    private final Map<String, Integer> coefficients;
    private final String operator;
    private final int rightHandSide;

    public Constraint(
            Map<String, Integer> coefficients,
            String operator,
            int rightHandSide) {

        this.coefficients = Map.copyOf(coefficients);
        this.operator = operator;
        this.rightHandSide = rightHandSide;
    }

    public Map<String, Integer> getCoefficients() {
        return coefficients;
    }

    public String getOperator() {
        return operator;
    }

    public int getRightHandSide() {
        return rightHandSide;
    }
}
