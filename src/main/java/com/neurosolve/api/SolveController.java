
package com.neurosolve.api;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import com.neurosolve.ai.OllamaService;
import com.neurosolve.solver.Constraint;
import com.neurosolve.solver.ConstraintSolver;
import com.neurosolve.solver.OptimizationSolver;
import com.neurosolve.solver.MathematicalComputationEngine;
import com.neurosolve.solver.ProblemDefinition;
import com.neurosolve.solver.SolutionVerifier;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.LinkedHashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@RestController
@RequestMapping("/api")
public class SolveController {

    private final ConstraintSolver solver = new ConstraintSolver();

    private final SolutionVerifier verifier =
            new SolutionVerifier();

    private final OptimizationSolver optimizationSolver =
            new OptimizationSolver();

    private final MathematicalComputationEngine computationEngine =
            new MathematicalComputationEngine();

    private final OllamaService ollamaService;
    private final ObjectMapper objectMapper;

    public SolveController(
            OllamaService ollamaService,
            ObjectMapper objectMapper) {

        this.ollamaService = ollamaService;
        this.objectMapper = objectMapper;
    }

    // ==========================================
    // NATURAL LANGUAGE INTERPRETATION
    // ==========================================

    @PostMapping("/interpret")
    public Map<String, Object> interpret(
            @RequestBody NaturalLanguageRequest request) {

        if (request == null ||
                request.problem() == null ||
                request.problem().isBlank()) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Problem description cannot be empty"
            );
        }

        Map<String, Object> computation;

        try {
            computation = detectComputation(request.problem());

        } catch (IllegalArgumentException exception) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    exception.getMessage()
            );
        }

        if (computation != null) {

            Map<String, Object> response =
                    new LinkedHashMap<>();

            response.put("type", "COMPUTATION");
            response.put("originalProblem", request.problem());
            response.put("result", computation);

            return response;
        }

        try {

            String aiResponse =
                    ollamaService.interpretProblem(request.problem());

            JsonNode json =
                    objectMapper.readTree(aiResponse);

            if (json.has("error")) {

                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        json.get("error").asText()
                );
            }

            ProblemRequest interpretation =
                    objectMapper.treeToValue(
                            json,
                            ProblemRequest.class
                    );

            validateProblem(interpretation);

            Map<String, Object> response =
                    new LinkedHashMap<>();

            response.put("originalProblem", request.problem());
            response.put("interpretation", interpretation);

            return response;

        } catch (JsonProcessingException exception) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_GATEWAY,
                    "AI returned invalid problem JSON",
                    exception
            );
        }
    }

    // ==========================================
    // CONFIRMED CONSTRAINT SOLVING
    // ==========================================

    @PostMapping("/solve/confirmed")
    public Map<String, Object> solveConfirmed(
            @RequestBody ProblemRequest request) {

        validateProblem(request);

        ProblemDefinition problem =
                buildProblem(request);

        Map<String, String> solution =
                solver.solve(problem);

        Map<String, Object> verification = null;

        List<Map<String, Object>> unsatCore =
                List.of();

        String status = solution.get("status");

        if ("SATISFIABLE".equals(status)) {

            verification =
                    verifier.verify(problem, solution);

            solution.put(
                    "verified",
                    verification.get("verified").toString()
            );

            if (Boolean.FALSE.equals(
                    verification.get("verified"))) {

                solution.put(
                        "status",
                        "VERIFICATION_FAILED"
                );
            }

        } else if ("UNSATISFIABLE".equals(status)) {

            unsatCore =
                    solver.findUnsatCore(problem);
        }

        Map<String, Object> response =
                new LinkedHashMap<>();

        response.put("interpretation", request);
        response.put("solution", solution);
        response.put("verification", verification);
        response.put("unsatCore", unsatCore);

        return response;
    }

    // ==========================================
    // OPTIMIZATION
    // ==========================================

    @PostMapping("/optimize")
    public Map<String, Object> optimize(
            @RequestBody OptimizationRequest request) {

        if (request == null ||
                request.problem() == null ||
                request.objectiveCoefficients() == null ||
                request.optimizationType() == null) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Problem, objective and optimization type are required"
            );
        }

        if (!"MINIMIZE".equals(request.optimizationType()) &&
                !"MAXIMIZE".equals(request.optimizationType())) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Optimization type must be MINIMIZE or MAXIMIZE"
            );
        }

        if (request.objectiveCoefficients().isEmpty()) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Objective coefficients cannot be empty"
            );
        }

        validateProblem(request.problem());

        Map<String, Object> result =
                optimizationSolver.optimize(
                        buildProblem(request.problem()),
                        request.objectiveCoefficients(),
                        request.optimizationType()
                );

        Map<String, Object> response =
                new LinkedHashMap<>();

        response.put("optimization", result);
        response.put(
                "objectiveCoefficients",
                request.objectiveCoefficients()
        );
        response.put(
                "optimizationType",
                request.optimizationType()
        );

        return response;
    }

    // ==========================================
    // DIRECT MATHEMATICAL COMPUTATION
    // ==========================================

    @PostMapping("/compute")
    public Map<String, Object> compute(
            @RequestBody ComputationRequest request) {

        if (request == null ||
                request.operation() == null ||
                request.n() == null) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Operation and input are required"
            );
        }

        try {

            return computationEngine.compute(
                    request.operation(),
                    request.n()
            );

        } catch (IllegalArgumentException exception) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    exception.getMessage()
            );
        }
    }

    // ==========================================
    // NATURAL LANGUAGE COMPUTATION DETECTION
    // ==========================================

    private Map<String, Object> detectComputation(
            String problem) {

        String text =
                problem.toLowerCase(Locale.ROOT);

        Matcher matcher =
                Pattern.compile("\\b(\\d+)\\b").matcher(text);

        if (!matcher.find()) {
            return null;
        }

        int n;

        try {

            n = Integer.parseInt(matcher.group(1));

        } catch (NumberFormatException exception) {

            return null;
        }

        String operation = null;

        // PERFECT SQUARES

        if (text.contains("perfect square") ||
                text.contains("sum of squares") ||
                text.contains("squares")) {

            if (text.contains("sum") ||
                    text.contains("total")) {

                operation = "PERFECT_SQUARES_SUM";

            } else if (text.contains("first") ||
                    text.contains("sequence") ||
                    text.contains("list")) {

                operation = "PERFECT_SQUARES_SEQUENCE";

            } else {

                operation = "PERFECT_SQUARE";
            }

        }

        // FIBONACCI

        else if (text.contains("fibonacci")) {

            if (text.contains("sum") ||
                    text.contains("add")) {

                operation = "FIBONACCI_SUM";

            } else {

                operation = "FIBONACCI_SEQUENCE";
            }
        }

        // FACTORIAL

        else if (text.contains("factorial")) {

            operation = "FACTORIAL";
        }

        if (operation == null) {
            return null;
        }

        // Return only the computation result.
        // The /interpret endpoint wraps it in the response.

        return computationEngine.compute(operation, n);
    }

    // ==========================================
    // PROBLEM VALIDATION
    // ==========================================

    private void validateProblem(ProblemRequest request) {

        if (request == null ||
                request.variables() == null ||
                request.variables().isEmpty() ||
                request.constraints() == null ||
                request.constraints().isEmpty()) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Variables and constraints are required"
            );
        }

        Set<String> variableSet =
                new HashSet<>();

        for (String variable : request.variables()) {

            if (variable == null ||
                    !variable.matches(
                            "[a-zA-Z][a-zA-Z0-9_]*"
                    ) ||
                    !variableSet.add(variable)) {

                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Invalid or duplicate variable"
                );
            }
        }

        for (ConstraintRequest constraint :
                request.constraints()) {

            if (constraint == null ||
                    constraint.coefficients() == null ||
                    constraint.coefficients().isEmpty() ||
                    constraint.operator() == null ||
                    constraint.rightHandSide() == null) {

                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Incomplete constraint"
                );
            }

            if (!List.of(
                    "==", "!=", ">", "<", ">=", "<="
            ).contains(constraint.operator())) {

                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Unsupported constraint operator"
                );
            }

            for (Map.Entry<String, Integer> entry :
                    constraint.coefficients().entrySet()) {

                if (entry.getKey() == null ||
                        !variableSet.contains(entry.getKey()) ||
                        entry.getValue() == null) {

                    throw new ResponseStatusException(
                            HttpStatus.BAD_REQUEST,
                            "Invalid constraint variable or coefficient"
                    );
                }
            }
        }
    }

    // ==========================================
    // BUILD PROBLEM DEFINITION
    // ==========================================

    private ProblemDefinition buildProblem(
            ProblemRequest request) {

        return new ProblemDefinition(
                request.variables(),

                request.constraints().stream()
                        .map(c -> new Constraint(
                                c.coefficients(),
                                c.operator(),
                                c.rightHandSide()
                        ))
                        .toList()
        );
    }

    // ==========================================
    // REQUEST RECORDS
    // ==========================================

    public record NaturalLanguageRequest(
            String problem
    ) {}

    public record ProblemRequest(
            List<String> variables,
            List<ConstraintRequest> constraints
    ) {}

    public record ConstraintRequest(
            Map<String, Integer> coefficients,
            String operator,
            Integer rightHandSide
    ) {}

    public record OptimizationRequest(
            ProblemRequest problem,
            Map<String, Integer> objectiveCoefficients,
            String optimizationType
    ) {}

    public record ComputationRequest(
            String operation,
            Integer n
    ) {}
}
