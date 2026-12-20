package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;
import java.net.ConnectException;

/**
 * Tests for {@link AbstractSocketAppender#connectionFailed(SocketConnector, Exception)}.
 */
public class AbstractSocketAppender_connectionFailed_4_SBDTest {

    /**
     * Minimal concrete implementation of {@link AbstractSocketAppender} that records
     * the last message passed to {@code addInfo}. The test exercises the three
     * branches of {@code connectionFailed}: {@code InterruptedException},
     * {@code ConnectException}, and any other {@code Exception}.
     */
    private static class TestAppender extends AbstractSocketAppender<Object> {
        String lastInfo;

        @Override
        protected void append(Object eventObject) {
            // no‑op – not needed for this test
        }

        @Override
        public String getRemoteHost() {
            return "localhost";
        }

        @Override
        public void start() {
            // no‑op – not needed for this test
        }

        @Override
        public void stop() {
            // no‑op – not needed for this test
        }

        @Override
        public void addInfo(String msg) {
            // capture the message instead of delegating to the real logger
            this.lastInfo = msg;
        }

        /**
         * The abstract {@code getPST()} method from {@link AbstractSocketAppender}
         * is not needed for this test, so we simply return {@code null}.
         */
        @Override
        public String getPST() {
            return null;
        }
    }

    /**
     * Utility that uses reflection to set the private {@code peerId} field of
     * {@link AbstractSocketAppender}. This avoids exposing the field just for the
     * sake of the test while keeping the original visibility unchanged.
     */
    private static void setPeerId(AbstractSocketAppender<?> appender, String value) {
        try {
            Field f = AbstractSocketAppender.class.getDeclaredField("peerId");
            f.setAccessible(true);
            f.set(appender, value);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @Test
    public void testConnectionFailed() {
        TestAppender appender = new TestAppender();

        // 1. InterruptedException → "connector interrupted"
        appender.connectionFailed(null, new InterruptedException());
        assertEquals("connector interrupted", appender.lastInfo);

        // 2. ConnectException → peerId + "connection refused"
        appender.lastInfo = null;
        setPeerId(appender, "peerId ");
        appender.connectionFailed(null, new ConnectException());
        assertEquals("peerId connection refused", appender.lastInfo);

        // 3. Any other Exception → peerId + ex.toString()
        appender.lastInfo = null;
        setPeerId(appender, "peerId ");
        RuntimeException other = new RuntimeException("boom");
        appender.connectionFailed(null, other);
        assertEquals("peerId " + other.toString(), appender.lastInfo);
    }
}
