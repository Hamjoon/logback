package ch.qos.logback.core.model;

import ch.qos.logback.core.model.Model;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link Model#isSkipped()}.
 */
public class Model_isSkipped_7_SBTest {

    @Test
    public void testIsSkipped() throws Exception {
        // Create a fresh Model instance (assumes a public no‑arg constructor exists)
        Model model = new Model();

        // Access the private 'skipped' field via reflection
        Field skippedField = Model.class.getDeclaredField("skipped");
        skippedField.setAccessible(true);

        // Scenario 1: skipped = true
        skippedField.setBoolean(model, true);
        assertTrue("Model should report skipped = true", model.isSkipped());

        // Scenario 2: skipped = false
        skippedField.setBoolean(model, false);
        assertFalse("Model should report skipped = false", model.isSkipped());
    }
}
