package ch.qos.logback.core.sift;

import ch.qos.logback.core.Appender;
import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.util.Duration;
import org.junit.Test;

import static org.junit.Assert.*;

public class SiftingAppenderBase_getTimeout_1_SBTest {

    @Test
    public void testGetTimeout() {
        // Create a minimal concrete subclass of the abstract SiftingAppenderBase
        SiftingAppenderBase<Object> appender = new SiftingAppenderBase<Object>() {
            @Override
            protected Appender<Object> buildAppender(Object eventObject) {
                // Return a no‑op appender – we only need a concrete instance for the test
                return new AppenderBase<Object>() {
                    @Override
                    protected void append(Object eventObject) {
                        // no‑op
                    }
                };
            }

            @Override
            protected boolean eventMarksEndOfLife(Object eventObject) {
                // For the purpose of this test the lifecycle handling is irrelevant.
                // Returning false means the appender does not consider the event as
                // marking the end of its life.
                return false;
            }
        };

        // By default the timeout should be null
        assertNull("Default timeout must be null", appender.getTimeout());

        // Set a specific timeout and verify the getter returns the same instance/value
        Duration expected = new Duration(5_000L); // 5 seconds
        appender.setTimeout(expected);

        // The getter should return the exact object we set
        assertSame("Getter should return the same Duration instance that was set", expected, appender.getTimeout());

        // And it should be equal in terms of value
        assertEquals("Getter should return a Duration equal to the one set", expected, appender.getTimeout());
    }
}
