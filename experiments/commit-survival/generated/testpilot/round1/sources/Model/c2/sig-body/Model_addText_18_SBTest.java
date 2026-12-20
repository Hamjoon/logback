package ch.qos.logback.core.model;

import ch.qos.logback.core.model.Model;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link Model#addText(String)}.
 */
public class Model_addText_18_SBTest {

    @Test
    public void testAddText() throws Exception {
        Model model = new Model();

        // Helper to read the private 'bodyText' field via reflection
        Field bodyTextField = Model.class.getDeclaredField("bodyText");
        bodyTextField.setAccessible(true);

        // Initially the field should be null
        assertNull("Initial bodyText should be null", bodyTextField.get(model));

        // First addition – field is null, so it should be set to the argument
        model.addText("Hello");
        assertEquals("After first addText, bodyText should be the argument",
                "Hello", bodyTextField.get(model));

        // Second addition – field is non‑null, so the argument should be concatenated
        model.addText("World");
        assertEquals("After second addText, bodyText should be concatenated",
                "HelloWorld", bodyTextField.get(model));

        // Adding a null argument – concatenates the string "null"
        model.addText(null);
        assertEquals("Adding null should concatenate the literal \"null\"",
                "HelloWorldnull", bodyTextField.get(model));
    }
}
