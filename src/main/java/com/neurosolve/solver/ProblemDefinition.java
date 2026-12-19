
package com.neurosolve.solver;

import java.util.List;

public class ProblemDefinition {

    private final List<String> variables;
    private final List<Constraint> constraints;

    public ProblemDefinition(
            List<String> variables,
            List<Constraint> constraints) {

        this.variables = List.copyOf(variables);
        this.constraints = List.copyOf(constraints);
    }

    public List<String> getVariables() {
        return variables;
    }

    public List<Constraint> getConstraints() {
        return constraints;
    }
}
