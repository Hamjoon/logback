package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

/**
 * Test class for {@link Model#toString()}.
 */
public class Model_toString_22_SBTest {

    @Test
    public void testToString() throws Exception {
        // Create a concrete instance of Model. If Model is abstract we create an anonymous subclass.
        Model model = new Model() {
            // no additional behaviour – just a concrete instance
        };

        // Use reflection to set the private fields that the toString() implementation reads.
        Field tagField = Model.class.getDeclaredField("tag");
        tagField.setAccessible(true);
        tagField.set(model, "sampleTag");

        Field bodyTextField = Model.class.getDeclaredField("bodyText");
        bodyTextField.setAccessible(true);
        bodyTextField.set(model, "sampleBody");

        // Build the expected string exactly as the implementation does.
        String expected = model.getClass().getSimpleName()
                + " [tag=sampleTag, bodyText=sampleBody, id=" + model.hashCode() + "]";

        // Verify that toString() returns the expected representation.
        assertEquals(expected, model.toString());
    }
}
