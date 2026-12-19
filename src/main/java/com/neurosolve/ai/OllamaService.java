
package com.neurosolve.ai;

import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.util.Map;

@Service
public class OllamaService {

    private final RestClient restClient =
        RestClient.create("http://localhost:11434");

    public String interpretProblem(String problem) {

        String prompt = """
            You are a precise mathematical statement translator.

            Convert the user's problem into JSON containing
            ONLY the explicitly stated variables and constraints.

            STRICT RULES:

            1. Translate each sentence into its own constraint.
            2. Never invent, infer, or derive additional constraints.
            3. Never combine variables that are not in the sentence.
            4. Never add a variable with coefficient 0.
            5. Never create a constraint with an empty coefficient map.
            6. Never create a constraint such as 0 > 0.
            7. Never repeat a constraint.
            8. Do not add redundant inequalities.
            9. Do not assume positivity unless explicitly stated.
            10. If positivity is stated, add exactly one constraint
                per variable: variable > 0.
            11. Preserve the exact direction of every inequality.
            12. All variables are integers.

            MATHEMATICAL TRANSLATION:

            x is greater than y:
            {"coefficients":{"x":1,"y":-1},
             "operator":">","rightHandSide":0}

            y is greater than z:
            {"coefficients":{"y":1,"z":-1},
             "operator":">","rightHandSide":0}

            x, y and z add up to 75:
            {"coefficients":{"x":1,"y":1,"z":1},
             "operator":"==","rightHandSide":75}

            x is positive:
            {"coefficients":{"x":1},
             "operator":">","rightHandSide":0}

            IMPORTANT EXAMPLE:

            Input:
            Three positive integer variables x, y and z must add
            up to 75. x must be greater than y, and y must be
            greater than z.

            Output must contain EXACTLY SIX constraints:
            - x + y + z == 75
            - x - y > 0
            - y - z > 0
            - x > 0
            - y > 0
            - z > 0

            Do not add x - z > 0 or any other derived constraint.

            OUTPUT FORMAT:
            Return ONLY valid JSON in this format:

            {
              "variables": ["x", "y", "z"],
              "constraints": [
                {
                  "coefficients": {"x": 1, "y": 1, "z": 1},
                  "operator": "==",
                  "rightHandSide": 75
                }
              ]
            }

            IMPORTANT:
            A problem is representable even if its constraints contradict
            each other or have no possible solution.

            Never return an error merely because:
            - Two inequalities contradict each other.
            - A variable has conflicting lower and upper bounds.
            - No assignment can satisfy all constraints.

            For example:

            Input:
            An integer variable x must be greater than 10 and less than 5.

            Output:
            {
            "variables": ["x"],
            "constraints": [
                {
                "coefficients": {"x": 1},
                "operator": ">",
                "rightHandSide": 10
                },
                {
                "coefficients": {"x": 1},
                "operator": "<",
                "rightHandSide": 5
                }
            ]
            }

            Let the constraint solver determine whether a problem is
            satisfiable. Your job is only to translate it.

            USER PROBLEM:
            """ + problem;

        try {
            Map<?, ?> response = restClient.post()
                .uri("/api/generate")
                .body(Map.of(
                    "model", "llama3.2:latest",
                    "prompt", prompt,
                    "stream", false,
                    "format", "json",
                    "options", Map.of(
                        "temperature", 0,
                        "num_predict", 512
                    )
                ))
                .retrieve()
                .body(Map.class);

            if (response == null ||
                    response.get("response") == null) {
                throw new IllegalStateException(
                    "Ollama returned an empty response"
                );
            }

            return response.get("response").toString();

        } catch (RestClientException e) {
            throw new IllegalStateException(
                "Could not communicate with Ollama. " +
                "Make sure Ollama is running.",
                e
            );
        }
    }
}
