package ch.qos.logback.core.model;

import ch.qos.logback.core.model.Model;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

/**
 * Tests for {@link Model#markAsSkipped()}.
 */
public class Model_markAsSkipped_4_STest {

    @Test
    public void testMarkAsSkipped() throws Exception {
        // Arrange: create a fresh Model instance
        Model model = new Model();

        // Act & Assert: verify the model is not skipped initially
        boolean initiallySkipped = readSkippedState(model);
        assertFalse("Model should not be skipped before calling markAsSkipped()", initiallySkipped);

        // Act: mark the model as skipped
        model.markAsSkipped();

        // Assert: verify the model reports it is now skipped
        boolean afterSkipped = readSkippedState(model);
        assertTrue("Model should be marked as skipped after calling markAsSkipped()", afterSkipped);
    }

    /**
     * Helper that tries to read the "skipped" state from a Model instance.
     * It first looks for a public {@code isSkipped()} method; if not found,
     * it falls back to a private {@code skipped} field via reflection.
     *
     * @param model the Model instance
     * @return the current skipped state
     * @throws Exception if neither accessor nor field can be found
     */
    private boolean readSkippedState(Model model) throws Exception {
        // Prefer a public accessor if it exists
        try {
            Method isSkippedMethod = Model.class.getMethod("isSkipped");
            Object result = isSkippedMethod.invoke(model);
            return (Boolean) result;
        } catch (NoSuchMethodException ignored) {
            // No public accessor – fall back to a private field
        }

        // Look for a field named "skipped"
        Field skippedField = Model.class.getDeclaredField("skipped");
        skippedField.setAccessible(true);
        Object fieldValue = skippedField.get(model);
        return (Boolean) fieldValue;
    }
}
