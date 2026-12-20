package ch.qos.logback.core.model;

import ch.qos.logback.core.model.Model;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link Model#markAsSkipped()}.
 */
public class Model_markAsSkipped_4_SBTest {

    @Test
    public void testMarkAsSkipped() throws Exception {
        // Arrange: create a fresh Model instance
        Model model = new Model();

        // Use reflection to access the private 'skipped' field
        Field skippedField = Model.class.getDeclaredField("skipped");
        skippedField.setAccessible(true);

        // Verify the initial state is false (or the default value)
        boolean initiallySkipped = (boolean) skippedField.get(model);
        assertFalse("Model should not be marked as skipped initially", initiallySkipped);

        // Act: invoke the method under test
        model.markAsSkipped();

        // Assert: the 'skipped' flag must now be true
        boolean afterMark = (boolean) skippedField.get(model);
        assertTrue("Model should be marked as skipped after calling markAsSkipped()", afterMark);
    }
}
