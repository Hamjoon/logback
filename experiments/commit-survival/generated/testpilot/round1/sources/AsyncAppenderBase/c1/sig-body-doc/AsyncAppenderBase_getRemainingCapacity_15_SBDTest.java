package ch.qos.logback.core;

import ch.qos.logback.core.AsyncAppenderBase;
import ch.qos.logback.core.spi.DeferredProcessingAware;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link AsyncAppenderBase#getRemainingCapacity()}.
 */
public class AsyncAppenderBase_getRemainingCapacity_15_SBDTest {

    @Test
    public void testGetRemainingCapacity() {
        // Create a minimal concrete AsyncAppenderBase instance.
        AsyncAppenderBase<DeferredProcessingAware> appender = new AsyncAppenderBase<DeferredProcessingAware>() {
            @Override
            protected void appendLoopOnAppenders(DeferredProcessingAware eventObject) {
                // No‑op: we only need the queue behaviour for this test.
            }
        };

        // Configure a small queue so the capacity changes are easy to observe.
        appender.setQueueSize(2);
        appender.start();

        // Initially the queue is empty, so remaining capacity equals the queue size.
        assertEquals("Initial remaining capacity should be 2", 2, appender.getRemainingCapacity());

        // Enqueue the first event and verify the capacity drops by one.
        DeferredProcessingAware event1 = Mockito.mock(DeferredProcessingAware.class);
        appender.append(event1);
        assertEquals("Remaining capacity after one event should be 1", 1, appender.getRemainingCapacity());

        // Enqueue a second event; the queue should now be full.
        DeferredProcessingAware event2 = Mockito.mock(DeferredProcessingAware.class);
        appender.append(event2);
        assertEquals("Remaining capacity after two events should be 0", 0, appender.getRemainingCapacity());

        // Clean up.
        appender.stop();
    }
}
