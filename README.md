# Design Patterns Lab

Self-paced exercises for practicing design-pattern structure and implementation. There is no facilitator. Each exercise is its own scenario: identify the type structure first, then implement under the published names.

## Factory Method (first exercise)

Start here: [`factory-method/README.md`](factory-method/README.md).

1. Read the scenario (story only — no class names yet).
2. Draw the structure in `factory-method/structure.mmd`.
3. Check it (honor system; this does not block tests):

   ```bash
   ./check-structure factory-method
   ```

4. Open `factory-method/implementation.md` for canonical names and operations.
5. Implement under `factory-method/src/main/java/` and run:

   ```bash
   mvn -f factory-method/pom.xml test
   ```

6. If you want help, open [`solutions/factory-method`](solutions/factory-method).

The exercise module will not compile until you create the types the tests import. That is expected.

## Tools

```bash
mvn test                          # motif engine + Factory Method solution
./check-structure factory-method  # learner diagram against the exercise spec
```

The structure checker is shared. Scenario types are not: this exercise uses its own dialog/button types, not a lab-wide domain.
