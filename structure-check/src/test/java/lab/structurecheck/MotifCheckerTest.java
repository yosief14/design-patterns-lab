package lab.structurecheck;

import org.junit.jupiter.api.Test;

import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MotifCheckerTest {
    private static final String FACTORY_METHOD_SPEC = """
            hierarchy Product minConcretes=2
            hierarchy Creator minConcretes=2
            dependency Creator Product label=creates
            pairing Creator Product
            """;

    private static final String STRATEGY_SPEC = """
            hierarchy Strategy minConcretes=2
            hierarchy Context minConcretes=0
            association Context Strategy toRoot=true
            forbid inheritance Context Strategy
            forbid associationToConcrete Context Strategy
            """;

    private static final String DECORATOR_SPEC = """
            hierarchy Component minConcretes=1
            self-composition Component minDecorators=1
            """;

    private final MermaidClassDiagramParser parser = new MermaidClassDiagramParser();
    private final MotifChecker checker = new MotifChecker();

    @Test
    void factoryMethodExerciseSpecAcceptsTheSolutionDiagram() throws Exception {
        Path repo = Path.of("..").toAbsolutePath().normalize();
        String spec = Files.readString(repo.resolve("factory-method/structure-spec"));
        String diagram = Files.readString(repo.resolve("solutions/factory-method/structure.mmd"));
        assertTrue(check(spec, diagram).passed());
    }

    @Test
    void factoryMethodAcceptedDiagramPasses() {
        assertTrue(check(FACTORY_METHOD_SPEC, """
                classDiagram
                  Button <|-- WindowsButton
                  Button <|-- HtmlButton
                  Dialog <|-- WindowsDialog
                  Dialog <|-- WebDialog
                  Dialog ..> Button : creates
                  WindowsDialog ..> WindowsButton
                  WebDialog ..> HtmlButton
                """).passed());
    }

    @Test
    void factoryMethodPassesWithDifferentNames() {
        assertTrue(check(FACTORY_METHOD_SPEC, """
                classDiagram
                  Widget <|-- WinWidget
                  Widget <|-- BrowserWidget
                  Window <|-- WinWindow
                  Window <|-- BrowserWindow
                  Window ..> Widget : creates
                  WinWindow ..> WinWidget
                  BrowserWindow ..> BrowserWidget
                """).passed());
    }

    @Test
    void factoryMethodIgnoresExtraDisconnectedType() {
        assertTrue(check(FACTORY_METHOD_SPEC, """
                classDiagram
                  Button <|-- WindowsButton
                  Button <|-- HtmlButton
                  Dialog <|-- WindowsDialog
                  Dialog <|-- WebDialog
                  Dialog ..> Button : creates
                  WindowsDialog ..> WindowsButton
                  WebDialog ..> HtmlButton
                  class Utils
                """).passed());
    }

    @Test
    void factoryMethodFailsWhenEmpty() {
        MotifChecker.CheckResult result = check(FACTORY_METHOD_SPEC, "classDiagram\n");
        assertFalse(result.passed());
        assertTrue(result.messages().stream().anyMatch(line -> line.contains("No types found")));
    }

    @Test
    void factoryMethodFailsWithoutPairing() {
        MotifChecker.CheckResult result = check(FACTORY_METHOD_SPEC, """
                classDiagram
                  Button <|-- WindowsButton
                  Button <|-- HtmlButton
                  Dialog <|-- WindowsDialog
                  Dialog <|-- WebDialog
                  Dialog ..> Button : creates
                """);
        assertFalse(result.passed());
        assertTrue(result.messages().stream().anyMatch(line -> line.contains("pairing") || line.contains("concrete")));
    }

    @Test
    void factoryMethodFailsWithOnlyOneConcretePair() {
        assertFalse(check(FACTORY_METHOD_SPEC, """
                classDiagram
                  Button <|-- WindowsButton
                  Dialog <|-- WindowsDialog
                  Dialog ..> Button : creates
                  WindowsDialog ..> WindowsButton
                """).passed());
    }

    @Test
    void factoryMethodFailsWhenConcretesUseCompositionInsteadOfInheritance() {
        assertFalse(check(FACTORY_METHOD_SPEC, """
                classDiagram
                  Button *-- WindowsButton
                  Button *-- HtmlButton
                  Dialog *-- WindowsDialog
                  Dialog *-- WebDialog
                  Dialog ..> Button : creates
                """).passed());
    }

    @Test
    void strategyAcceptedDiagramPasses() {
        assertTrue(check(STRATEGY_SPEC, """
                classDiagram
                  Strategy <|-- FastPath
                  Strategy <|-- SafePath
                  Context --> Strategy
                """).passed());
    }

    @Test
    void strategyFailsWhenContextDependsOnAConcreteOnly() {
        assertFalse(check(STRATEGY_SPEC, """
                classDiagram
                  Strategy <|-- FastPath
                  Strategy <|-- SafePath
                  Context --> FastPath
                """).passed());
    }

    @Test
    void decoratorAcceptedDiagramPasses() {
        assertTrue(check(DECORATOR_SPEC, """
                classDiagram
                  Component <|-- TextView
                  Component <|-- Border
                  Border *-- Component
                """).passed());
    }

    @Test
    void decoratorFailsWhenSubtypeDoesNotComposeTheRoot() {
        assertFalse(check(DECORATOR_SPEC, """
                classDiagram
                  Component <|-- TextView
                  Component <|-- Border
                """).passed());
    }

    @Test
    void decoratorFailsWhenComposerDoesNotInherit() {
        assertFalse(check(DECORATOR_SPEC, """
                classDiagram
                  Component <|-- TextView
                  Border *-- Component
                """).passed());
    }

    private MotifChecker.CheckResult check(String specText, String mermaid) {
        return checker.check(parser.parse(mermaid), StructureSpec.parse(specText));
    }
}
