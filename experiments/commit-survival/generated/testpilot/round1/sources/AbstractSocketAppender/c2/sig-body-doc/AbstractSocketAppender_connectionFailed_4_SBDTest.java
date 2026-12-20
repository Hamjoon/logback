package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import java.net.ConnectException;
import java.util.ArrayList;
import java.util.List;
import static org.junit.Assert.*;

public class AbstractSocketAppender_connectionFailed_4_SBDTest {

    /**
     * A minimal concrete subclass that records the messages passed to {@code addInfo}.
     */
    private static class TestAppender extends AbstractSocketAppender<Object> {
        private final List<String> infoMessages = new ArrayList<>();

        TestAppender(String peerId) {
            this.peerId = peerId;
        }

        @Override
        protected void append(Object eventObject) {
            // No‑op – not needed for this test.
        }

        @Override
        public void start() {
            // No‑op – we only need the appender to be “started” enough for addInfo to work.
            super.start();
        }

        @Override
        protected void addInfo(String msg) {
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

        // Use a dummy SocketConnector – we only need a non‑null instance.
        AbstractSocketAppender.SocketConnector dummyConnector = Mockito.mock(AbstractSocketAppender.SocketConnector.class);

        // 1. InterruptedException case
        appender.connectionFailed(dummyConnector, new InterruptedException());
        assertEquals("connector interrupted", appender.getInfoMessages().get(0));

        // 2. ConnectException case
        appender.connectionFailed(dummyConnector, new ConnectException());
        assertEquals("peer:connection refused", appender.getInfoMessages().get(1));

        // 3. Generic exception case
        RuntimeException runtimeEx = new RuntimeException("boom");
        appender.connectionFailed(dummyConnector, runtimeEx);
        assertEquals("peer:" + runtimeEx.toString(), appender.getInfoMessages().get(2));
    }
}
