package ch.qos.logback.core.model;

import ch.qos.logback.core.model.ComponentModel;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.lang.reflect.Field;

/**
 * Tests for {@link ComponentModel#mirror(Model)}.
 */
public class ComponentModel_mirror_2_STest {

    /**
     * Simple concrete subclass that exposes the protected {@code mirror} method.
     */
    private static class TestComponent extends ComponentModel {
        void invokeMirror(Model that) {
            // call the protected method from the subclass
            super.mirror(that);
        }
    }

    @Test
    public void testMirror() throws Exception {
        // Arrange: create a mock Model with known state
        Model source = Mockito.mock(Model.class);
        Mockito.when(source.getName()).thenReturn("sampleName");
        Mockito.when(source.isInError()).thenReturn(true);

        // Act: mirror the source into a fresh component
        TestComponent target = new TestComponent();
        target.invokeMirror(source);

        // Assert: the protected fields have been copied correctly
        Field nameField = ComponentModel.class.getDeclaredField("name");
        nameField.setAccessible(true);
        String mirroredName = (String) nameField.get(target);
        assertEquals("sampleName", mirroredName);

        Field inErrorField = ComponentModel.class.getDeclaredField("inError");
        inErrorField.setAccessible(true);
        boolean mirroredInError = (boolean) inErrorField.get(target);
        assertTrue(mirroredInError);
    }
}
