package ch.qos.logback.core.model;

import ch.qos.logback.core.model.Model;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

public class Model_idString_19_SBTest {

    @Test
    public void testIdString() throws Exception {
        // Arrange: create a Model instance and set its internal state
        Model model = new Model();

        // Use reflection to set the private/package‑private fields 'tag' and 'lineNumber'
        Field tagField = Model.class.getDeclaredField("tag");
        tagField.setAccessible(true);
        tagField.set(model, "myTag");

        Field lineNumberField = Model.class.getDeclaredField("lineNumber");
        lineNumberField.setAccessible(true);
        lineNumberField.setInt(model, 42);

        // Act: invoke the method under test
        String result = model.idString();

        // Assert: verify the format is exactly as defined in Model#idString()
        String expected = "<myTag> at line 42";
        assertEquals("The idString() output should match the expected format.", expected, result);
    }
}
