package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import org.mockito.Mockito;

import java.net.ConnectException;
import java.net.InetAddress;

/**
 * Tests for {@link AbstractSocketAppender#connectionFailed(SocketConnector, Exception)}.
 */
public class AbstractSocketAppender_connectionFailed_4_SBDTest {

    @Test
    public void testConnectionFailed() {
        // ---------- 1. InterruptedException ----------
        TestAppender appInterrupted = Mockito.spy(new TestAppender());
        appInterrupted.peerId = "peer-";
        Exception interrupted = new InterruptedException();
        appInterrupted.connectionFailed(Mockito.mock(AbstractSocketAppender.SocketConnector.class), interrupted);
        Mockito.verify(appInterrupted).addInfo("connector interrupted");

        // ---------- 2. ConnectException ----------
        TestAppender appConnect = Mockito.spy(new TestAppender());
        appConnect.peerId = "peer-";
        Exception connectEx = new ConnectException();
        appConnect.connectionFailed(Mockito.mock(AbstractSocketAppender.SocketConnector.class), connectEx);
        Mockito.verify(appConnect).addInfo("peer-connection refused");

        // ---------- 3. Generic Exception ----------
        TestAppender appGeneric = Mockito.spy(new TestAppender());
        appGeneric.peerId = "peer-";
        Exception generic = new Exception("boom");
        appGeneric.connectionFailed(Mockito.mock(AbstractSocketAppender.SocketConnector.class), generic);
        Mockito.verify(appGeneric).addInfo("peer-" + generic);
    }

    /**
     * Minimal concrete implementation of {@link AbstractSocketAppender}
     * required for instantiation in the test.
     */
    private static class TestAppender extends AbstractSocketAppender<Object> {

        @Override
        public String getRemoteHost() {
            return "localhost";
        }

        @Override
        public int getPort() {
            return 0;
        }

        @Override
        public InetAddress getRemoteAddress() {
            return null;
        }

        @Override
        public int getRemotePort() {
            return 0;
        }

        @Override
        public String getRemoteHostName() {
            return "localhost";
        }

        @Override
        protected void append(Object eventObject) {
            // No‑op for testing
        }
    }
}
