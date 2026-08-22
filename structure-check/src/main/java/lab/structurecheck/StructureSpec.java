package lab.structurecheck;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

final class StructureSpec {
    enum MotifType {
        HIERARCHY,
        DEPENDENCY,
        PAIRING,
        ASSOCIATION,
        FORBID,
        SELF_COMPOSITION
    }

    record Motif(
            MotifType type,
            String role,
            String from,
            String to,
            String label,
            int minConcretes,
            int minDecorators,
            boolean toRoot,
            String forbidKind
    ) {
        static Motif hierarchy(String role, int minConcretes) {
            return new Motif(MotifType.HIERARCHY, role, null, null, null, minConcretes, 0, false, null);
        }

        static Motif dependency(String from, String to, String label) {
            return new Motif(MotifType.DEPENDENCY, null, from, to, label, 0, 0, false, null);
        }

        static Motif pairing(String from, String to) {
            return new Motif(MotifType.PAIRING, null, from, to, null, 0, 0, false, null);
        }

        static Motif association(String from, String to, boolean toRoot) {
            return new Motif(MotifType.ASSOCIATION, null, from, to, null, 0, 0, toRoot, null);
        }

        static Motif forbid(String kind, String from, String to) {
            return new Motif(MotifType.FORBID, null, from, to, null, 0, 0, false, kind);
        }

        static Motif selfComposition(String role, int minDecorators) {
            return new Motif(MotifType.SELF_COMPOSITION, role, null, null, null, 0, minDecorators, false, null);
        }
    }

    private final List<Motif> motifs;

    StructureSpec(List<Motif> motifs) {
        this.motifs = List.copyOf(motifs);
    }

    List<Motif> motifs() {
        return motifs;
    }

    List<String> roles() {
        Set<String> roles = new LinkedHashSet<>();
        for (Motif motif : motifs) {
            addRole(roles, motif.role());
            addRole(roles, motif.from());
            addRole(roles, motif.to());
        }
        return List.copyOf(roles);
    }

    StructureSpec prefix(int count) {
        return new StructureSpec(motifs.subList(0, count));
    }

    private static void addRole(Set<String> roles, String role) {
        if (role != null && !role.isBlank()) {
            roles.add(role);
        }
    }

    static StructureSpec parse(String source) {
        List<Motif> motifs = new ArrayList<>();
        for (String rawLine : source.split("\\R")) {
            String line = rawLine.strip();
            if (line.isEmpty() || line.startsWith("#")) {
                continue;
            }
            String[] parts = line.split("\\s+");
            switch (parts[0]) {
                case "hierarchy" -> motifs.add(Motif.hierarchy(parts[1], intArg(parts, "minConcretes", 0)));
                case "dependency" -> motifs.add(Motif.dependency(parts[1], parts[2], stringArg(parts, "label")));
                case "pairing" -> motifs.add(Motif.pairing(parts[1], parts[2]));
                case "association" -> motifs.add(Motif.association(parts[1], parts[2], boolArg(parts, "toRoot")));
                case "forbid" -> motifs.add(Motif.forbid(parts[1], parts[2], parts[3]));
                case "self-composition" -> motifs.add(Motif.selfComposition(parts[1], intArg(parts, "minDecorators", 1)));
                default -> throw new IllegalArgumentException("Unknown motif: " + parts[0]);
            }
        }
        return new StructureSpec(motifs);
    }

    private static int intArg(String[] parts, String name, int defaultValue) {
        String value = stringArg(parts, name);
        return value == null ? defaultValue : Integer.parseInt(value);
    }

    private static boolean boolArg(String[] parts, String name) {
        String value = stringArg(parts, name);
        return value != null && (value.equals("true") || value.equals("yes"));
    }

    private static String stringArg(String[] parts, String name) {
        String prefix = name + "=";
        for (String part : parts) {
            if (part.startsWith(prefix)) {
                return part.substring(prefix.length());
            }
        }
        return null;
    }
}
