package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import java.net.ConnectException;
import java.util.ArrayList;
import java.util.List;
import static org.junit.Assert.*;

public class AbstractSocketAppender_connectionFailed_4_SBTest {

    // Concrete subclass that captures info messages
    private static class TestAppender extends AbstractSocketAppender<Object> {
        private final List<String> infos = new ArrayList<>();

        TestAppender() {
            // peerId is used in the messages; include a trailing space as in the original implementation
            this.peerId = "localhost:1234 ";
        }

        @Override
        protected String getRemoteHost() {
            return "localhost";
        }

        @Override
        protected int getPort() {
            return 1234;
        }

        @Override
        protected java.net.InetAddress getRemoteAddress() {
            return null;
        }

        @Override
        protected void append(Object eventObject) {
            // no‑op for testing
        }

        @Override
        protected void addInfo(String msg) {
            infos.add(msg);
        }

        List<String> getInfos() {
            return infos;
        }
    }

    @Test
    public void testConnectionFailed() {
        TestAppender appender = new TestAppender();

        // 1. InterruptedException → "connector interrupted"
        appender.connectionFailed(null, new InterruptedException());
        assertEquals(1, appender.getInfos().size());
        assertEquals("connector interrupted", appender.getInfos().get(0));
        appender.getInfos().clear();

        // 2. ConnectException → "<peerId>connection refused"
        appender.connectionFailed(null, new ConnectException());
        assertEquals(1, appender.getInfos().size());
        assertEquals("localhost:1234 connection refused", appender.getInfos().get(0));
        appender.getInfos().clear();

        // 3. Any other exception → "<peerId><exception>"
        RuntimeException other = new RuntimeException("boom");
        appender.connectionFailed(null, other);
        assertEquals(1, appender.getInfos().size());
        assertEquals("localhost:1234 " + other.toString(), appender.getInfos().get(0));
    }
}
