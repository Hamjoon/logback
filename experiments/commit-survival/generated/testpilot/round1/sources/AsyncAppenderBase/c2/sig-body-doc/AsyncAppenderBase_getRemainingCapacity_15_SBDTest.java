package ch.qos.logback.core;

import ch.qos.logback.core.AsyncAppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class AsyncAppenderBase_getRemainingCapacity_15_SBDTest {

    @Test
    public void testGetRemainingCapacity() {
        // Create an AsyncAppenderBase that works with String events
        AsyncAppenderBase<String> appender = new AsyncAppenderBase<>();

        // Configure a small queue so we can observe capacity changes clearly
        int queueSize = 2;
        appender.setQueueSize(queueSize);
        // Use non‑blocking mode to avoid the test hanging if the queue becomes full
        appender.setBlocking(false);
        // Initialise the appender (creates the underlying BlockingQueue)
        appender.start();

        // Initially the queue is empty, so remaining capacity should equal the queue size
        assertEquals("Initial remaining capacity should be equal to queue size",
                queueSize, appender.getRemainingCapacity());

        // Append one event – capacity should decrease by one
        appender.append("event1");
        assertEquals("Remaining capacity after one append should be queueSize-1",
                queueSize - 1, appender.getRemainingCapacity());

        // Append a second event – capacity should be zero
        appender.append("event2");
        assertEquals("Remaining capacity after filling the queue should be 0",
                0, appender.getRemainingCapacity());

        // Clean up
        appender.stop();
    }
}
