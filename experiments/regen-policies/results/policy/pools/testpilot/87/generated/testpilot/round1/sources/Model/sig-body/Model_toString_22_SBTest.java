package ch.qos.logback.core.model;

import ch.qos.logback.core.model.Model;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Test class for {@link Model#toString()}.
 */
public class Model_toString_22_SBTest {

    @Test
    public void testToString() throws Exception {
        // Arrange: create a Model instance and initialise its fields.
        Model model = new Model();

        // The Model class does not expose public setters for the fields used in toString,
        // therefore we set them via reflection.
        Field tagField = Model.class.getDeclaredField("tag");
        tagField.setAccessible(true);
        tagField.set(model, "myTag");

        Field bodyTextField = Model.class.getDeclaredField("bodyText");
        bodyTextField.setAccessible(true);
        bodyTextField.set(model, "myBody");

        // Act: obtain the string representation.
        String actual = model.toString();

        // Build the expected string using the same logic as Model#toString().
        String expected = model.getClass().getSimpleName()
                + " [tag=myTag, bodyText=myBody, id=" + model.hashCode() + "]";

        // Assert: the actual string matches the expected format.
        assertEquals("Model#toString() should return the correctly formatted string", expected, actual);
    }
}
