package ch.qos.logback.core.model;

import ch.qos.logback.core.model.NamedComponentModel;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import java.lang.reflect.Method;

/**
 * Test class for {@link NamedComponentModel#getName()}.
 */
public class NamedComponentModel_getName_3_STest {

    @Test
    public void testGetName() {
        // Create a fresh instance
        NamedComponentModel model = new NamedComponentModel();

        // By contract the name should be null before any assignment
        assertNull("Initial name should be null", model.getName());

        // The name we want to set and later retrieve
        String expectedName = "myComponent";

        // Try to set the name via a public setter if it exists,
        // otherwise fall back to direct field access via reflection.
        try {
            // Look for a conventional setName(String) method
            Method setter = NamedComponentModel.class.getMethod("setName", String.class);
            setter.invoke(model, expectedName);
        } catch (NoSuchMethodException nsme) {
            // No public setter – manipulate the private field directly
            try {
                Field nameField = NamedComponentModel.class.getDeclaredField("name");
                nameField.setAccessible(true);
                nameField.set(model, expectedName);
            } catch (NoSuchFieldException | IllegalAccessException e) {
                fail("Unable to set name via reflection: " + e);
            }
        } catch (Exception e) {
            fail("Unexpected exception while invoking setName: " + e);
        }

        // Verify that getName now returns the value we set
        assertEquals("getName should return the name that was set", expectedName, model.getName());
    }
}
