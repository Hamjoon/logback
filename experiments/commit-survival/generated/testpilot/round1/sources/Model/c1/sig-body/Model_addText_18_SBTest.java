package ch.qos.logback.core.model;

import ch.qos.logback.core.model.Model;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

public class Model_addText_18_SBTest {

    @Test
    public void testAddText() throws Exception {
        Model model = new Model();

        // Access the private field 'bodyText' via reflection
        Field bodyTextField = Model.class.getDeclaredField("bodyText");
        bodyTextField.setAccessible(true);

        // Initially the field should be null
        assertNull("bodyText should be null before any addText call", bodyTextField.get(model));

        // First call with a non‑null string should set the field
        model.addText("Hello");
        assertEquals("Hello", bodyTextField.get(model));

        // Second call should concatenate
        model.addText(" World");
        assertEquals("Hello World", bodyTextField.get(model));

        // Adding a null argument should concatenate the string "null"
        model.addText(null);
        assertEquals("Hello Worldnull", bodyTextField.get(model));
    }
}
