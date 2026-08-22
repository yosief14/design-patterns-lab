# Structure check is a motif engine with a per-exercise spec

A checker hard-coded to Factory Method would have to be rewritten for Strategy and Decorator, and would lie about covering behavioral and structural patterns. The lab uses one checker that evaluates motifs; each exercise supplies a structure spec as data. Only patterns whose identity is types and relationships are in scope. The second built exercise is Strategy so the engine must handle association, not only creation.
