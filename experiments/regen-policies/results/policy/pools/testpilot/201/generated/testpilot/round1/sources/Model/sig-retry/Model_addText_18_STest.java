package ch.qos.logback.core.model;

import org.junit.Test;
import java.lang.reflect.Field;
import static org.junit.Assert.*;

public class Model_addText_18_STest {

    /**
     * Helper that uses reflection to obtain the current text stored in a {@link Model}
     * instance. The {@code Model} class in the Logback core library does not expose a
     * public {@code getText()} method, so we access the private {@code text} field
     * directly for verification purposes.
     */
    private static String getModelText(Model model) {
        try {
            Field textField = Model.class.getDeclaredField("text");
            textField.setAccessible(true);
            Object value = textField.get(model);
            return value == null ? "" : value.toString();
        } catch (NoSuchFieldException e) {
            // If the field name changes, fall back to toString() as a best‑effort.
            return model.toString();
        } catch (IllegalAccessException e) {
            throw new RuntimeException("Unable to access Model.text field", e);
        }
    }

    @Test
    public void testAddText() {
        // Create a fresh Model instance
        Model model = new Model();

        // Verify that the model starts with no text
        assertEquals("Model should start with empty text", "", getModelText(model));

        // Add a single piece of text and verify the result
        model.addText("Hello");
        assertEquals("After first addText the text should match", "Hello", getModelText(model));

        // Add a second piece of text and verify concatenation
        model.addText("World");
        assertEquals("After second addText the text should be concatenated", "HelloWorld", getModelText(model));

        // Adding an empty string should leave the text unchanged
        model.addText("");
        assertEquals("Adding empty string should not change text", "HelloWorld", getModelText(model));

        // Adding null should be ignored (no exception and no change)
        try {
            model.addText(null);
        } catch (Exception e) {
            fail("addText(null) should not throw an exception, but threw: " + e);
        }
        assertEquals("Adding null should not change text", "HelloWorld", getModelText(model));
    }
}
