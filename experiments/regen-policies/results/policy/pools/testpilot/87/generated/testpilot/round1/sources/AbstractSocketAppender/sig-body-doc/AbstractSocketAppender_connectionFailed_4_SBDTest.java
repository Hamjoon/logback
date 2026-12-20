package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;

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
    }

    @Test
    public void testConnectionFailed() {
        TestAppender appender = new TestAppender();

        // 1. InterruptedException → "connector interrupted"
        appender.connectionFailed(null, new InterruptedException());
        assertEquals("connector interrupted", appender.lastInfo);

        // 2. ConnectException → peerId + "connection refused"
        appender.lastInfo = null;
        appender.peerId = "peerId ";
        appender.connectionFailed(null, new ConnectException());
        assertEquals("peerId connection refused", appender.lastInfo);

        // 3. Any other Exception → peerId + ex.toString()
        appender.lastInfo = null;
        appender.peerId = "peerId ";
        RuntimeException other = new RuntimeException("boom");
        appender.connectionFailed(null, other);
        assertEquals("peerId " + other.toString(), appender.lastInfo);
    }
}
