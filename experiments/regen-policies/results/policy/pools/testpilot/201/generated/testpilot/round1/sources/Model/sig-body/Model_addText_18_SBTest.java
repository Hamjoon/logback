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
        assertNull(bodyTextField.get(model));

        // First addition when bodyText is null
        model.addText("Hello");
        assertEquals("Hello", bodyTextField.get(model));

        // Subsequent addition should concatenate
        model.addText(" World");
        assertEquals("Hello World", bodyTextField.get(model));

        // Adding a null string after a non‑null value should concatenate the literal "null"
        model.addText(null);
        assertEquals("Hello Worldnull", bodyTextField.get(model));

        // Reset the model to test null addition when bodyText is null
        Model freshModel = new Model();
        Field freshField = Model.class.getDeclaredField("bodyText");
        freshField.setAccessible(true);
        assertNull(freshField.get(freshModel));

        // Adding null when bodyText is null should leave it null
        freshModel.addText(null);
        assertNull(freshField.get(freshModel));
    }
}
