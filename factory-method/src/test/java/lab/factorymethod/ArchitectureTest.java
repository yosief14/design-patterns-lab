package lab.factorymethod;

import org.junit.jupiter.api.Test;

import java.lang.reflect.Method;
import java.lang.reflect.Modifier;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertEquals;

class ArchitectureTest {
    @Test
    void productIsAHierarchyWithTwoConcretes() {
        assertTrue(Button.class.isInterface() || Modifier.isAbstract(Button.class.getModifiers()));
        assertTrue(Button.class.isAssignableFrom(WindowsButton.class));
        assertTrue(Button.class.isAssignableFrom(HtmlButton.class));
    }

    @Test
    void creatorIsAHierarchyWithTwoConcretes() {
        assertTrue(Modifier.isAbstract(Dialog.class.getModifiers()) || Dialog.class.isInterface());
        assertTrue(Dialog.class.isAssignableFrom(WindowsDialog.class));
        assertTrue(Dialog.class.isAssignableFrom(WebDialog.class));
    }

    @Test
    void creatorDeclaresAFactoryMethodForTheProduct() throws Exception {
        Method createButton = Dialog.class.getDeclaredMethod("createButton");
        assertEquals(Button.class, createButton.getReturnType());
        assertTrue(Modifier.isAbstract(createButton.getModifiers()) || Dialog.class.isInterface());
    }

    @Test
    void concreteCreatorsArePairedWithConcreteProducts() {
        assertEquals(WindowsButton.class, new WindowsDialog().createButton().getClass());
        assertEquals(HtmlButton.class, new WebDialog().createButton().getClass());
    }
}
