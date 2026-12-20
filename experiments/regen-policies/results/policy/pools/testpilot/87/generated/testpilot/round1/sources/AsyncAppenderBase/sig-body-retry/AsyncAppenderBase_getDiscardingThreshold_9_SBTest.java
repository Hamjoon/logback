package ch.qos.logback.core;

import ch.qos.logback.core.AsyncAppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class AsyncAppenderBase_getDiscardingThreshold_9_SBTest {

    @Test
    public void testGetDiscardingThreshold() {
        // Create a concrete instance of the abstract AsyncAppenderBase using an anonymous subclass.
        AsyncAppenderBase<Object> appender = new AsyncAppenderBase<Object>() {
            @Override
            protected void append(Object eventObject) {
                // No‑op: we are only interested in the discardingThreshold behavior.
            }
        };

        // Verify the default discarding threshold (as defined by the class) is -1.
        // In Logback the default value is -1, meaning “no discarding”.
        assertEquals("Default discardingThreshold should be -1", -1, appender.getDiscardingThreshold());

        // Change the discarding threshold via the public setter.
        int newThreshold = 123;
        appender.setDiscardingThreshold(newThreshold);

        // Verify that the getter returns the value that was set.
        assertEquals("Getter should return the value set by the setter", newThreshold, appender.getDiscardingThreshold());
    }
}
