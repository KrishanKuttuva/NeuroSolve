
package com.neurosolve.solver;

import java.math.BigInteger;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import org.springframework.stereotype.Service;

@Service
public class MathematicalComputationEngine {

    public Map<String, Object> compute(String operation, int n) {

        if (operation == null || operation.isBlank()) {
            throw new IllegalArgumentException("Operation is required.");
        }

        if (n < 0 || n > 1000) {
            throw new IllegalArgumentException(
                    "Input must be between 0 and 1000."
            );
        }

        Map<String, Object> result = new LinkedHashMap<>();

        String normalizedOperation =
                operation.toUpperCase(Locale.ROOT);

        result.put("operation", normalizedOperation);
        result.put("input", n);

        switch (normalizedOperation) {

            case "FIBONACCI_SUM" -> {

                BigInteger a = BigInteger.ZERO;
                BigInteger b = BigInteger.ONE;
                BigInteger sum = BigInteger.ZERO;

                for (int i = 0; i < n; i++) {
                    sum = sum.add(a);

                    BigInteger next = a.add(b);
                    a = b;
                    b = next;
                }

                result.put("result", sum.toString());
                result.put("description",
                        "Sum of the first " + n + " Fibonacci numbers.");
            }

            case "FIBONACCI_SEQUENCE" -> {

                BigInteger a = BigInteger.ZERO;
                BigInteger b = BigInteger.ONE;

                List<String> sequence = new ArrayList<>();

                for (int i = 0; i < n; i++) {
                    sequence.add(a.toString());

                    BigInteger next = a.add(b);
                    a = b;
                    b = next;
                }

                result.put("result", sequence);
                result.put("description",
                        "First " + n + " Fibonacci numbers.");
            }

            case "FACTORIAL" -> {

                BigInteger factorial = BigInteger.ONE;

                for (int i = 2; i <= n; i++) {
                    factorial = factorial.multiply(
                            BigInteger.valueOf(i)
                    );
                }

                result.put("result", factorial.toString());
                result.put("description", n + " factorial.");
            }

            case "PERFECT_SQUARES_SUM" -> {

                BigInteger sum = BigInteger.ZERO;

                for (int i = 1; i <= n; i++) {
                    BigInteger number = BigInteger.valueOf(i);

                    sum = sum.add(number.multiply(number));
                }

                result.put("result", sum.toString());
                result.put("description",
                        "Sum of the first " + n + " perfect squares.");
            }

            case "PERFECT_SQUARES_SEQUENCE" -> {

                List<String> squares = new ArrayList<>();

                for (int i = 1; i <= n; i++) {
                    BigInteger number = BigInteger.valueOf(i);

                    squares.add(
                            number.multiply(number).toString()
                    );
                }

                result.put("result", squares);
                result.put("description",
                        "First " + n + " perfect squares.");
            }

            case "PERFECT_SQUARE" -> {

                BigInteger number = BigInteger.valueOf(n);

                result.put("result",
                        number.multiply(number).toString());

                result.put("description",
                        "The " + n + "th perfect square.");
            }

            default -> throw new IllegalArgumentException(
                    "Unsupported operation: " + operation
            );
        }

        return result;
    }
}
