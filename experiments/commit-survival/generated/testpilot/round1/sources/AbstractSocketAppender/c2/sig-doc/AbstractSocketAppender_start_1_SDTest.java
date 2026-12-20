package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.ListStatusListener;
import org.junit.Test;
import static org.junit.Assert.*;

public class AbstractSocketAppender_start_1_SDTest {

    /**
     * A minimal concrete implementation of {@link AbstractSocketAppender}
     * required for testing the {@code start()} method.
     */
    private static class TestSocketAppender extends AbstractSocketAppender<Object> {
        @Override
        protected void append(Object eventObject) {
            // No‑op: we are only interested in the lifecycle behaviour.
        }
    }

    @Test
    public void testStart() {
        // Create the appender without configuring mandatory properties.
        TestSocketAppender appender = new TestSocketAppender();

        // Attach a listener that records all status messages emitted by the appender.
        ListStatusListener statusListener = new ListStatusListener();
        appender.addStatusListener(statusListener);

        // Invoke the method under test.
        appender.start();

        // The appender must not be marked as started because required
        // configuration (remoteHost and port) is missing.
        assertFalse("Appender should not be started when required properties are missing",
                appender.isStarted());

        // Verify that exactly two error statuses have been recorded:
        // one for the missing remote host and one for the missing port.
        long errorCount = statusListener.getStatusList()
                .stream()
                .filter(s -> s.getLevel() == Status.ERROR)
                .count();

        assertEquals("Two configuration errors are expected (remoteHost and port)",
                2L, errorCount);
    }
}
