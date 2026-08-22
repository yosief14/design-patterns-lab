package lab.structurecheck;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public final class Main {
    public static void main(String[] args) throws IOException {
        if (args.length != 1) {
            System.err.println("Usage: check-structure <exercise-directory>");
            System.exit(2);
        }
        Path exercise = Path.of(args[0]);
        Path diagram = exercise.resolve("structure.mmd");
        Path specFile = exercise.resolve("structure-spec");
        if (!Files.isRegularFile(diagram)) {
            System.err.println("Missing " + diagram);
            System.exit(2);
        }
        if (!Files.isRegularFile(specFile)) {
            System.err.println("Missing " + specFile);
            System.exit(2);
        }

        ClassGraph graph = new MermaidClassDiagramParser().parse(Files.readString(diagram));
        StructureSpec spec = StructureSpec.parse(Files.readString(specFile));
        MotifChecker.CheckResult result = new MotifChecker().check(graph, spec);
        result.messages().forEach(System.out::println);
        System.exit(result.passed() ? 0 : 1);
    }
}
