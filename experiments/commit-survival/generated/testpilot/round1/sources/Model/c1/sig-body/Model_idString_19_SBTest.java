package ch.qos.logback.core.model;

import ch.qos.logback.core.model.Model;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Test class for {@link Model#idString()}.
 */
public class Model_idString_19_SBTest {

    @Test
    public void testIdString() throws Exception {
        // Create an anonymous concrete instance of Model (it may be abstract)
        Model model = new Model() {};

        // Use reflection to set the private fields used by idString()
        Field tagField = Model.class.getDeclaredField("tag");
        tagField.setAccessible(true);
        tagField.set(model, "myTag");

        Field lineNumberField = Model.class.getDeclaredField("lineNumber");
        lineNumberField.setAccessible(true);
        lineNumberField.setInt(model, 42);

        // Expected format: "<tag> at line lineNumber"
        String expected = "<myTag> at line 42";

        // Verify that idString() produces the expected result
        assertEquals(expected, model.idString());
    }
}
