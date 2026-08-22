# Factory Method

A UI toolkit has to run on two platforms: a desktop windowing system and a web page. Each platform draws its own kind of clickable control. An application should be able to show a window that creates the right control for its platform and then draws that control. When someone clicks, the control should react.

You should be able to add a third platform later without rewriting the window's drawing logic. A single `if (platform)` switch that returns a control is not the structure this exercise is after.

## What to do

1. Draw the types and relationships in [`structure.mmd`](structure.mmd). Use the names that make sense from this story. The checker scores relationships, not labels.
2. Run the structure check from the lab root (honor system — do this before you implement):

   ```bash
   ./check-structure factory-method
   ```

3. When the check passes, open [`implementation.md`](implementation.md). That file publishes the canonical names and operations the tests import.
4. Create those types under `src/main/java/` and implement them.
5. Run the exercise tests:

   ```bash
   mvn -f factory-method/pom.xml test
   ```

If you want help, open [`../solutions/factory-method`](../solutions/factory-method). There is no other hint.
