# NeuroSolve

# NeuroSolve

**AI-Assisted Mathematical Reasoning and Constraint Optimization**

NeuroSolve is a locally powered mathematical reasoning system that combines Large Language Models (LLMs) with formal constraint solving to interpret and solve structured mathematical problems.

It converts natural-language problem descriptions into structured mathematical constraints, solves them using the Z3 SMT solver, and independently verifies the resulting assignments.

The project also supports mathematical computations and image-based extraction of mathematical problems.

## Features

- **Natural Language Interpretation:** Uses a locally hosted LLM through Ollama to convert written problem descriptions into structured variables and constraints.
- **Constraint Solving:** Uses the Z3 SMT solver to determine whether a system of constraints is satisfiable.
- **Solution Verification:** Independently evaluates computed assignments against the original constraints.
- **Unsatisfiable Core Detection:** Identifies conflicting constraints when a problem has no valid solution.
- **Optimization:** Supports minimization and maximization of linear objective functions under defined constraints.
- **Mathematical Computations:** Supports Fibonacci sequences and sums, factorials, and perfect-square calculations.
- **Image-Based Problem Extraction:** Uses a local vision-language model to extract mathematical problems from uploaded images.
- **Human-in-the-Loop Interpretation:** Allows users to review the AI-generated mathematical representation before submitting it to the solver.

## Architecture

NeuroSolve separates language interpretation from mathematical computation.

```text
                 User Input
                     |
          +----------+----------+
          |                     |
     Text Input            Image Input
          |                     |
          |                Vision Model
          |                     |
          +----------+----------+
                     |
             Problem Interpretation
                     |
              Structured Model
                     |
              User Confirmation
                     |
              Constraint Solver
                  (Z3)
                     |
             Solution / UNSAT
                     |
             Independent Verifier
                     |
                Final Result
```

The language model interprets the problem, while Z3 performs deterministic constraint solving. A separate verification component checks whether the returned assignment satisfies the encoded constraints.

## Technology Stack

| Component | Technology |
|---|---|
| Backend | Java 25 |
| Framework | Spring Boot 3.5.7 |
| Build Tool | Maven |
| Constraint Solver | Z3 SMT Solver |
| Language Model | Ollama |
| Vision Model | Qwen2.5-VL 3B |
| Frontend | HTML, CSS, JavaScript |
| Testing | JUnit |

## Getting Started

### Prerequisites

Install the following:

- Java 25
- Maven
- Ollama

Pull the required local models:

```bash
ollama pull llama3.2
ollama pull qwen2.5vl:3b
```

Ensure Ollama is running before starting the application.

### Clone the Repository

```bash
git clone https://github.com/KrishanKuttuva/NeuroSolve.git
cd NeuroSolve
```

### Run the Application

```bash
mvn spring-boot:run
```

Open the application in your browser:

```text
http://localhost:8080
```

## API Endpoints

| Endpoint | Method | Purpose |
|---|---|---|
| `/api/interpret` | POST | Interpret natural-language mathematical problems |
| `/api/solve/confirmed` | POST | Solve user-confirmed constraint models |
| `/api/optimize` | POST | Optimize a linear objective function |
| `/api/compute` | POST | Perform supported mathematical computations |
| `/api/analyze-image` | POST | Extract mathematical content from images |

## Testing

Run the test suite using:

```bash
mvn test
```

The project includes tests for constraint solving, solution verification, and unsatisfiable-core detection.

## Design Principles

- **Local-first AI:** Uses locally hosted models rather than paid external AI APIs.
- **Separation of Concerns:** Language interpretation, constraint solving, and verification are handled by separate components.
- **Deterministic Validation:** Solver outputs are independently checked against the encoded constraints.
- **Human Oversight:** Users can review the interpreted mathematical model before solving.

## Project Status

NeuroSolve is an ongoing project exploring the integration of local AI models with formal methods and computational reasoning.

---

**Author:** Krishan Kuttuva Ravikanth

**GitHub:** [KrishanKuttuva](https://github.com/KrishanKuttuva)