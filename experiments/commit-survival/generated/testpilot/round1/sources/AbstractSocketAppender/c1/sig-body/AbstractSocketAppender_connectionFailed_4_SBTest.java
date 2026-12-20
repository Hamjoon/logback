package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;

import java.lang.reflect.Field;
import java.net.ConnectException;
import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.assertEquals;

/**
 * Tests for {@link AbstractSocketAppender#connectionFailed(SocketConnector, Exception)}.
 */
public class AbstractSocketAppender_connectionFailed_4_SBTest {

    /**
     * Concrete implementation of {@link AbstractSocketAppender} that records the messages
     * passed to {@code addInfo} so that they can be asserted in the test.
     */
    private static class TestSocketAppender extends AbstractSocketAppender<Object> {
        final List<String> infos = new ArrayList<>();

        @Override
        public String getRemoteHost() {
            return "localhost";
        }

        @Override
        public int getPort() {
            return 0;
        }

        @Override
        protected void append(Object eventObject) {
            // No‑op – not needed for this test.
        }

        @Override
        protected void addInfo(String msg) {
            infos.add(msg);
        }
    }

    @Test
    public void testConnectionFailed() throws Exception {
        TestSocketAppender appender = new TestSocketAppender();

        // Force a known peerId value (the method under test concatenates this value).
        Field peerIdField = AbstractSocketAppender.class.getDeclaredField("peerId");
        peerIdField.setAccessible(true);
        peerIdField.set(appender, "myPeer:");

        // 1. InterruptedException → "connector interrupted"
        appender.infos.clear();
        appender.connectionFailed(null, new InterruptedException("interrupted"));
        assertEquals(1, appender.infos.size());
        assertEquals("connector interrupted", appender.infos.get(0));

        // 2. ConnectException → "<peerId>connection refused"
        appender.infos.clear();
        appender.connectionFailed(null, new ConnectException("refused"));
        assertEquals(1, appender.infos.size());
        assertEquals("myPeer:connection refused", appender.infos.get(0));

        // 3. Any other Exception → "<peerId><exception>"
        appender.infos.clear();
        RuntimeException other = new RuntimeException("boom");
        appender.connectionFailed(null, other);
        assertEquals(1, appender.infos.size());
        assertEquals("myPeer:" + other, appender.infos.get(0));
    }
}
