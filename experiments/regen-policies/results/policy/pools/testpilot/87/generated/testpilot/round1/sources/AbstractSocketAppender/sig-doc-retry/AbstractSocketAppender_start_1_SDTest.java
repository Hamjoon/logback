package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import org.hamcrest.Matchers;

import java.util.List;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests the {@link AbstractSocketAppender#start()} method.
 */
public class AbstractSocketAppender_start_1_SDTest {

    /**
     * A minimal concrete implementation of {@link AbstractSocketAppender}
     * that does not try to open a real socket.
     */
    private static class DummyAppender extends AbstractSocketAppender<Object> {

        @Override
        protected void append(Object eventObject) {
            // No‑op – we are only interested in the start() logic.
        }

        /**
         * {@link AbstractSocketAppender} declares this method as abstract.
         * For the purpose of this test the transport is never used because
         * the start‑up should fail before it is accessed, therefore we can
         * safely return {@code null}.
         */
        @Override
        protected ProtocolSocketTransport getPST() {
            return null;
        }
    }

    @Test
    public void testStart() {
        // Arrange: create the appender with a valid port but without a remote host.
        DummyAppender appender = new DummyAppender();
        appender.setContext(new ContextBase());
        appender.setPort(12345);          // a non‑zero port so that only the host check fails
        // remoteHost is left null on purpose

        // Act: invoke the method under test.
        appender.start();

        // Assert: the appender must not be started.
        assertFalse("Appender should not be started when remoteHost is missing", appender.isStarted());

        // The error should be recorded in the status manager.
        StatusManager sm = appender.getStatusManager();
        List<Status> statusList = sm.getCopyOfStatusList();

        // Verify that at least one error status mentions the missing remote host.
        boolean hasMissingHostError = statusList.stream()
                .anyMatch(s -> s.getLevel() == Status.ERROR &&
                               s.getMessage() != null &&
                               s.getMessage().contains("No remote host"));
        assertTrue("Expected an error status about missing remote host", hasMissingHostError);

        // Additionally, use a Hamcrest matcher for readability.
        assertThat("Status list should contain a message about the remote host",
                statusList,
                Matchers.hasItem(Matchers.<Status>hasProperty("message",
                        Matchers.containsString("No remote host"))));
    }
}
