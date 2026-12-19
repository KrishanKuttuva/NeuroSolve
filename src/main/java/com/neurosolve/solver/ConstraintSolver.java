
package com.neurosolve.solver;

import com.microsoft.z3.*;

import java.util.*;

public class ConstraintSolver {

    public Map<String, String> solve(ProblemDefinition problem) {

        Map<String, String> result = new HashMap<>();

        try (Context ctx = new Context()) {

            Map<String, IntExpr> variables = createVariables(ctx, problem);
            Solver solver = ctx.mkSolver();

            for (Constraint constraint : problem.getConstraints()) {
                solver.add(buildExpression(ctx, variables, constraint));
            }

            Status status = solver.check();
            result.put("status", status.toString());

            if (status == Status.SATISFIABLE) {

                Model model = solver.getModel();

                for (Map.Entry<String, IntExpr> entry :
                        variables.entrySet()) {

                    result.put(
                        entry.getKey(),
                        model.eval(entry.getValue(), true).toString()
                    );
                }

            } else if (status == Status.UNKNOWN) {

                result.put("reason", solver.getReasonUnknown());
            }
        }

        return result;
    }

    public List<Map<String, Object>> findUnsatCore(
            ProblemDefinition problem) {

        List<Map<String, Object>> unsatCore = new ArrayList<>();

        try (Context ctx = new Context()) {

            Map<String, IntExpr> variables = createVariables(ctx, problem);
            Solver solver = ctx.mkSolver();

            Map<String, Integer> trackerIndices = new HashMap<>();

            for (int i = 0; i < problem.getConstraints().size(); i++) {

                Constraint constraint = problem.getConstraints().get(i);

                BoolExpr expression =
                    buildExpression(ctx, variables, constraint);

                String trackerName = "constraint_" + i;
                BoolExpr tracker = ctx.mkBoolConst(trackerName);

                trackerIndices.put(trackerName, i);

                solver.assertAndTrack(expression, tracker);
            }

            Status status = solver.check();

            if (status != Status.UNSATISFIABLE) {
                return unsatCore;
            }

            for (BoolExpr tracker : solver.getUnsatCore()) {

                String trackerName = tracker.toString();
                Integer index = trackerIndices.get(trackerName);

                if (index == null) {
                    continue;
                }

                Constraint constraint =
                    problem.getConstraints().get(index);

                Map<String, Object> item = new LinkedHashMap<>();

                item.put("index", index);
                item.put("expression", formatConstraint(constraint));

                unsatCore.add(item);
            }
        }

        return unsatCore;
    }

    private Map<String, IntExpr> createVariables(
            Context ctx,
            ProblemDefinition problem) {

        Map<String, IntExpr> variables = new HashMap<>();

        for (String name : problem.getVariables()) {

            if (variables.containsKey(name)) {
                throw new IllegalArgumentException(
                    "Duplicate variable: " + name
                );
            }

            variables.put(name, ctx.mkIntConst(name));
        }

        return variables;
    }

    private BoolExpr buildExpression(
            Context ctx,
            Map<String, IntExpr> variables,
            Constraint constraint) {

        ArithExpr<?>[] terms =
            new ArithExpr<?>[constraint.getCoefficients().size()];

        int index = 0;

        for (Map.Entry<String, Integer> entry :
                constraint.getCoefficients().entrySet()) {

            IntExpr variable = variables.get(entry.getKey());

            if (variable == null) {
                throw new IllegalArgumentException(
                    "Unknown variable: " + entry.getKey()
                );
            }

            terms[index++] = ctx.mkMul(
                ctx.mkInt(entry.getValue()),
                variable
            );
        }

        ArithExpr<?> lhs = ctx.mkAdd(terms);
        ArithExpr<?> rhs = ctx.mkInt(constraint.getRightHandSide());

        return switch (constraint.getOperator()) {

            case "==" -> ctx.mkEq(lhs, rhs);
            case "!=" -> ctx.mkNot(ctx.mkEq(lhs, rhs));
            case ">"  -> ctx.mkGt(lhs, rhs);
            case "<"  -> ctx.mkLt(lhs, rhs);
            case ">=" -> ctx.mkGe(lhs, rhs);
            case "<=" -> ctx.mkLe(lhs, rhs);

            default -> throw new IllegalArgumentException(
                "Unsupported operator: " + constraint.getOperator()
            );
        };
    }

    private String formatConstraint(Constraint constraint) {

        StringBuilder expression = new StringBuilder();

        for (Map.Entry<String, Integer> entry :
                constraint.getCoefficients().entrySet()) {

            if (expression.length() > 0 && entry.getValue() >= 0) {
                expression.append(" + ");
            } else if (expression.length() > 0) {
                expression.append(" ");
            }

            expression.append(entry.getValue())
                      .append("*")
                      .append(entry.getKey());
        }

        expression.append(" ")
                  .append(constraint.getOperator())
                  .append(" ")
                  .append(constraint.getRightHandSide());

        return expression.toString();
    }
}
