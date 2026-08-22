# Design Patterns Lab

A collection of self-paced exercises for practicing design-pattern structure and implementation. There is no facilitator.

## Language

**Exercise**:
An isolated practice unit for one design pattern. The learner reads a scenario, draws structure, checks it, opens the implementation contract, then implements.
_Avoid_: Workshop, kata, challenge, slice

**Scenario**:
The problem story for an exercise, written with prose verbs and no class names or method signatures.
_Avoid_: Narrative, domain, prompt

**Implementation contract**:
The canonical names and operations the learner must implement so tests can compile. Published after they identify structure.
_Avoid_: Method contract, API spec

**Structure**:
The types and relationships of a design pattern as the learner maps them from a scenario.
_Avoid_: Architecture (for this meaning), role map, worksheet

**Motif**:
A reusable relationship shape the checker can detect. The catalog is hierarchy, dependency, pairing, association, forbid, and self-composition.
_Avoid_: Rule, edge type, pattern

**Structure spec**:
The data that lists which motifs an exercise requires. It lives with the exercise; the checker does not hard-code a pattern name. It is the source of truth for the structure check and, later, for architecture tests.
_Avoid_: Pattern recipe, expected diagram, rubric

**Spec role**:
A label inside a structure spec that ties motifs together and later binds to a canonical name. The learner never writes it on the diagram.
_Avoid_: GoF role (on the learner diagram), type name, canonical name

**Canonical name**:
A class name the exercise requires at implementation time so tests can compile. Not required on the structure diagram.
_Avoid_: Expected type, stub name

**Solution**:
The worked exercise a learner may open if they want help. There is no separate hint or unlock.
_Avoid_: Hint, unlock
