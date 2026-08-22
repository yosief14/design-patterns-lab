package lab.structurecheck;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

final class ClassGraph {
    enum LinkKind {
        DEPENDENCY,
        ASSOCIATION,
        COMPOSITION
    }

    record Inheritance(String child, String parent) {
    }

    record Link(String from, String to, LinkKind kind, String label) {
        boolean labelIs(String expected) {
            return expected == null || expected.isBlank()
                    || label != null && label.equalsIgnoreCase(expected);
        }
    }

    record Hierarchy(Set<String> members, Set<String> roots, Set<String> concretes) {
        boolean contains(String node) {
            return members.contains(node);
        }
    }

    private final Set<String> nodes;
    private final List<Inheritance> inheritances;
    private final List<Link> links;

    ClassGraph(Set<String> nodes, List<Inheritance> inheritances, List<Link> links) {
        this.nodes = Collections.unmodifiableSet(new LinkedHashSet<>(nodes));
        this.inheritances = List.copyOf(inheritances);
        this.links = List.copyOf(links);
    }

    Set<String> nodes() {
        return nodes;
    }

    List<Link> links() {
        return links;
    }

    List<Hierarchy> hierarchies() {
        Map<String, Set<String>> parentToChildren = new LinkedHashMap<>();
        Map<String, Set<String>> childToParents = new LinkedHashMap<>();
        for (String node : nodes) {
            parentToChildren.put(node, new LinkedHashSet<>());
            childToParents.put(node, new LinkedHashSet<>());
        }
        for (Inheritance inheritance : inheritances) {
            if (!nodes.contains(inheritance.child()) || !nodes.contains(inheritance.parent())) {
                continue;
            }
            parentToChildren.get(inheritance.parent()).add(inheritance.child());
            childToParents.get(inheritance.child()).add(inheritance.parent());
        }

        Set<String> seen = new LinkedHashSet<>();
        List<Hierarchy> hierarchies = new ArrayList<>();
        for (String node : nodes) {
            if (seen.contains(node)) {
                continue;
            }
            Set<String> members = new LinkedHashSet<>();
            collectComponent(node, parentToChildren, childToParents, members);
            seen.addAll(members);

            Set<String> roots = new LinkedHashSet<>();
            Set<String> concretes = new LinkedHashSet<>();
            for (String member : members) {
                Set<String> parentsInComponent = new LinkedHashSet<>(childToParents.get(member));
                parentsInComponent.retainAll(members);
                if (parentsInComponent.isEmpty()) {
                    roots.add(member);
                } else {
                    concretes.add(member);
                }
            }
            hierarchies.add(new Hierarchy(Set.copyOf(members), Set.copyOf(roots), Set.copyOf(concretes)));
        }
        return List.copyOf(hierarchies);
    }

    boolean inheritsBetween(Hierarchy from, Hierarchy to) {
        for (Inheritance inheritance : inheritances) {
            if (from.contains(inheritance.child()) && to.contains(inheritance.parent())) {
                return true;
            }
            if (to.contains(inheritance.child()) && from.contains(inheritance.parent())) {
                return true;
            }
        }
        return false;
    }

    boolean hasLink(Hierarchy from, Hierarchy to, LinkKind kind, String label, boolean toRootOnly) {
        for (Link link : links) {
            if (kind != null && link.kind() != kind) {
                continue;
            }
            if (!link.labelIs(label)) {
                continue;
            }
            if (!from.contains(link.from())) {
                continue;
            }
            if (toRootOnly) {
                if (to.roots().contains(link.to())) {
                    return true;
                }
            } else if (to.contains(link.to())) {
                return true;
            }
        }
        return false;
    }

    boolean hasLinkToConcrete(Hierarchy from, Hierarchy to) {
        for (Link link : links) {
            if (from.contains(link.from()) && to.concretes().contains(link.to())) {
                return true;
            }
        }
        return false;
    }

    boolean isPaired(Hierarchy from, Hierarchy to) {
        if (from.concretes().isEmpty()) {
            return false;
        }
        for (String concrete : from.concretes()) {
            boolean paired = false;
            for (Link link : links) {
                if (link.from().equals(concrete) && to.concretes().contains(link.to())) {
                    paired = true;
                    break;
                }
            }
            if (!paired) {
                return false;
            }
        }
        return true;
    }

    int decoratorCount(Hierarchy component) {
        int count = 0;
        for (String member : component.concretes()) {
            if (composesRoot(member, component)) {
                count++;
            }
        }
        return count;
    }

    int nonDecoratorConcreteCount(Hierarchy component) {
        int count = 0;
        for (String member : component.concretes()) {
            if (!composesRoot(member, component)) {
                count++;
            }
        }
        return count;
    }

    private boolean composesRoot(String member, Hierarchy component) {
        for (Link link : links) {
            if (!link.from().equals(member)) {
                continue;
            }
            if (!component.roots().contains(link.to())) {
                continue;
            }
            if (link.kind() == LinkKind.COMPOSITION || link.kind() == LinkKind.ASSOCIATION) {
                return true;
            }
        }
        return false;
    }

    private static void collectComponent(
            String node,
            Map<String, Set<String>> parentToChildren,
            Map<String, Set<String>> childToParents,
            Set<String> members
    ) {
        if (!members.add(node)) {
            return;
        }
        for (String child : parentToChildren.getOrDefault(node, Set.of())) {
            collectComponent(child, parentToChildren, childToParents, members);
        }
        for (String parent : childToParents.getOrDefault(node, Set.of())) {
            collectComponent(parent, parentToChildren, childToParents, members);
        }
    }
}
