package ch.qos.logback.core.model;

import ch.qos.logback.core.model.Model;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

public class Model_isSkipped_7_STest {

    @Test
    public void testIsSkipped() throws Exception {
        // Create a fresh Model instance
        Model model = new Model();

        // Access the private 'skipped' field via reflection
        Field skippedField = Model.class.getDeclaredField("skipped");
        skippedField.setAccessible(true);

        // Set the field to true and verify isSkipped() returns true
        skippedField.setBoolean(model, true);
        assertTrue("Model should report skipped when the internal flag is true", model.isSkipped());

        // Set the field to false and verify isSkipped() returns false
        skippedField.setBoolean(model, false);
        assertFalse("Model should report not skipped when the internal flag is false", model.isSkipped());
    }
}
