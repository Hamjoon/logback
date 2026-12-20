package ch.qos.logback.core;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;

class ContextBaseGetObjectTest {

    /**
     * Compatibility wrapper for legacy test discovery.
     *
     * <p>
     * Some test runners (or CI configurations) may still refer to the old class name
     * {@code ContextBase_getObject_Test}. To keep those selectors working without having to
     * change the build configuration, we provide a thin wrapper that simply extends the
     * correctly‑named test class.
     * </p>
     */
    class ContextBase_getObject_Test extends ContextBaseGetObjectTest {
        // No additional code needed – all test methods are inherited.
    }

    @Test
    void shouldReturnObjectPreviouslyPutIntoContext() {
        // Arrange
        ContextBase context = new ContextBase();
        String key = "sampleKey";
        String expectedValue = "sampleValue";
        // Act
        context.putObject(key, expectedValue);
        Object actualValue = context.getObject(key);
        // Assert
        assertEquals(expectedValue, actualValue, "The value retrieved from the context should match the value that was put in.");
    }

    @Test
    void shouldReturnNullWhenKeyIsNotPresent() {
        // Arrange
        ContextBase context = new ContextBase();
        String missingKey = "nonExistingKey";
        // Act
        Object result = context.getObject(missingKey);
        // Assert
        assertNull(result, "When a key is not present in the context, getObject should return null.");
    }
}
