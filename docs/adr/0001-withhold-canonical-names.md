# Withhold canonical names until implementation

Identification is a scenario diagram scored on relationships, not labels. Publishing class names or method signatures up front would turn the structure step into copying and leak the implementation contract. Canonical names are therefore published only when the learner starts implementing, so tests can compile.
