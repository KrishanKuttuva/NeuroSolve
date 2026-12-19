
package com.neurosolve;

import com.neurosolve.solver.*;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class Z3SolverTest {

    @Test
    void shouldSolveDynamicConstraints() {

        Constraint constraint1 = new Constraint(
            Map.of("x", 1, "y", 1),
            "==",
            20
        );

        Constraint constraint2 = new Constraint(
            Map.of("x", 1, "y", -1),
            ">=",
            4
        );

        ProblemDefinition problem = new ProblemDefinition(
            List.of("x", "y"),
            List.of(constraint1, constraint2)
        );

        ConstraintSolver solver = new ConstraintSolver();

        Map<String, String> result = solver.solve(problem);

        System.out.println("NEUROSOLVE RESULT");
        System.out.println("=================");
        System.out.println(result);

        assertEquals("SATISFIABLE", result.get("status"));
        assertNotNull(result.get("x"));
        assertNotNull(result.get("y"));
    }
}
