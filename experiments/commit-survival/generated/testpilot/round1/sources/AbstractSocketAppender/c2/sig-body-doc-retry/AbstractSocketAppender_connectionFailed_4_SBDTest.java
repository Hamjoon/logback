package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;

import java.net.ConnectException;
import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.assertEquals;

/**
 * Fixed test for {@link AbstractSocketAppender#connectionFailed(AbstractSocketAppender.SocketConnector, Exception)}.
 *
 * <p>The original test failed because:
 * <ul>
 *   <li>{@code AbstractSocketAppender} defines an abstract {@code getPST()} method that was not implemented.</li>
 *   <li>{@code addInfo(String)} must be {@code public} to satisfy the {@code ContextAware} contract.</li>
 *   <li>{@code peerId} is a private field – we set it via reflection.</li>
 *   <li>The inner class {@code SocketConnector} is not visible from the test, so we pass {@code null}
 *       (the implementation tolerates a {@code null} connector when only the exception is relevant).</li>
 * </ul>
 */
public class AbstractSocketAppender_connectionFailed_4_SBDTest {

    /**
     * Minimal concrete subclass that records the messages passed to {@code addInfo}.
     */
    private static class TestAppender extends AbstractSocketAppender<Object> {

        private final List<String> infoMessages = new ArrayList<>();

        TestAppender(String peerId) {
            // set the private {@code peerId} field via reflection
            try {
                java.lang.reflect.Field f = AbstractSocketAppender.class.getDeclaredField("peerId");
                f.setAccessible(true);
                f.set(this, peerId);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }

        @Override
        protected void append(Object eventObject) {
            // No‑op – not needed for this test.
        }

        @Override
        public void start() {
            // start the appender so that the internal {@code started} flag is true
            super.start();
        }

        @Override
        public void stop() {
            super.stop();
        }

        /**
         * The abstract method required by {@link AbstractSocketAppender}.
         * It is not used by the test, so we simply return {@code null}.
         */
        @Override
        protected Object getPST() {
            return null;
        }

        @Override
        public void addInfo(String msg) {
            // Record the message for later verification.
            infoMessages.add(msg);
        }

        List<String> getInfoMessages() {
            return infoMessages;
        }
    }

    @Test
    public void testConnectionFailed() {
        // Arrange – create the appender with a known peer identifier.
        TestAppender appender = new TestAppender("peer:");
        // The appender must be started so that internal state (e.g., started flag) is true.
        appender.start();

        // 1. InterruptedException case
        appender.connectionFailed(null, new InterruptedException());
        assertEquals("connector interrupted", appender.getInfoMessages().get(0));

        // 2. ConnectException case
        appender.connectionFailed(null, new ConnectException());
        assertEquals("peer:connection refused", appender.getInfoMessages().get(1));

        // 3. Generic exception case
        RuntimeException runtimeEx = new RuntimeException("boom");
        appender.connectionFailed(null, runtimeEx);
        assertEquals("peer:" + runtimeEx.toString(), appender.getInfoMessages().get(2));
    }
}
