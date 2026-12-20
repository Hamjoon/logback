package ch.qos.logback.core.model;

import ch.qos.logback.core.model.Model;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.lang.reflect.Field;

/**
 * Tests for {@link Model#markAsSkipped()}.
 */
public class Model_markAsSkipped_4_SBTest {

    @Test
    public void testMarkAsSkipped() throws Exception {
        // Arrange: create a fresh Model instance
        Model model = new Model();

        // Use reflection to obtain the private 'skipped' field
        Field skippedField = Model.class.getDeclaredField("skipped");
        skippedField.setAccessible(true);

        // Pre‑condition: the model should not be marked as skipped initially
        boolean before = (boolean) skippedField.get(model);
        assertThat("Model should not be skipped before calling markAsSkipped()", before, Matchers.is(false));

        // Act: invoke the method under test
        model.markAsSkipped();

        // Assert: the private 'skipped' flag must now be true
        boolean after = (boolean) skippedField.get(model);
        assertThat("Model should be marked as skipped after calling markAsSkipped()", after, Matchers.is(true));
    }
}
