package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.encoder.Encoder;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusListener;
import org.junit.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;

public class AbstractSocketAppender_start_1_SDTest {

    /**
     * Simple {@link StatusListener} implementation that records every
     * {@link Status} object it receives.  This replaces the missing
     * {@code ListStatusListener} class in the test environment.
     */
    private static class RecordingStatusListener implements StatusListener {
        private final List<Status> statusList = new ArrayList<>();

        @Override
        public void addStatusEvent(Status status) {
            statusList.add(status);
        }

        public List<Status> getStatusList() {
            return statusList;
        }
    }

    /**
     * Minimal concrete implementation of {@link AbstractSocketAppender}
     * required for exercising the {@code start()} method.
     *
     * <p>The abstract {@code getPST()} method (present in the version of
     * Logback used for the kata) is implemented to return {@code null}
     * because the test does not need a real encoder.</p>
     */
    private static class TestSocketAppender extends AbstractSocketAppender<Object> {

        @Override
        protected void append(Object eventObject) {
            // No‑op – we are only interested in the lifecycle behaviour.
        }

        /**
         * The abstract method required by {@link AbstractSocketAppender}.
         * The concrete type is not relevant for this test, therefore a
         * {@code null} encoder is returned.
         */
        @Override
        protected Encoder<Object> getPST() {
            return null;
        }
    }

    @Test
    public void testStart() {
        // Create the appender without configuring mandatory properties.
        TestSocketAppender appender = new TestSocketAppender();

        // Attach a listener that records all status messages emitted by the appender.
        RecordingStatusListener statusListener = new RecordingStatusListener();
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
