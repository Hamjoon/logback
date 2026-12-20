package ch.qos.logback.core;

import ch.qos.logback.core.AsyncAppenderBase;
import ch.qos.logback.core.spi.DeferredProcessingAware;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link AsyncAppenderBase#setDiscardingThreshold(int)}.
 */
public class AsyncAppenderBase_setDiscardingThreshold_9_SBTest {

    /**
     * Verifies that {@code setDiscardingThreshold} correctly updates the
     * internal {@code discardingThreshold} field.
     */
    @Test
    public void testSetDiscardingThreshold() throws Exception {
        // -----------------------------------------------------------------
        // Arrange – create a minimal concrete AsyncAppenderBase instance.
        // -----------------------------------------------------------------
        class DummyEvent implements DeferredProcessingAware {
            @Override
            public void prepareForDeferredProcessing() {
                // no‑op for the test
            }
        }

        AsyncAppenderBase<DummyEvent> appender = new AsyncAppenderBase<DummyEvent>() {
            // No additional behaviour required for this test.
        };

        // -----------------------------------------------------------------
        // Act – set a specific discarding threshold.
        // -----------------------------------------------------------------
        int expectedThreshold = 12345;
        appender.setDiscardingThreshold(expectedThreshold);

        // -----------------------------------------------------------------
        // Assert – the private field must now hold the value we set.
        // -----------------------------------------------------------------
        Field field = AsyncAppenderBase.class.getDeclaredField("discardingThreshold");
        field.setAccessible(true);
        int actualThreshold = (int) field.get(appender);
        assertEquals("discardingThreshold should be updated by setDiscardingThreshold",
                     expectedThreshold, actualThreshold);
    }
}
