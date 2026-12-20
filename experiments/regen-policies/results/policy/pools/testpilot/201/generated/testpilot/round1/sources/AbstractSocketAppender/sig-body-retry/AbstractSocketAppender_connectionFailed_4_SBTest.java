package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.pattern.PatternLayout;
import org.junit.Test;
import org.mockito.Mockito;

import java.net.ConnectException;
import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;

public class AbstractSocketAppender_connectionFailed_4_SBTest {

    /**
     * Concrete implementation of {@link AbstractSocketAppender} that records the
     * messages passed to {@code addInfo}. This allows us to verify the behaviour
     * of {@code connectionFailed(SocketConnector, Exception)} without relying on
     * Logback's internal status manager.
     */
    private static class TestAppender extends AbstractSocketAppender<Object> {

        private final List<String> infoMessages = new ArrayList<>();

        @Override
        public String getRemoteHost() {
            return "localhost";
        }

        @Override
        public int getRemotePort() {
            return 1234;
        }

        @Override
        public java.net.InetAddress getRemoteAddress() {
            // Not used for this test – return null.
            return null;
        }

        /**
         * The real {@code AbstractSocketAppender} defines this method as abstract.
         * For the purpose of this test we can safely return {@code null}.
         */
        @Override
        protected PatternLayout getPST() {
            return null;
        }

        @Override
        public void start() {
            // Let the superclass initialise everything (including peerId).
            super.start();
        }

        @Override
        public void stop() {
            super.stop();
        }

        @Override
        public void append(Object eventObject) {
            // No‑op – not needed for this test.
        }

        @Override
        protected void addInfo(String msg) {
            // Capture the message instead of delegating to the real status manager.
            infoMessages.add(msg);
        }

        List<String> getInfoMessages() {
            return infoMessages;
        }

        void clearInfoMessages() {
            infoMessages.clear();
        }
    }

    @Test
    public void testConnectionFailed() {
        // Arrange
        TestAppender appender = new TestAppender();
        appender.start();                     // initialises peerId internally
        SocketConnector mockConnector = Mockito.mock(SocketConnector.class);

        // 1. InterruptedException → "connector interrupted"
        appender.connectionFailed(mockConnector, new InterruptedException());
        assertEquals(1, appender.getInfoMessages().size());
        assertEquals("connector interrupted", appender.getInfoMessages().get(0));
        appender.clearInfoMessages();

        // 2. ConnectException → "<peerId>connection refused"
        ConnectException ce = new ConnectException("refused");
        appender.connectionFailed(mockConnector, ce);
        assertEquals(1, appender.getInfoMessages().size());
        String expectedPeerId = "localhost:1234 "; // format used by AbstractSocketAppender
        assertEquals(expectedPeerId + "connection refused", appender.getInfoMessages().get(0));
        appender.clearInfoMessages();

        // 3. Generic Exception → "<peerId><exception>"
        Exception generic = new Exception("boom");
        appender.connectionFailed(mockConnector, generic);
        assertEquals(1, appender.getInfoMessages().size());
        assertEquals(expectedPeerId + generic.toString(), appender.getInfoMessages().get(0));
    }
}
