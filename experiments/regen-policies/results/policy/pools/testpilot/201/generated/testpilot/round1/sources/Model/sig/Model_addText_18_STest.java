package ch.qos.logback.core.model;

import ch.qos.logback.core.model.Model;
import org.junit.Test;
import static org.junit.Assert.*;

public class Model_addText_18_STest {

    @Test
    public void testAddText() {
        // Create a fresh Model instance
        Model model = new Model();

        // Verify that the model starts with no text
        assertEquals("Model should start with empty text", "", model.getText());

        // Add a single piece of text and verify the result
        model.addText("Hello");
        assertEquals("After first addText the text should match", "Hello", model.getText());

        // Add a second piece of text and verify concatenation
        model.addText("World");
        assertEquals("After second addText the text should be concatenated", "HelloWorld", model.getText());

        // Adding an empty string should leave the text unchanged
        model.addText("");
        assertEquals("Adding empty string should not change text", "HelloWorld", model.getText());

        // Adding null should be ignored (no exception and no change)
        try {
            model.addText(null);
        } catch (Exception e) {
            fail("addText(null) should not throw an exception, but threw: " + e);
        }
        assertEquals("Adding null should not change text", "HelloWorld", model.getText());
    }
}
