package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.spi.PreSerializationTransformer;
import ch.qos.logback.core.util.Duration;
import ch.qos.logback.core.status.Status;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests the {@code start()} method of {@link AbstractSocketAppender}.
 */
public class AbstractSocketAppender_start_1_SBTest {

    /**
     * A minimal concrete implementation of {@link AbstractSocketAppender}
     * required for exercising the {@code start()} logic.
     */
    private static class TestSocketAppender extends AbstractSocketAppender<String> {

        @Override
        protected void append(String eventObject) {
            // No‑op for the test
        }

        /**
         * The {@link AbstractSocketAppender} requires a concrete
         * {@link PreSerializationTransformer}.  For the purpose of this
         * test we simply return the UTF‑8 bytes of the string.
         */
        @Override
        protected PreSerializationTransformer<String> getPST() {
            return new PreSerializationTransformer<String>() {
                @Override
                public byte[] transform(String event) {
                    return event.getBytes();
                }
            };
        }

        // The following methods are not abstract in the current Logback version,
        // but we keep them as simple no‑ops for completeness.
        protected void connectSocketAndDispatchEvents() {
            // No‑op – we never reach this in the error path
        }

        protected Object createConnector(java.net.InetAddress address,
                                         int port,
                                         int timeout,
                                         long reconnectionDelay) {
            // Return a dummy connector; it will never be used in the error scenario
            return new Object();
        }

        @Override
        public void start() {
            super.start(); // invoke the real start logic we want to test
        }
    }

    @Test
    public void testStart() {
        // Arrange: create the appender with deliberately invalid configuration
        TestSocketAppender appender = new TestSocketAppender();
        appender.setName("TEST");
        appender.setContext(new ContextBase());

        // Invalid configuration: no remote host and no port
        appender.setRemoteHost(null);
        appender.setPort(0);
        appender.setQueueSize(1);               // a valid queue size so we only hit the host/port errors
        appender.setReconnectionDelay(new Duration(0));

        // Act: invoke start()
        appender.start();

        // Assert: the appender must not be started
        assertFalse("Appender should not be started when configuration is invalid", appender.isStarted());

        // Retrieve the status messages recorded during start()
        java.util.List<Status> statusList = appender.getStatusManager().getCopyOfStatusList();

        // Verify that the expected error messages are present
        assertThat("Missing error about port configuration",
                statusList,
                Matchers.hasItem(Matchers.hasProperty("message",
                        Matchers.containsString("No port was configured for appender"))));

        assertThat("Missing error about remote host configuration",
                statusList,
                Matchers.hasItem(Matchers.hasProperty("message",
                        Matchers.containsString("No remote host was configured for appender"))));
    }
}
