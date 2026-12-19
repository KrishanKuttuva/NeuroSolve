
package com.neurosolve.solver;

import java.math.BigInteger;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class SolutionVerifier {

    public Map<String, Object> verify(
            ProblemDefinition problem,
            Map<String, String> solution) {

        List<Map<String, Object>> checks = new ArrayList<>();
        boolean allValid = true;

        for (Constraint constraint : problem.getConstraints()) {

            BigInteger lhs = BigInteger.ZERO;

            for (Map.Entry<String, Integer> entry :
                    constraint.getCoefficients().entrySet()) {

                String value = solution.get(entry.getKey());

                if (value == null) {
                    throw new IllegalArgumentException(
                        "Missing solution value for: " + entry.getKey()
                    );
                }

                BigInteger variableValue = new BigInteger(value);

                lhs = lhs.add(
                    variableValue.multiply(
                        BigInteger.valueOf(entry.getValue())
                    )
                );
            }

            BigInteger rhs = BigInteger.valueOf(
                constraint.getRightHandSide()
            );

            int comparison = lhs.compareTo(rhs);

            boolean valid = switch (constraint.getOperator()) {
                case "==" -> comparison == 0;
                case "!=" -> comparison != 0;
                case ">"  -> comparison > 0;
                case "<"  -> comparison < 0;
                case ">=" -> comparison >= 0;
                case "<=" -> comparison <= 0;
                default -> false;
            };

            if (!valid) {
                allValid = false;
            }

            Map<String, Object> check = new HashMap<>();
            check.put("leftHandSide", lhs.toString());
            check.put("operator", constraint.getOperator());
            check.put("rightHandSide", rhs.toString());
            check.put("valid", valid);

            checks.add(check);
        }

        Map<String, Object> result = new HashMap<>();
        result.put("verified", allValid);
        result.put("checks", checks);

        return result;
    }
}
