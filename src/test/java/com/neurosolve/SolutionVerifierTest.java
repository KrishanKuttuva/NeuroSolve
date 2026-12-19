
package com.neurosolve;

import com.neurosolve.solver.Constraint;
import com.neurosolve.solver.ProblemDefinition;
import com.neurosolve.solver.SolutionVerifier;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class SolutionVerifierTest {

    private final SolutionVerifier verifier =
        new SolutionVerifier();

    @Test
    void shouldVerifyValidSolution() {

        ProblemDefinition problem = new ProblemDefinition(
            List.of("x", "y", "z"),
            List.of(
                new Constraint(Map.of("x", 1, "y", 1, "z", 1), "==", 75),
                new Constraint(Map.of("x", 1, "y", -1), ">", 0),
                new Constraint(Map.of("y", 1, "z", -1), ">", 0),
                new Constraint(Map.of("x", 1), ">", 0),
                new Constraint(Map.of("y", 1), ">", 0),
                new Constraint(Map.of("z", 1), ">", 0)
            )
        );

        Map<String, String> solution = Map.of(
            "x", "26",
            "y", "25",
            "z", "24"
        );

        Map<String, Object> result =
            verifier.verify(problem, solution);

        assertEquals(true, result.get("verified"));
        assertEquals(6, ((List<?>) result.get("checks")).size());
    }

    @Test
    void shouldRejectInvalidSolution() {

        ProblemDefinition problem = new ProblemDefinition(
            List.of("x", "y"),
            List.of(
                new Constraint(Map.of("x", 1, "y", 1), "==", 20),
                new Constraint(Map.of("x", 1, "y", -1), ">", 0)
            )
        );

        Map<String, String> solution = Map.of(
            "x", "8",
            "y", "12"
        );

        Map<String, Object> result =
            verifier.verify(problem, solution);

        assertEquals(false, result.get("verified"));
    }

    @Test
    void shouldRejectMissingVariableValue() {

        ProblemDefinition problem = new ProblemDefinition(
            List.of("x", "y"),
            List.of(
                new Constraint(Map.of("x", 1, "y", 1), "==", 20)
            )
        );

        Map<String, String> solution = Map.of("x", "10");

        assertThrows(
            IllegalArgumentException.class,
            () -> verifier.verify(problem, solution)
        );
    }

    @Test
    void shouldHandleLargeIntegerValues() {

        ProblemDefinition problem = new ProblemDefinition(
            List.of("x"),
            List.of(
                new Constraint(Map.of("x", 1), ">", 0)
            )
        );

        Map<String, String> solution = Map.of(
            "x", "999999999999999999999999999"
        );

        Map<String, Object> result =
            verifier.verify(problem, solution);

        assertEquals(true, result.get("verified"));
    }

    @Test
    void shouldVerifyAllSupportedOperators() {

        ProblemDefinition problem = new ProblemDefinition(
            List.of("x"),
            List.of(
                new Constraint(Map.of("x", 1), "==", 10),
                new Constraint(Map.of("x", 1), "!=", 5),
                new Constraint(Map.of("x", 1), ">", 5),
                new Constraint(Map.of("x", 1), "<", 15),
                new Constraint(Map.of("x", 1), ">=", 10),
                new Constraint(Map.of("x", 1), "<=", 10)
            )
        );

        Map<String, String> solution = Map.of("x", "10");

        Map<String, Object> result =
            verifier.verify(problem, solution);

        assertEquals(true, result.get("verified"));
        assertEquals(6, ((List<?>) result.get("checks")).size());
    }
}
