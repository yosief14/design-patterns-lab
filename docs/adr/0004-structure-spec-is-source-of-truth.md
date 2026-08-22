# The structure spec is the source of truth

Diagram checks and architecture tests must assert the same motifs, or a static factory can pass one and fail the other. Slice one builds only the Mermaid runner; architecture tests are hand-written against canonical names but must match the spec's motifs. A Java runner that consumes the spec is part of the Strategy slice, not an optional cleanup.
