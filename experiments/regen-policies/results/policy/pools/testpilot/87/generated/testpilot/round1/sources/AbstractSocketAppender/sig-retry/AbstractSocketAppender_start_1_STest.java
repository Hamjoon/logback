package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.encoder.Encoder;
import ch.qos.logback.core.status.Status;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests the {@link AbstractSocketAppender#start()} method.
 */
public class AbstractSocketAppender_start_1_STest {

    /**
     * Minimal concrete implementation of {@link AbstractSocketAppender}
     * required for testing the {@code start()} logic.
     */
    private static class TestAppender extends AbstractSocketAppender<Object> {

        @Override
        protected void append(Object eventObject) {
            // No‑op – we are only interested in the start() behaviour.
        }

        @Override
        public Encoder<Object> getEncoder() {
            return null;
        }

        @Override
        public void setEncoder(Encoder<Object> encoder) {
            // No‑op
        }

        /**
         * {@link AbstractSocketAppender} declares an abstract {@code getPST()}
         * method (used internally for logging).  For the purpose of this test a
         * simple stub returning {@code null} is sufficient.
         */
        @Override
        protected String getPST() {
            return null;
        }

        /** Expose the status list for assertions. */
        public java.util.List<Status> getStatusList() {
            return this.getStatusManager().getCopyOfStatusList();
        }
    }

    @Test
    public void testStart() {
        // -------------------------------------------------
        // 1. Successful start – both host and port are set
        // -------------------------------------------------
        TestAppender okAppender = new TestAppender();
        okAppender.setRemoteHost("localhost");
        okAppender.setPort(12345);
        okAppender.start();

        assertTrue("Appender should be started when host and port are valid", okAppender.isStarted());
        assertThat("No error status should be present on successful start",
                okAppender.getStatusList(),
                Matchers.not(Matchers.hasItem(Matchers.hasProperty("level", Matchers.equalTo(Status.ERROR)))));

        // -------------------------------------------------
        // 2. Failure when remote host is missing
        // -------------------------------------------------
        TestAppender missingHost = new TestAppender();
        missingHost.setPort(12345);
        missingHost.start();

        assertFalse("Appender must not start without a remote host", missingHost.isStarted());
        assertThat("Error status about missing remote host should be recorded",
                missingHost.getStatusList(),
                Matchers.hasItem(Matchers.hasProperty("message",
                        Matchers.containsString("No remote host"))));

        // -------------------------------------------------
        // 3. Failure when port is not set (or <= 0)
        // -------------------------------------------------
        TestAppender missingPort = new TestAppender();
        missingPort.setRemoteHost("localhost");
        missingPort.start();

        assertFalse("Appender must not start without a valid port", missingPort.isStarted());
        assertThat("Error status about missing port should be recorded",
                missingPort.getStatusList(),
                Matchers.hasItem(Matchers.hasProperty("message",
                        Matchers.containsString("No port"))));
    }
}
