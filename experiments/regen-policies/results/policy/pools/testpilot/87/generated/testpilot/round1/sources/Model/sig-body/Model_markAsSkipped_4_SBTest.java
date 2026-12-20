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
        // Arrange: create a fresh Model instance
        Model model = new Model();

        // Act: invoke the method under test
        model.markAsSkipped();

        // Assert: the private 'skipped' field should now be true
        Field skippedField = Model.class.getDeclaredField("skipped");
        skippedField.setAccessible(true);
        Object value = skippedField.get(model);
        assertTrue("The 'skipped' flag should be true after markAsSkipped()", Boolean.TRUE.equals(value));
    }
}
