package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link Model#isSkipped()}.
 */
public class Model_isSkipped_7_SBTest {

    @Test
    public void testIsSkipped() throws Exception {
        // Create a fresh Model instance
        Model model = new Model();

        // Access the private 'skipped' field via reflection
        Field skippedField = Model.class.getDeclaredField("skipped");
        skippedField.setAccessible(true);

        // Case 1: skipped = false (default)
        // Ensure the field is false (or set it explicitly)
        skippedField.setBoolean(model, false);
        assertFalse("Model should report not skipped when 'skipped' is false", model.isSkipped());

        // Case 2: skipped = true
        skippedField.setBoolean(model, true);
        assertTrue("Model should report skipped when 'skipped' is true", model.isSkipped());
    }
}
