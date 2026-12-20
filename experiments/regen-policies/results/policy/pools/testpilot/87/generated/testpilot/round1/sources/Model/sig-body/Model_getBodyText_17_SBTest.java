package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Unit test for {@link Model#getBodyText()}.
 *
 * The test creates a {@link Model} instance, injects a value into the
 * private {@code bodyText} field via reflection and verifies that the
 * getter returns exactly the injected value. It also checks the
 * behaviour when the field is {@code null}.
 */
public class Model_getBodyText_17_SBTest {

    @Test
    public void testGetBodyText() throws Exception {
        // Arrange: create a fresh Model instance
        Model model = new Model();

        // Use reflection to access the private 'bodyText' field
        Field bodyTextField = Model.class.getDeclaredField("bodyText");
        bodyTextField.setAccessible(true);

        // 1) Verify that the default value (null) is returned
        assertNull("Expected bodyText to be null before any assignment", model.getBodyText());

        // 2) Set a non‑null value and verify the getter returns it
        String expected = "Sample body text for testing";
        bodyTextField.set(model, expected);
        assertEquals("Getter should return the value set via reflection", expected, model.getBodyText());

        // 3) Set the field back to null and verify again
        bodyTextField.set(model, null);
        assertNull("Getter should return null after the field is cleared", model.getBodyText());
    }
}
