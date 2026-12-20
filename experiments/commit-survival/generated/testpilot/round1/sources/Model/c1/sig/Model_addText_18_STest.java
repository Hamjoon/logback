package ch.qos.logback.core.model;

import ch.qos.logback.core.model.Model;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link Model#addText(String)}.
 *
 * The {@code Model} class stores the supplied text in a private field.
 * This test uses reflection to verify that the field is correctly populated
 * after invoking {@code addText}.
 */
public class Model_addText_18_STest {

    @Test
    public void testAddText() throws Exception {
        // Arrange: create a fresh Model instance
        Model model = new Model();

        // Act: add a piece of text
        String expected = "sample text";
        model.addText(expected);

        // Assert: the internal text field must contain the supplied value.
        // The field name used by Logback is "bodyText".  If the implementation
        // changes, we also try the alternative name "text".
        Field textField;
        try {
            textField = Model.class.getDeclaredField("bodyText");
        } catch (NoSuchFieldException e) {
            // fallback for older versions
            textField = Model.class.getDeclaredField("text");
        }
        textField.setAccessible(true);
        Object actual = textField.get(model);
        assertEquals("The text stored in the model does not match the input.", expected, actual);
    }
}
