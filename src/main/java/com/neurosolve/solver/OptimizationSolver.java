
package com.neurosolve.solver;

import com.microsoft.z3.*;

import java.util.LinkedHashMap;
import java.util.Map;

public class OptimizationSolver {

    public Map<String, Object> optimize(
            ProblemDefinition problem,
            Map<String, Integer> objectiveCoefficients,
            String optimizationType) {

        Map<String, Object> result = new LinkedHashMap<>();

        if (!"MINIMIZE".equals(optimizationType)
                && !"MAXIMIZE".equals(optimizationType)) {
            throw new IllegalArgumentException(
                "Optimization type must be MINIMIZE or MAXIMIZE"
            );
        }

        if (objectiveCoefficients == null
                || objectiveCoefficients.isEmpty()) {
            throw new IllegalArgumentException(
                "Objective coefficients cannot be empty"
            );
        }

        for (String variable : objectiveCoefficients.keySet()) {
            if (!problem.getVariables().contains(variable)) {
                throw new IllegalArgumentException(
                    "Unknown objective variable: " + variable
                );
            }
        }

        try (Context context = new Context()) {

            Map<String, IntExpr> variables = new LinkedHashMap<>();

            for (String variable : problem.getVariables()) {
                variables.put(
                    variable,
                    context.mkIntConst(variable)
                );
            }

            Optimize optimizer = context.mkOptimize();

            // Add existing constraints
            for (Constraint constraint : problem.getConstraints()) {

                ArithExpr<IntSort> lhs = context.mkInt(0);

                for (Map.Entry<String, Integer> entry :
                        constraint.getCoefficients().entrySet()) {

                    IntExpr variable = variables.get(entry.getKey());

                    if (variable == null) {
                        throw new IllegalArgumentException(
                            "Unknown constraint variable: " + entry.getKey()
                        );
                    }

                    ArithExpr<IntSort> term =
                        context.mkMul(
                            context.mkInt(entry.getValue()),
                            variable
                        );

                    lhs = context.mkAdd(lhs, term);
                }

                IntExpr rhs =
                    context.mkInt(constraint.getRightHandSide());

                BoolExpr expression = switch (constraint.getOperator()) {
                    case "==" -> context.mkEq(lhs, rhs);
                    case "!=" -> context.mkNot(context.mkEq(lhs, rhs));
                    case ">" -> context.mkGt(lhs, rhs);
                    case "<" -> context.mkLt(lhs, rhs);
                    case ">=" -> context.mkGe(lhs, rhs);
                    case "<=" -> context.mkLe(lhs, rhs);
                    default -> throw new IllegalArgumentException(
                        "Unsupported operator: " + constraint.getOperator()
                    );
                };

                optimizer.Add(expression);
            }

            // Construct objective expression
            ArithExpr<IntSort> objective =
                context.mkInt(0);

            for (Map.Entry<String, Integer> entry :
                    objectiveCoefficients.entrySet()) {

                ArithExpr<IntSort> term =
                    context.mkMul(
                        context.mkInt(entry.getValue()),
                        variables.get(entry.getKey())
                    );

                objective = context.mkAdd(objective, term);
            }

            // Set optimization direction
            if ("MINIMIZE".equals(optimizationType)) {
                optimizer.MkMinimize(objective);
            } else {
                optimizer.MkMaximize(objective);
            }

            Status status = optimizer.Check();

            result.put("status", status.toString());

            if (status == Status.SATISFIABLE) {

                Model model = optimizer.getModel();

                Map<String, String> assignments =
                    new LinkedHashMap<>();

                for (Map.Entry<String, IntExpr> entry :
                        variables.entrySet()) {

                    assignments.put(
                        entry.getKey(),
                        model.eval(entry.getValue(), true).toString()
                    );
                }

                result.put("assignments", assignments);

                result.put(
                    "objectiveValue",
                    model.eval(objective, true).toString()
                );

            } else if (status == Status.UNKNOWN) {
                result.put("reason", optimizer.getReasonUnknown());
            }

            return result;
        }
    }
}
