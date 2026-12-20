package ch.qos.logback.core;

import ch.qos.logback.core.filter.Filter;
import ch.qos.logback.core.spi.FilterReply;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class UnsynchronizedAppenderBase_stop_5_STest {

    @Test
    public void testStop() {
        // Create a concrete UnsynchronizedAppenderBase instance (String events)
        UnsynchronizedAppenderBase<String> appender = new UnsynchronizedAppenderBase<String>() {
            @Override
            protected void append(String eventObject) {
                // No‑op: we are only interested in lifecycle behaviour
            }
        };

        // Start the appender and verify it is started
        appender.start();
        assertTrue("Appender should be started after start()", appender.isStarted());

        // Attach a simple filter and verify it is present
        Filter<String> filter = new Filter<String>() {
            @Override
            public FilterReply decide(String event) {
                return FilterReply.DENY;
            }
        };
        appender.addFilter(filter);
        assertThat("One filter should be attached", appender.getCopyOfAttachedFiltersList(), Matchers.hasSize(1));

        // Invoke stop()
        appender.stop();

        // After stop the appender must report not started
        assertFalse("Appender should not be started after stop()", appender.isStarted());

        // All filters must be cleared by stop()
        assertThat("Filters should be cleared after stop()", appender.getCopyOfAttachedFiltersList(), Matchers.empty());

        // Re‑invoking stop() must be safe and not throw an exception
        appender.stop(); // should be a no‑op
    }
}
