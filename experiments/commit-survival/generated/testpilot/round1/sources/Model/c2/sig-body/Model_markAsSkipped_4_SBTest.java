package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link Model#markAsSkipped()}.
 */
public class Model_markAsSkipped_4_SBTest {

    @Test
    public void testMarkAsSkipped() throws Exception {
        // Arrange: create a fresh Model instance.
        Model model = new Model();

        // Use reflection to access the private 'skipped' field.
        Field skippedField = Model.class.getDeclaredField("skipped");
        skippedField.setAccessible(true);

        // Pre‑condition: the model should not be marked as skipped initially.
        assertFalse("Model should not be skipped before calling markAsSkipped()", 
                    (Boolean) skippedField.get(model));

        // Act: invoke the method under test.
        model.markAsSkipped();

        // Assert: the private flag must now be true.
        assertTrue("Model should be marked as skipped after calling markAsSkipped()", 
                   (Boolean) skippedField.get(model));
    }
}
