package lab.factorymethod;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;

class BehaviorTest {
    @Test
    void eachConcreteButtonRendersADistinctDescription() {
        assertNotEquals(new WindowsButton().render(), new HtmlButton().render());
    }

    @Test
    void windowsDialogRenderUsesTheWindowsButton() {
        WindowsButton button = new WindowsButton();
        button.onClick();
        assertEquals(button.render(), new WindowsDialog().render());
    }

    @Test
    void webDialogRenderUsesTheHtmlButton() {
        HtmlButton button = new HtmlButton();
        button.onClick();
        assertEquals(button.render(), new WebDialog().render());
    }
}
