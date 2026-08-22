package lab.structurecheck;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

final class MotifChecker {
    CheckResult check(ClassGraph graph, StructureSpec spec) {
        if (graph.nodes().isEmpty()) {
            return CheckResult.fail(
                    "No types found in the class diagram. Draw your types and relationships in structure.mmd."
            );
        }
        if (findBinding(graph, spec).isPresent()) {
            return CheckResult.pass();
        }
        return CheckResult.fail(diagnose(graph, spec));
    }

    Optional<Map<String, ClassGraph.Hierarchy>> findBinding(ClassGraph graph, StructureSpec spec) {
        List<String> roles = spec.roles();
        List<ClassGraph.Hierarchy> hierarchies = graph.hierarchies();
        return search(graph, spec, roles, hierarchies, 0, new LinkedHashMap<>());
    }

    private Optional<Map<String, ClassGraph.Hierarchy>> search(
            ClassGraph graph,
            StructureSpec spec,
            List<String> roles,
            List<ClassGraph.Hierarchy> hierarchies,
            int index,
            Map<String, ClassGraph.Hierarchy> binding
    ) {
        if (index == roles.size()) {
            return satisfies(graph, spec, binding) ? Optional.of(Map.copyOf(binding)) : Optional.empty();
        }
        String role = roles.get(index);
        for (ClassGraph.Hierarchy hierarchy : hierarchies) {
            if (binding.containsValue(hierarchy)) {
                continue;
            }
            binding.put(role, hierarchy);
            Optional<Map<String, ClassGraph.Hierarchy>> match =
                    search(graph, spec, roles, hierarchies, index + 1, binding);
            if (match.isPresent()) {
                return match;
            }
            binding.remove(role);
        }
        return Optional.empty();
    }

    private boolean satisfies(ClassGraph graph, StructureSpec spec, Map<String, ClassGraph.Hierarchy> binding) {
        for (StructureSpec.Motif motif : spec.motifs()) {
            if (!satisfies(graph, motif, binding)) {
                return false;
            }
        }
        return true;
    }

    private boolean satisfies(ClassGraph graph, StructureSpec.Motif motif, Map<String, ClassGraph.Hierarchy> binding) {
        return switch (motif.type()) {
            case HIERARCHY -> binding.get(motif.role()).concretes().size() >= motif.minConcretes();
            case DEPENDENCY -> graph.hasLink(
                    binding.get(motif.from()),
                    binding.get(motif.to()),
                    null,
                    motif.label(),
                    false
            );
            case PAIRING -> graph.isPaired(binding.get(motif.from()), binding.get(motif.to()));
            case ASSOCIATION -> graph.hasLink(
                    binding.get(motif.from()),
                    binding.get(motif.to()),
                    null,
                    null,
                    motif.toRoot()
            );
            case FORBID -> !forbidden(graph, motif, binding);
            case SELF_COMPOSITION -> graph.decoratorCount(binding.get(motif.role())) >= motif.minDecorators()
                    && graph.nonDecoratorConcreteCount(binding.get(motif.role())) >= 1;
        };
    }

    private boolean forbidden(ClassGraph graph, StructureSpec.Motif motif, Map<String, ClassGraph.Hierarchy> binding) {
        ClassGraph.Hierarchy from = binding.get(motif.from());
        ClassGraph.Hierarchy to = binding.get(motif.to());
        return switch (motif.forbidKind()) {
            case "inheritance" -> graph.inheritsBetween(from, to);
            case "associationToConcrete" -> graph.hasLinkToConcrete(from, to);
            default -> throw new IllegalArgumentException("Unknown forbid kind: " + motif.forbidKind());
        };
    }

    private String diagnose(ClassGraph graph, StructureSpec spec) {
        for (int count = 1; count <= spec.motifs().size(); count++) {
            StructureSpec prefix = spec.prefix(count);
            if (findBinding(graph, prefix).isEmpty()) {
                return messageFor(prefix.motifs().get(count - 1));
            }
        }
        return "The diagram does not satisfy the exercise structure spec.";
    }

    private static String messageFor(StructureSpec.Motif motif) {
        return switch (motif.type()) {
            case HIERARCHY -> "Need an inheritance hierarchy named in the spec as %s with at least %d subclass(es). Use <|-- or --|>."
                    .formatted(motif.role(), motif.minConcretes());
            case DEPENDENCY -> {
                String label = motif.label() == null ? "a dependency" : "a dependency labeled '" + motif.label() + "'";
                yield "Need " + label + " from the " + motif.from() + " hierarchy to the " + motif.to() + " hierarchy.";
            }
            case PAIRING -> "Each concrete type in the " + motif.from()
                    + " hierarchy must relate to a concrete type in the " + motif.to()
                    + " hierarchy. Two trees plus a single creates edge is not enough.";
            case ASSOCIATION -> motif.toRoot()
                    ? "Need an association from " + motif.from() + " to the " + motif.to() + " root, not only to a concrete."
                    : "Need an association from " + motif.from() + " to " + motif.to() + ".";
            case FORBID -> "This relationship is not allowed: " + motif.forbidKind()
                    + " between " + motif.from() + " and " + motif.to() + ".";
            case SELF_COMPOSITION -> "Need a type that both inherits " + motif.role()
                    + " and composes the " + motif.role() + " root (self-composition).";
        };
    }

    record CheckResult(boolean passed, List<String> messages) {
        static CheckResult pass() {
            return new CheckResult(true, List.of("Structure check passed."));
        }

        static CheckResult fail(String message) {
            List<String> messages = new ArrayList<>();
            messages.add("Structure check failed.");
            messages.add(message);
            return new CheckResult(false, List.copyOf(messages));
        }
    }
}
