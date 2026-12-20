package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link ComponentModel#mirror(Model)}.
 */
public class ComponentModel_mirror_2_STest {

    /**
     * Simple concrete subclass that exposes the protected {@code mirror} method
     * and also provides a way to set the protected fields for test setup.
     */
    private static class TestComponent extends ComponentModel {

        /** expose the protected {@code mirror} method */
        void invokeMirror(Model that) {
            super.mirror(that);
        }

        /** helper to set the protected {@code name} field */
        void setNameForTest(String name) throws Exception {
            Field f = ComponentModel.class.getDeclaredField("name");
            f.setAccessible(true);
            f.set(this, name);
        }

        /** helper to set the protected {@code inError} field */
        void setInErrorForTest(boolean inError) throws Exception {
            Field f = ComponentModel.class.getDeclaredField("inError");
            f.setAccessible(true);
            f.set(this, inError);
        }
    }

    @Test
    public void testMirror() throws Exception {
        // Arrange: create a source component with known state
        TestComponent source = new TestComponent();
        source.setNameForTest("sampleName");
        source.setInErrorForTest(true);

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
