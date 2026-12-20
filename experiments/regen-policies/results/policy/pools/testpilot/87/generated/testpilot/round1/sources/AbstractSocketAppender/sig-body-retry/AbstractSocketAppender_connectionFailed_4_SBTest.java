package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;

import java.net.ConnectException;
import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;

public class AbstractSocketAppender_connectionFailed_4_SBTest {

    /**
     * Concrete subclass of {@link AbstractSocketAppender} that records the
     * {@code addInfo} messages so that they can be asserted in the test.
     */
    private static class TestAppender extends AbstractSocketAppender<Object> {

        private final List<String> infos = new ArrayList<>();

        TestAppender() {
            // {@code peerId} is used in the log messages; the original implementation
            // adds a trailing space, so we keep it here.  The field is private in the
            // base class, therefore we use the public setter provided by the API.
            setPeerId("localhost:1234 ");
        }

        /* --------------------------------------------------------------------- */
        /*  AbstractSocketAppender contract                                      */
        /* --------------------------------------------------------------------- */

        @Override
        public String getRemoteHost() {
            return "localhost";
        }

        @Override
        public int getPort() {
            return 1234;
        }

        @Override
        public java.net.InetAddress getRemoteAddress() {
            return null;
        }

        @Override
        public void append(Object eventObject) {
            // No‑op – we are only interested in the connection‑failed handling.
        }

        /**
         * The original {@code AbstractSocketAppender} declares this method as
         * {@code public abstract String getPST();}.  The concrete value is not
         * used by the test, so we simply return an empty string.
         */
        @Override
        public String getPST() {
            return "";
        }

        /* --------------------------------------------------------------------- */
        /*  ContextAware implementation – we only need {@code addInfo}            */
        /* --------------------------------------------------------------------- */

        @Override
        public void addInfo(String msg) {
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
