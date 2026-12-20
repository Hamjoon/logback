package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link Model#getBodyText()}.
 */
public class Model_getBodyText_17_STest {

    @Test
    public void testGetBodyText() throws Exception {
        // Create a concrete instance of Model (it may be abstract)
        Model model = new Model() {};

        // Access the (presumed) private field that stores the body text
        Field bodyField = Model.class.getDeclaredField("bodyText");
        bodyField.setAccessible(true);

        // 1. Verify that a non‑null value is returned correctly
        String expected = "Sample body text";
        bodyField.set(model, expected);
        assertEquals("The body text should match the value set via reflection",
                     expected, model.getBodyText());

        // 2. Verify that a null value is handled gracefully
        bodyField.set(model, null);
        assertNull("The body text should be null when the underlying field is null",
                   model.getBodyText());
    }
}
