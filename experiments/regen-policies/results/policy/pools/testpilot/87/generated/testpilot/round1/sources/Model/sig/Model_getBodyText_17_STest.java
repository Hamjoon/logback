package ch.qos.logback.core.model;

import ch.qos.logback.core.model.Model;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

public class Model_getBodyText_17_STest {

    @Test
    public void testGetBodyText() throws Exception {
        // Create a fresh Model instance
        Model model = new Model();

        // Verify the default state (should be null)
        assertNull("Body text should be null before any assignment", model.getBodyText());

        // Use reflection to set the private 'bodyText' field to a known value
        Field bodyTextField = Model.class.getDeclaredField("bodyText");
        bodyTextField.setAccessible(true);
        String expected = "This is a test body text.";
        bodyTextField.set(model, expected);

        // Retrieve the value via the getter and verify it matches the expected string
        String actual = model.getBodyText();
        assertEquals("Getter should return the value assigned to the private field", expected, actual);
    }
}
