# Closed motif catalog, pairing required for Factory Method

The structure spec language is a closed set of motifs: hierarchy, dependency, pairing, association, forbid, and self-composition. New motifs are added only when a later exercise proves one is missing, not by special-casing a pattern. Factory Method requires pairing of concretes along `creates`; two trees plus an un-paired dependency is not enough. Strategy must associate to the strategy root. Decorator must both inherit and compose the component root.
