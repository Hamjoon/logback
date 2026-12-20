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
        // Create a fresh Model instance.
        Model model = new Model();

        // By default the 'skipped' flag should be false.
        assertFalse("Model should not be skipped by default", model.isSkipped());

        // Use reflection to flip the private 'skipped' field to true.
        Field skippedField = Model.class.getDeclaredField("skipped");
        skippedField.setAccessible(true);
        skippedField.setBoolean(model, true);

        // Now isSkipped() should report true.
        assertTrue("Model should report skipped after field manipulation", model.isSkipped());
    }
}
