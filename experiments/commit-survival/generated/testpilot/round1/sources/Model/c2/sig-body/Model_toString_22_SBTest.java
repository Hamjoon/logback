package ch.qos.logback.core.model;

import ch.qos.logback.core.model.Model;
import org.junit.Test;
import static org.junit.Assert.*;

public class Model_toString_22_SBTest {

    @Test
    public void testToString() throws Exception {
        // Arrange: create a Model instance and inject test values for its fields.
        Model model = new Model();

        java.lang.reflect.Field tagField = Model.class.getDeclaredField("tag");
        tagField.setAccessible(true);
        tagField.set(model, "testTag");

        java.lang.reflect.Field bodyField = Model.class.getDeclaredField("bodyText");
        bodyField.setAccessible(true);
        bodyField.set(model, "testBody");

        // Act: obtain the string representation.
        String actual = model.toString();

        // Assert: the format must match the implementation contract.
        String expected = model.getClass().getSimpleName()
                + " [tag=" + "testTag"
                + ", bodyText=" + "testBody"
                + ", id=" + model.hashCode()
                + "]";
        assertEquals(expected, actual);
    }
}
