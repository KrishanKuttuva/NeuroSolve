
package com.neurosolve;

import com.neurosolve.solver.Constraint;
import com.neurosolve.solver.ConstraintSolver;
import com.neurosolve.solver.ProblemDefinition;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class UnsatCoreTest {

    @Test
    void shouldIdentifyConflictingConstraints() {

        ProblemDefinition problem = new ProblemDefinition(
            List.of("x"),
            List.of(
                new Constraint(Map.of("x", 1), ">", 10),
                new Constraint(Map.of("x", 1), "<", 5)
            )
        );

        ConstraintSolver solver = new ConstraintSolver();

        Map<String, String> result = solver.solve(problem);

        assertEquals("UNSATISFIABLE", result.get("status"));

        List<Map<String, Object>> core =
            solver.findUnsatCore(problem);

        assertEquals(2, core.size());

        assertTrue(
            core.stream().anyMatch(
                item -> item.get("index").equals(0)
            )
        );

        assertTrue(
            core.stream().anyMatch(
                item -> item.get("index").equals(1)
            )
        );
    }

    @Test
    void shouldReturnEmptyCoreForSatisfiableProblem() {

        ProblemDefinition problem = new ProblemDefinition(
            List.of("x"),
            List.of(
                new Constraint(Map.of("x", 1), ">", 5),
                new Constraint(Map.of("x", 1), "<", 10)
            )
        );

        ConstraintSolver solver = new ConstraintSolver();

        List<Map<String, Object>> core =
            solver.findUnsatCore(problem);

        assertTrue(core.isEmpty());
    }
}
