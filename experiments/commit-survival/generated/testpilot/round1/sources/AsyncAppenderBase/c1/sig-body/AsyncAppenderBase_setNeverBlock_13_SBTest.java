package ch.qos.logback.core;

import ch.qos.logback.core.AsyncAppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link AsyncAppenderBase#setNeverBlock(boolean)}.
 */
public class AsyncAppenderBase_setNeverBlock_13_SBTest {

    /**
     * Verifies that {@code setNeverBlock} correctly updates the internal {@code neverBlock}
     * flag of an {@link AsyncAppenderBase} instance.
     */
    @Test
    public void testSetNeverBlock() throws Exception {
        // Create a minimal concrete subclass of the abstract AsyncAppenderBase.
        AsyncAppenderBase<Object> appender = new AsyncAppenderBase<Object>() {
            @Override
            protected void append(Object eventObject) {
                // No-op for testing purposes.
            }
        };

        // Use reflection to obtain the private 'neverBlock' field.
        Field neverBlockField = AsyncAppenderBase.class.getDeclaredField("neverBlock");
        neverBlockField.setAccessible(true);

        // Default value should be false (as per Logback's source).
        assertFalse("Initial neverBlock flag should be false", (boolean) neverBlockField.get(appender));

        // Set to true and verify.
        appender.setNeverBlock(true);
        assertTrue("neverBlock flag should be true after setNeverBlock(true)",
                (boolean) neverBlockField.get(appender));

        // Set back to false and verify again.
        appender.setNeverBlock(false);
        assertFalse("neverBlock flag should be false after setNeverBlock(false)",
                (boolean) neverBlockField.get(appender));
    }
}
