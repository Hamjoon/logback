package ch.qos.logback.core.model;

import ch.qos.logback.core.model.Model;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link Model#idString()}.
 */
public class Model_idString_19_SBTest {

    @Test
    public void testIdString() throws Exception {
        // Arrange: create a Model instance and inject test values for the
        // private fields 'tag' and 'lineNumber' that idString() uses.
        Model model = new Model();

        // Use reflection to set the private 'tag' field.
        Field tagField = Model.class.getDeclaredField("tag");
        tagField.setAccessible(true);
        tagField.set(model, "testTag");

        // Use reflection to set the private 'lineNumber' field.
        Field lineNumberField = Model.class.getDeclaredField("lineNumber");
        lineNumberField.setAccessible(true);
        lineNumberField.setInt(model, 42);

        // Act: call the method under test.
        String result = model.idString();

        // Assert: verify the format matches the expected string.
        assertEquals("<testTag> at line 42", result);
    }
}
