package lab.structurecheck;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

final class MermaidClassDiagramParser {
    private static final Pattern CLASS_NAME = Pattern.compile("[A-Za-z_][A-Za-z0-9_]*");
    private static final List<Arrow> ARROWS = List.of(
            new Arrow("<|--", Arrow.Kind.INHERITANCE, true),
            new Arrow("--|>", Arrow.Kind.INHERITANCE, false),
            new Arrow("<|..", Arrow.Kind.INHERITANCE, true),
            new Arrow("..|>", Arrow.Kind.INHERITANCE, false),
            new Arrow("*--", Arrow.Kind.COMPOSITION, true),
            new Arrow("--*", Arrow.Kind.COMPOSITION, false),
            new Arrow("o--", Arrow.Kind.ASSOCIATION, true),
            new Arrow("--o", Arrow.Kind.ASSOCIATION, false),
            new Arrow("..>", Arrow.Kind.DEPENDENCY, true),
            new Arrow("<..", Arrow.Kind.DEPENDENCY, false),
            new Arrow("-->", Arrow.Kind.ASSOCIATION, true),
            new Arrow("<--", Arrow.Kind.ASSOCIATION, false)
    );

    ClassGraph parse(String source) {
        Set<String> nodes = new LinkedHashSet<>();
        List<ClassGraph.Inheritance> inheritances = new ArrayList<>();
        List<ClassGraph.Link> links = new ArrayList<>();

        int depth = 0;
        for (String rawLine : source.split("\\R")) {
            String line = stripComment(rawLine).trim();
            if (line.isEmpty()) {
                continue;
            }
            if (depth > 0) {
                depth += count(line, '{') - count(line, '}');
                if (depth < 0) {
                    depth = 0;
                }
                continue;
            }
            String lower = line.toLowerCase(Locale.ROOT);
            if (lower.equals("classdiagram") || lower.startsWith("direction ")) {
                continue;
            }
            if (lower.startsWith("class ")) {
                String name = firstName(line.substring("class ".length()));
                if (name != null) {
                    nodes.add(name);
                }
                depth = count(line, '{') - count(line, '}');
                if (depth < 0) {
                    depth = 0;
                }
                continue;
            }
            if (parseRelationship(line, nodes, inheritances, links)) {
                continue;
            }
            if (line.contains("<<") && line.contains(">>")) {
                String name = firstName(line.replaceAll("<<[^>]+>>", " "));
                if (name != null) {
                    nodes.add(name);
                }
            }
        }
        return new ClassGraph(nodes, inheritances, links);
    }

    private static boolean parseRelationship(
            String line,
            Set<String> nodes,
            List<ClassGraph.Inheritance> inheritances,
            List<ClassGraph.Link> links
    ) {
        String relationship = line;
        String label = "";
        int colon = findLabelColon(line);
        if (colon >= 0) {
            relationship = line.substring(0, colon).trim();
            label = line.substring(colon + 1).trim();
        }
        Arrow arrow = findArrow(relationship);
        if (arrow == null) {
            return false;
        }
        int index = relationship.indexOf(arrow.token());
        String left = firstName(relationship.substring(0, index));
        String right = firstName(relationship.substring(index + arrow.token().length()));
        if (left == null || right == null) {
            return false;
        }
        nodes.add(left);
        nodes.add(right);
        String from = arrow.leftToRight() ? left : right;
        String to = arrow.leftToRight() ? right : left;
        if (arrow.kind() == Arrow.Kind.INHERITANCE) {
            // from is parent when leftToRight is false for --|>, or when left is parent for <|--
            if (arrow.leftToRight()) {
                inheritances.add(new ClassGraph.Inheritance(right, left));
            } else {
                inheritances.add(new ClassGraph.Inheritance(left, right));
            }
        } else {
            ClassGraph.LinkKind kind = switch (arrow.kind()) {
                case DEPENDENCY -> ClassGraph.LinkKind.DEPENDENCY;
                case COMPOSITION -> ClassGraph.LinkKind.COMPOSITION;
                default -> ClassGraph.LinkKind.ASSOCIATION;
            };
            links.add(new ClassGraph.Link(from, to, kind, label));
        }
        return true;
    }

    private static Arrow findArrow(String text) {
        Arrow found = null;
        int bestIndex = Integer.MAX_VALUE;
        for (Arrow arrow : ARROWS) {
            int index = text.indexOf(arrow.token());
            if (index >= 0 && index < bestIndex) {
                found = arrow;
                bestIndex = index;
            }
        }
        return found;
    }

    private static int findLabelColon(String line) {
        for (int i = 0; i < line.length(); i++) {
            if (line.charAt(i) != ':') {
                continue;
            }
            String before = line.substring(0, i);
            if (findArrow(before) != null) {
                return i;
            }
        }
        return -1;
    }

    private static String firstName(String text) {
        Matcher matcher = CLASS_NAME.matcher(text);
        return matcher.find() ? matcher.group() : null;
    }

    private static String stripComment(String line) {
        int comment = line.indexOf("%%");
        return comment < 0 ? line : line.substring(0, comment);
    }

    private static int count(String text, char symbol) {
        int n = 0;
        for (int i = 0; i < text.length(); i++) {
            if (text.charAt(i) == symbol) {
                n++;
            }
        }
        return n;
    }

    private record Arrow(String token, Kind kind, boolean leftToRight) {
        enum Kind {
            INHERITANCE,
            DEPENDENCY,
            ASSOCIATION,
            COMPOSITION
        }
    }
}
