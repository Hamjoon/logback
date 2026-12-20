package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;

import java.lang.reflect.Field;
import java.net.ConnectException;
import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;

public class AbstractSocketAppender_connectionFailed_4_SBDTest {

    // Minimal concrete subclass that records calls to addInfo
    private static class TestAppender extends AbstractSocketAppender<String> {
        final List<String> infos = new ArrayList<>();

        @Override
        protected void append(String eventObject) {
            // no‑op
        }

        @Override
        public void start() {
            // no‑op
        }

        @Override
        public void stop() {
            // no‑op
        }

        @Override
        public void addInfo(String msg) {
            infos.add(msg);
        }

        // Abstract method introduced in AbstractSocketAppender
        @Override
        protected PostProcessor<String> getPST() {
            // not needed for this test
            return null;
        }
    }

    /** Helper to set the private {@code peerId} field via reflection. */
    private static void setPeerId(AbstractSocketAppender<?> appender, String peerId) {
        try {
            Field f = AbstractSocketAppender.class.getDeclaredField("peerId");
            f.setAccessible(true);
            f.set(appender, peerId);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @Test
    public void testConnectionFailed() {
        TestAppender appender = new TestAppender();

        // set a deterministic peerId (the field is private, so we use reflection)
        setPeerId(appender, "peer-");

        // 1. InterruptedException → specific message
        appender.connectionFailed(null, new InterruptedException("interrupted"));
        assertEquals(1, appender.infos.size());
        assertEquals("connector interrupted", appender.infos.get(0));
        appender.infos.clear();

        // 2. ConnectException → peerId + "connection refused"
        appender.connectionFailed(null, new ConnectException("refused"));
        assertEquals(1, appender.infos.size());
        assertEquals("peer-connection refused", appender.infos.get(0));
        appender.infos.clear();

        // 3. Any other exception → peerId + exception.toString()
        RuntimeException other = new RuntimeException("boom");
        appender.connectionFailed(null, other);
        assertEquals(1, appender.infos.size());
        assertEquals("peer-" + other.toString(), appender.infos.get(0));
    }
}
